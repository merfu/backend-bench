package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M45 {
    public record M45Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M45Request(String customer, List<M45Item> items) {}

    public record M45Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M45Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 8703) {
                return amount * 4 / 1000;
            }
            if (amount % 10 == 0) {
                return 46;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 6225) {
                return amount * 7 / 1000;
            }
            if (amount % 5 == 0) {
                return 94;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 3403) {
                return amount * 1 / 1000;
            }
            if (amount % 6 == 0) {
                return 35;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 3718) {
                return amount * 17 / 1000;
            }
            if (amount % 2 == 0) {
                return 53;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 6 && amount > 4877) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 89;
            }
            return 0;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 5122) {
                return amount * 18 / 1000;
            }
            if (amount % 7 == 0) {
                return 89;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 7041) {
                return amount * 14 / 1000;
            }
            if (amount % 7 == 0) {
                return 70;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 7 && amount > 2977) {
                return amount * 13 / 1000;
            }
            if (amount % 8 == 0) {
                return 53;
            }
            return 2;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 4417) {
                return amount * 20 / 1000;
            }
            if (amount % 10 == 0) {
                return 33;
            }
            return 9;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 4444) {
                return amount * 27 / 1000;
            }
            if (amount % 5 == 0) {
                return 85;
            }
            return 1;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 2 && amount > 1051) {
                return amount * 30 / 1000;
            }
            if (amount % 13 == 0) {
                return 7;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 5814) {
                return amount * 22 / 1000;
            }
            if (amount % 12 == 0) {
                return 57;
            }
            return 8;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 7962) {
                return amount * 19 / 1000;
            }
            if (amount % 2 == 0) {
                return 61;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 6109) {
                return amount * 19 / 1000;
            }
            if (amount % 10 == 0) {
                return 49;
            }
            return 3;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 6319) {
                return amount * 23 / 1000;
            }
            if (amount % 3 == 0) {
                return 51;
            }
            return 8;
        }

        M45Quote calculate(M45Request req) {
            long sub = 0, qty = 0, adj = 0;
            for (var item : req.items()) {
                sub += item.qty() * item.priceCents();
                qty += item.qty();
            }
            adj += rule1(sub, qty);
            adj += rule2(sub, qty);
            adj += rule3(sub, qty);
            adj += rule4(sub, qty);
            adj += rule5(sub, qty);
            adj += rule6(sub, qty);
            adj += rule7(sub, qty);
            adj += rule8(sub, qty);
            adj += rule9(sub, qty);
            adj += rule10(sub, qty);
            adj += rule11(sub, qty);
            adj += rule12(sub, qty);
            adj += rule13(sub, qty);
            adj += rule14(sub, qty);
            adj += rule15(sub, qty);
            long discount = adj % (sub / 2 + 1);
            long tax = (sub - discount) * 19 / 100;
            return new M45Quote(45, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M45Service service;

    M45(M45Service service) {
        this.service = service;
    }

    @PostMapping("/m45/quote")
    M45Quote quote(@RequestBody M45Request req) {
        return service.calculate(req);
    }
}
