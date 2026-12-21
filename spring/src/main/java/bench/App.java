package bench;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.http.HttpClient;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@SpringBootApplication
@RegisterReflectionForBinding({App.Order.class, App.Page.class, App.Customer.class, App.Report.class})
@RestController
public class App {
    record Order(String customer, String category, String status, @JsonProperty("amount_cents") long amountCents) {}
    record Page(List<Order> orders) {}
    record Customer(String customer, @JsonProperty("total_cents") long totalCents) {}
    record Report(int orders,
                  @JsonProperty("total_cents") long totalCents,
                  @JsonProperty("by_category") Map<String, Long> byCategory,
                  @JsonProperty("by_status") Map<String, Integer> byStatus,
                  @JsonProperty("top_customers") List<Customer> topCustomers,
                  @JsonProperty("p95_amount_cents") long p95) {}

    private final RestClient client;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    App(@Value("${upstream.url}") String upstream) {
        var http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        this.client = RestClient.builder().baseUrl(upstream)
                .requestFactory(new JdkClientHttpRequestFactory(http)).build();
    }

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    @GetMapping("/report")
    Report report() {
        var futures = IntStream.rangeClosed(1, 10)
                .mapToObj(p -> CompletableFuture.supplyAsync(
                        () -> client.get().uri("/orders?page={p}", p).retrieve().body(Page.class), executor))
                .toList();
        return analyze(futures.stream().map(CompletableFuture::join).toList());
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
