#!/usr/bin/env python3
"""Baut alle Services als Container, prueft identische Ergebnisse, misst und schreibt results/RESULTS.md."""
import json, os, re, statistics, subprocess, sys, threading, time, urllib.request

LANGS = ["rust", "go", "python", "java", "dotnet"]
DURATION = int(os.getenv("DURATION", "30"))
WARMUP = int(os.getenv("WARMUP", "30"))
ROUNDS = int(os.getenv("ROUNDS", "3"))
CONCURRENCY = int(os.getenv("CONCURRENCY", "32"))
DELAY = os.getenv("MOCK_DELAY_MS", "5")
CPUS = os.cpu_count() or 2
# Service bekommt 2 Kerne; bei 4 Kernen laufen Mock und Lastgenerator getrennt davon.
SVC_SET, MOCK_SET, LOAD_SET = ("0,1", "2", "3") if CPUS >= 4 else ("0,1", "0,1", "0,1")
OHA = "ghcr.io/hatoo/oha:latest"


def sh(*args, check=True):
    p = subprocess.run(args, capture_output=True, text=True)
    if check and p.returncode:
        sys.exit(f"FEHLER: {' '.join(args)}\n{p.stdout}\n{p.stderr}")
    return p.stdout.strip()


def get(url):
    with urllib.request.urlopen(url, timeout=30) as r:
        return r.read()


def start(lang):
    sh("docker", "rm", "-f", "svc", check=False)
    t0 = time.perf_counter()
    sh("docker", "run", "-d", "--name", "svc", "--network", "bench", "-p", "8080:8080",
       "--cpus", "2", "--cpuset-cpus", SVC_SET, "--memory", "1g",
       "-e", "UPSTREAM_URL=http://mock:9000", f"bench-{lang}")
    while time.perf_counter() - t0 < 90:
        try:
            get("http://localhost:8080/health")
            return (time.perf_counter() - t0) * 1000
        except Exception:
            time.sleep(0.02)
    sys.exit(f"{lang} startet nicht:\n" + sh("docker", "logs", "svc", check=False))


def mem_mib():
    raw = sh("docker", "stats", "--no-stream", "--format", "{{.MemUsage}}", "svc").split("/")[0]
    value, unit = re.match(r"([\d.]+)\s*(\w+)", raw).groups()
    return float(value) * {"KiB": 1 / 1024, "MiB": 1, "GiB": 1024}[unit]


def load(seconds):
    out = sh("docker", "run", "--rm", "--network", "bench", "--cpuset-cpus", LOAD_SET, OHA,
             "--no-tui", "--output-format", "json", "-z", f"{seconds}s",
             "-c", str(CONCURRENCY), "http://svc:8080/report")
    return json.loads(out)


def measure(lang):
    idle = mem_mib()
    load(WARMUP)
    peak, stop = [mem_mib()], threading.Event()

    def sample():
        while not stop.is_set():
            peak.append(mem_mib())

    t = threading.Thread(target=sample)
    t.start()
    r = load(DURATION)
    stop.set()
    t.join()
    codes = r["statusCodeDistribution"]
    errors = sum(v for k, v in codes.items() if k != "200")
    return {"rps": r["summary"]["requestsPerSec"], "p50": r["latencyPercentiles"]["p50"] * 1000,
            "p99": r["latencyPercentiles"]["p99"] * 1000, "idle": idle, "peak": max(peak), "errors": errors}


def main():
    sh("docker", "network", "create", "bench", check=False)
    build, size = {}, {}
    for name in ["mock"] + LANGS:
        for image in re.findall(r"^FROM (\S+)", open(f"{name}/Dockerfile").read(), re.M):
            sh("docker", "pull", "-q", image)
        t0 = time.perf_counter()
        sh("docker", "build", "--no-cache", "-q", "-t", f"bench-{name}", name)
        build[name] = time.perf_counter() - t0
        size[name] = int(sh("docker", "image", "inspect", f"bench-{name}", "--format", "{{.Size}}")) / 1e6
    sh("docker", "pull", "-q", OHA)
    sh("docker", "rm", "-f", "mock", check=False)
    sh("docker", "run", "-d", "--name", "mock", "--network", "bench", "--cpuset-cpus", MOCK_SET,
       "-e", f"MOCK_DELAY_MS={DELAY}", "bench-mock")

    reference = None
    for lang in LANGS:
        start(lang)
        result = json.loads(get("http://localhost:8080/report"))
        reference = reference or result
        if result != reference or result["orders"] != 5000:
            sys.exit(f"{lang} liefert ein abweichendes Ergebnis: {json.dumps(result)}")
    print("alle Ergebnisse identisch", flush=True)

    runs = {l: [] for l in LANGS}
    for i in range(ROUNDS):
        # Reihenfolge rotieren, damit Schwankungen des Runners nicht immer dieselbe Sprache treffen.
        for lang in LANGS[i:] + LANGS[:i]:
            startup = start(lang)
            m = measure(lang)
            m["startup"] = startup
            runs[lang].append(m)
            print(i + 1, lang, {k: round(v, 1) for k, v in m.items()}, flush=True)
    sh("docker", "rm", "-f", "svc", "mock", check=False)

    med = {l: {k: statistics.median(r[k] for r in rs) for k in rs[0]} for l, rs in runs.items()}
    lines = ["# Benchmark-Ergebnisse", "",
             f"{ROUNDS} Runden, je {WARMUP}s Warmup und {DURATION}s Messung, {CONCURRENCY} parallele Clients, "
             f"Mock-Latenz {DELAY}ms, Service: 2 CPUs / 1 GiB, Host: {CPUS} CPUs. Werte sind Mediane.", "",
             "| Sprache | Req/s | p50 ms | p99 ms | RAM idle MiB | RAM Spitze MiB | Start ms | Image MB | Build s | Fehler |",
             "|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|"]
    for l in sorted(LANGS, key=lambda l: -med[l]["rps"]):
        m = med[l]
        lines.append(f"| {l} | {m['rps']:.0f} | {m['p50']:.1f} | {m['p99']:.1f} | {m['idle']:.0f} | {m['peak']:.0f} "
                     f"| {m['startup']:.0f} | {size[l]:.0f} | {build[l]:.0f} | {sum(r['errors'] for r in runs[l])} |")
    os.makedirs("results", exist_ok=True)
    open("results/RESULTS.md", "w").write("\n".join(lines) + "\n")
    json.dump({"runs": runs, "size_mb": size, "build_s": build}, open("results/results.json", "w"), indent=2)
    print("\n".join(lines))


if __name__ == "__main__":
    main()
