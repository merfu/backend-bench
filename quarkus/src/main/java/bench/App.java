package bench;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.util.*;
import java.util.stream.IntStream;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/")
public class App {
    public record Order(String customer, String category, String status, @JsonProperty("amount_cents") long amountCents) {}
    public record Page(List<Order> orders) {}
    public record Customer(String customer, @JsonProperty("total_cents") long totalCents) {}
    public record Report(int orders,
                  @JsonProperty("total_cents") long totalCents,
                  @JsonProperty("by_category") Map<String, Long> byCategory,
                  @JsonProperty("by_status") Map<String, Integer> byStatus,
                  @JsonProperty("top_customers") List<Customer> topCustomers,
                  @JsonProperty("p95_amount_cents") long p95) {}

    private final Upstream upstream;

    App(@RestClient Upstream upstream) {
        this.upstream = upstream;
    }

    @GET
    @Path("health")
    public String health() {
        return "ok";
    }

    @GET
    @Path("report")
    @RunOnVirtualThread
    public Report report() {
        var futures = IntStream.rangeClosed(1, 10)
                .mapToObj(p -> upstream.page(p).toCompletableFuture())
                .toList();
        return analyze(futures.stream().map(f -> f.join()).toList());
    }

    static Report analyze(List<Page> pages) {
        var byCategory = new HashMap<String, Long>();
        var byStatus = new HashMap<String, Integer>();
        var customers = new HashMap<String, Long>();
        long[] amounts = new long[pages.stream().mapToInt(p -> p.orders().size()).sum()];
        long total = 0;
        int n = 0;
        for (var page : pages) {
            for (var o : page.orders()) {
                total += o.amountCents();
                amounts[n++] = o.amountCents();
                byCategory.merge(o.category(), o.amountCents(), Long::sum);
                byStatus.merge(o.status(), 1, Integer::sum);
                customers.merge(o.customer(), o.amountCents(), Long::sum);
            }
        }
        var top = customers.entrySet().stream()
                .map(e -> new Customer(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(Customer::totalCents).reversed().thenComparing(Customer::customer))
                .limit(5).toList();
        Arrays.sort(amounts);
        return new Report(n, total, byCategory, byStatus, top, n > 0 ? amounts[(n * 95 + 99) / 100 - 1] : 0);
    }
}
