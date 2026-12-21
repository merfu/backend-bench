using System.Text.Json.Serialization;

var builder = WebApplication.CreateSlimBuilder(args);
builder.Services.ConfigureHttpJsonOptions(o =>
{
    o.SerializerOptions.TypeInfoResolverChain.Insert(0, AppJson.Default);
    o.SerializerOptions.TypeInfoResolverChain.Insert(1, Gen.GenJson.Default);
});
builder.Logging.SetMinimumLevel(LogLevel.Warning);
var app = builder.Build();

var upstream = Environment.GetEnvironmentVariable("UPSTREAM_URL") ?? "http://localhost:9000";
var port = Environment.GetEnvironmentVariable("PORT") ?? "8080";
var client = new HttpClient { BaseAddress = new Uri(upstream) };

app.MapGet("/health", () => "ok");
app.MapGet("/report", async () =>
{
    var pages = await Task.WhenAll(Enumerable.Range(1, 10)
        .Select(p => client.GetFromJsonAsync($"/orders?page={p}", AppJson.Default.Page)));
    return Analyze(pages!);
});
Gen.Routes.Map(app);
app.Run($"http://0.0.0.0:{port}");

static Report Analyze(Page?[] pages)
{
    var byCategory = new Dictionary<string, long>();
    var byStatus = new Dictionary<string, int>();
    var customers = new Dictionary<string, long>();
    var amounts = new List<long>();
    long total = 0;
    foreach (var page in pages)
    foreach (var o in page!.Orders)
    {
        total += o.AmountCents;
        amounts.Add(o.AmountCents);
        byCategory[o.Category] = byCategory.GetValueOrDefault(o.Category) + o.AmountCents;
        byStatus[o.Status] = byStatus.GetValueOrDefault(o.Status) + 1;
        customers[o.Customer] = customers.GetValueOrDefault(o.Customer) + o.AmountCents;
    }
    var top = customers.OrderByDescending(kv => kv.Value).ThenBy(kv => kv.Key, StringComparer.Ordinal)
        .Take(5).Select(kv => new Customer(kv.Key, kv.Value)).ToList();
    amounts.Sort();
    var n = amounts.Count;
    return new Report(n, total, byCategory, byStatus, top, n > 0 ? amounts[(n * 95 + 99) / 100 - 1] : 0);
}

record Order(string Customer, string Category, string Status, [property: JsonPropertyName("amount_cents")] long AmountCents);
record Page(List<Order> Orders);
record Customer([property: JsonPropertyName("customer")] string Name, [property: JsonPropertyName("total_cents")] long TotalCents);
record Report(
    int Orders,
    [property: JsonPropertyName("total_cents")] long TotalCents,
    [property: JsonPropertyName("by_category")] Dictionary<string, long> ByCategory,
    [property: JsonPropertyName("by_status")] Dictionary<string, int> ByStatus,
    [property: JsonPropertyName("top_customers")] List<Customer> TopCustomers,
    [property: JsonPropertyName("p95_amount_cents")] long P95);

[JsonSerializable(typeof(Page))]
[JsonSerializable(typeof(Report))]
[JsonSourceGenerationOptions(PropertyNamingPolicy = JsonKnownNamingPolicy.CamelCase)]
partial class AppJson : JsonSerializerContext;
