#!/usr/bin/env python3
"""Baut alle Varianten als Container, prueft identische Ergebnisse, misst und bewertet sie."""
import glob, json, os, pathlib, re, statistics, subprocess, sys, threading, time, urllib.request

# Name: (Ordner, Dockerfile, Dateiendungen fuer die Zeilenzaehlung)
VARIANTS = {
    "rust": ("rust", "Dockerfile", (".rs",)),
    "go": ("go", "Dockerfile", (".go",)),
    "python": ("python", "Dockerfile", (".py",)),
    "ts-node": ("typescript", "Dockerfile", (".ts",)),
    "ts-bun": ("typescript", "Dockerfile.bun", (".ts",)),
    "java": ("java", "Dockerfile", (".java",)),
    "java-native": ("java", "Dockerfile.native", (".java",)),
    "kotlin": ("kotlin", "Dockerfile", (".kt",)),
    "dotnet": ("dotnet", "Dockerfile", (".cs",)),
    "dotnet-aot": ("dotnet", "Dockerfile.aot", (".cs",)),
}
SMOKE = "--smoke" in sys.argv
ROUNDS = 1 if SMOKE else int(os.getenv("ROUNDS", "3"))
WARMUP = 5 if SMOKE else int(os.getenv("WARMUP", "20"))
DURATION = 5 if SMOKE else int(os.getenv("DURATION", "20"))
COLD_RUNS = 1 if SMOKE else int(os.getenv("COLD_RUNS", "5"))
FIRST = 5  # Sekunden direkt nach dem Start (JIT noch kalt)
CONCURRENCY = int(os.getenv("CONCURRENCY", "32"))
DELAY = os.getenv("MOCK_DELAY_MS", "5")
CPUS = os.cpu_count() or 2
SVC_SET, MOCK_SET, LOAD_SET = ("0,1", "2", "3") if CPUS >= 4 else ("0,1", "0,1", "0,1")
OHA = "ghcr.io/hatoo/oha:latest"
QUOTE = json.dumps({"customer": "C001", "items": [{"sku": "A", "qty": 3, "price_cents": 1999},
                                                  {"sku": "B", "qty": 5, "price_cents": 499}]}).encode()
# Gewichte je Szenario: meine Setzung, bei Bedarf anpassen. True = hoeher ist besser.
HIGHER = {"rps", "first_rps"}
SCENARIOS = {
    "K8s ohne Autoscaling": {"rps": 35, "p99": 25, "cpu_ms": 20, "ram_peak": 20},
    "K8s mit Autoscaling": {"start": 25, "cpu_ms": 25, "ram_peak": 20, "rps": 15, "first_rps": 10, "image": 5},
    "Serverless": {"cold": 50, "ram_cold": 20, "image": 15, "cpu_ms": 15},
}


def sh(*args, check=True):
    p = subprocess.run(args, capture_output=True, text=True)
    if check and p.returncode:
        raise RuntimeError(f"{' '.join(args)}\n{(p.stdout + p.stderr)[-3000:]}")
    return p.stdout.strip()


def annotate(level, title, text):
    """GitHub-Annotation: per API lesbar, auch ohne die Logs herunterzuladen."""
    text = text[-3500:].replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::{level} title={title}::{text}", flush=True)


def call(path, data=None):
    req = urllib.request.Request("http://localhost:8080" + path, data, {"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read()


def start(name, path="/health", cpus="2", mem="1g"):
    """Startet den Container und liefert die Zeit in ms bis zur ersten erfolgreichen Antwort."""
    sh("docker", "rm", "-f", "svc", check=False)
    t0 = time.perf_counter()
    sh("docker", "run", "-d", "--name", "svc", "--network", "bench", "-p", "8080:8080", "--cpus", cpus,
       "--cpuset-cpus", SVC_SET, "--memory", mem, "-e", "UPSTREAM_URL=http://mock:9000", f"bench-{name}")
    while time.perf_counter() - t0 < 120:
        try:
            call(path)
            return (time.perf_counter() - t0) * 1000
        except Exception:
            time.sleep(0.01)
    raise RuntimeError(f"{name} antwortet nicht:\n" + sh("docker", "logs", "--tail", "40", "svc", check=False))


class Cgroup:
    """CPU-Zeit und Speicher direkt aus der cgroup v2 des Containers."""

    def __init__(self):
        cid = sh("docker", "inspect", "--format", "{{.Id}}", "svc")
        hits = glob.glob(f"/sys/fs/cgroup/**/*{cid}*", recursive=True)
        if not hits:
            raise RuntimeError("cgroup des Containers nicht gefunden")
        self.dir = pathlib.Path(hits[0])

    def stat(self, file, key):
        return int(re.search(rf"^{key} (\d+)", (self.dir / file).read_text(), re.M).group(1))

    def cpu_s(self):
        return self.stat("cpu.stat", "usage_usec") / 1e6

    def mem_mib(self):
        # wie "docker stats": ohne den jederzeit verwerfbaren Datei-Cache
        return (int((self.dir / "memory.current").read_text()) - self.stat("memory.stat", "inactive_file")) / 2**20


def load(seconds):
    out = sh("docker", "run", "--rm", "--network", "bench", "--cpuset-cpus", LOAD_SET, OHA,
             "--no-tui", "--output-format", "json", "-z", f"{seconds}s", "-c", str(CONCURRENCY),
             "http://svc:8080/report")
    return json.loads(out)


def measure(name):
    m = {"start": start(name)}
    time.sleep(3)
    cg = Cgroup()
    m["ram_idle"] = cg.mem_mib()
    m["first_rps"] = load(FIRST)["summary"]["requestsPerSec"]
    load(WARMUP)
    samples, stop = [cg.mem_mib()], threading.Event()

    def sample():
        while not stop.wait(0.25):
            samples.append(cg.mem_mib())

    t = threading.Thread(target=sample)
    t.start()
    cpu0, t0 = cg.cpu_s(), time.perf_counter()
    r = load(DURATION)
    cpu, wall = cg.cpu_s() - cpu0, time.perf_counter() - t0
    stop.set()
    t.join()
    codes = r["statusCodeDistribution"]
    ok = codes.get("200", 0)
    m.update(rps=r["summary"]["requestsPerSec"], p50=r["latencyPercentiles"]["p50"] * 1000,
             p99=r["latencyPercentiles"]["p99"] * 1000, errors=sum(codes.values()) - ok,
             # CPU-Zeit je Request ist unabhaengig davon, wie lange der oha-Container zum Starten braucht
             cpu_ms=cpu * 1000 / max(ok, 1), cores=cpu / min(wall, DURATION),
             ram_avg=statistics.mean(samples), ram_peak=max(samples))
    return m


def cold(name):
    """Serverless-Naeherung: 1 vCPU, 512 MiB, Zeit vom Start bis zur ersten fachlichen Antwort."""
    times, ram = [], []
    for _ in range(COLD_RUNS):
        times.append(start(name, "/report", "1", "512m"))
        ram.append(Cgroup().mem_mib())
    return {"cold": statistics.median(times), "ram_cold": statistics.median(ram)}


def verify(name, ref):
    start(name)
    got = [json.loads(call("/report"))] + [json.loads(call(f"/m{i}/quote", QUOTE)) for i in range(1, 51)]
    if got[0]["orders"] != 5000 or (ref and got != ref):
        raise RuntimeError(f"{name}: Ergebnis weicht ab: {json.dumps(got[:2])}")
    return got


def loc(folder, suffixes):
    skip = {"target", "bin", "obj", "node_modules", "build"}
    return sum(1 for p in pathlib.Path(folder).rglob("*") if p.suffix in suffixes and not skip & set(p.parts)
               for line in p.read_text().splitlines() if line.strip())


def table(head, rows):
    return ["| " + " | ".join(head) + " |", "|---" + "|--:" * (len(head) - 1) + "|"] + \
           ["| " + " | ".join(r) + " |" for r in rows]


def rate(med):
    """Je Kriterium Verhaeltnis zum besten Wert (1.0 = bester), gewichtet, max. 100 Punkte."""
    lines = []
    for scenario, weights in SCENARIOS.items():
        best = {k: (max if k in HIGHER else min)(m[k] for m in med.values()) for k in weights}
        score = {n: sum(w * (m[k] / best[k] if k in HIGHER else best[k] / m[k]) for k, w in weights.items())
                 for n, m in med.items()}
        ranking = sorted(score, key=score.get, reverse=True)
        lines += ["", f"## {scenario}", "", "Gewichte: " + ", ".join(f"{k} {w}%" for k, w in weights.items()), ""]
        lines += table(["Variante", "Punkte"], [[n, f"{score[n]:.0f}"] for n in ranking])
    return lines


def main():
    sh("docker", "network", "create", "bench", check=False)
    build, size, lines_of_code, failed = {}, {}, {}, {}
    for name, (folder, dockerfile, suffixes) in {"mock": ("mock", "Dockerfile", (".go",)), **VARIANTS}.items():
        print(f"build {name}", flush=True)
        path = f"{folder}/{dockerfile}"
        try:
            stages = re.findall(r"^FROM \S+ AS (\S+)", open(path).read(), re.M)
            for image in re.findall(r"^FROM (\S+)", open(path).read(), re.M):
                if image not in stages:
                    sh("docker", "pull", "-q", image)
            t0 = time.perf_counter()
            sh("docker", "build", "--no-cache", "--progress=plain", "-f", path, "-t", f"bench-{name}", folder)
            build[name] = time.perf_counter() - t0
            size[name] = int(sh("docker", "image", "inspect", f"bench-{name}", "--format", "{{.Size}}")) / 1e6
            lines_of_code[name] = loc(folder, suffixes)
        except Exception as e:
            failed[name] = str(e)
            annotate("error", f"build {name}", str(e))
    if "mock" in failed:
        sys.exit("Mock-API laesst sich nicht bauen")
    sh("docker", "pull", "-q", OHA)
    sh("docker", "rm", "-f", "mock", check=False)
    sh("docker", "run", "-d", "--name", "mock", "--network", "bench", "--cpuset-cpus", MOCK_SET,
       "-e", f"MOCK_DELAY_MS={DELAY}", "bench-mock")

    reference, names = None, []
    for name in VARIANTS:
        if name in failed:
            continue
        try:
            reference = verify(name, reference)
            names.append(name)
        except Exception as e:
            failed[name] = str(e)
            annotate("error", f"test {name}", str(e))

    runs, colds = {n: [] for n in names}, {}
    for i in range(ROUNDS):
        shift = i * len(names) // ROUNDS
        for name in names[shift:] + names[:shift]:
            if name in failed:
                continue
            try:
                m = measure(name)
                runs[name].append(m)
                print(i + 1, name, {k: round(v, 2) for k, v in m.items()}, flush=True)
            except Exception as e:
                failed[name] = str(e)
                annotate("error", f"messung {name}", str(e))
    for name in names:
        if name not in failed:
            try:
                colds[name] = cold(name)
            except Exception as e:
                failed[name] = str(e)
                annotate("error", f"kaltstart {name}", str(e))
    sh("docker", "rm", "-f", "svc", "mock", check=False)

    med = {n: {**{k: statistics.median(r[k] for r in runs[n]) for k in runs[n][0]}, **colds[n],
               "image": size[n], "build": build[n], "loc": lines_of_code[n]} for n in colds}
    if not med:
        sys.exit("keine Variante messbar")
    order = sorted(med, key=lambda n: -med[n]["rps"])
    out = ["# Benchmark-Ergebnisse" + (" (Smoke-Test, Zahlen nicht belastbar)" if SMOKE else ""), "",
           f"{ROUNDS} Runden, je {FIRST}+{WARMUP}s Warmup und {DURATION}s Messung, {CONCURRENCY} parallele Clients, "
           f"Mock-Latenz {DELAY}ms, Service: 2 CPUs / 1 GiB, Host: {CPUS} CPUs. Mediane.", "", "## Last", ""]
    out += table(["Variante", "Req/s", f"Req/s erste {FIRST}s", "p50 ms", "p99 ms", "CPU ms/Req", "CPU Kerne",
                  "RAM idle MiB", "RAM Mittel", "RAM Spitze", "Fehler"],
                 [[n, f"{med[n]['rps']:.0f}", f"{med[n]['first_rps']:.0f}", f"{med[n]['p50']:.1f}",
                   f"{med[n]['p99']:.1f}", f"{med[n]['cpu_ms']:.2f}", f"{med[n]['cores']:.2f}",
                   f"{med[n]['ram_idle']:.0f}", f"{med[n]['ram_avg']:.0f}", f"{med[n]['ram_peak']:.0f}",
                   str(sum(r["errors"] for r in runs[n]))] for n in order])
    out += ["", "## Start, Kaltstart, Build", ""]
    out += table(["Variante", "Start ms", "Kaltstart 1 vCPU ms", "RAM nach Kaltstart MiB", "Image MB", "Build s",
                  "Codezeilen"],
                 [[n, f"{med[n]['start']:.0f}", f"{med[n]['cold']:.0f}", f"{med[n]['ram_cold']:.0f}",
                   f"{med[n]['image']:.0f}", f"{med[n]['build']:.0f}", str(med[n]["loc"])] for n in order])
    out += rate(med)
    if failed:
        out += ["", "**Fehlgeschlagen:** " + ", ".join(failed)]
    os.makedirs("results", exist_ok=True)
    name = "SMOKE" if SMOKE else "RESULTS"
    pathlib.Path(f"results/{name}.md").write_text("\n".join(out) + "\n")
    pathlib.Path(f"results/{name.lower()}.json").write_text(json.dumps({"median": med, "runs": runs}, indent=2))
    print("\n".join(out))
    annotate("notice", "uebersicht", "\n".join(
        f"{n}: rps={med[n]['rps']:.0f} cpu={med[n]['cpu_ms']:.2f} ram={med[n]['ram_peak']:.0f} "
        f"cold={med[n]['cold']:.0f} loc={med[n]['loc']}" for n in order))
    if failed:
        sys.exit(f"fehlgeschlagen: {', '.join(failed)}")


if __name__ == "__main__":
    main()
