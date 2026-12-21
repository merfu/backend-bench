package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M44 {
    public record M44Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M44Request(String customer, List<M44Item> items) {}

    public record M44Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M44Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 4290) {
                return amount * 12 / 1000;
            }
            if (amount % 5 == 0) {
                return 42;
            }
            return 6;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 5 && amount > 5389) {
                return amount * 29 / 1000;
            }
            if (amount % 9 == 0) {
                return 28;
            }
            return 9;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 3 && amount > 8321) {
                return amount * 28 / 1000;
            }
            if (amount % 6 == 0) {
                return 97;
            }
            return 2;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 5129) {
                return amount * 3 / 1000;
            }
            if (amount % 7 == 0) {
                return 1;
            }
            return 7;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 4 && amount > 3147) {
                return amount * 11 / 1000;
            }
            if (amount % 12 == 0) {
                return 79;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 3974) {
                return amount * 19 / 1000;
            }
            if (amount % 2 == 0) {
                return 27;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 1 && amount > 7693) {
                return amount * 6 / 1000;
            }
            if (amount % 8 == 0) {
                return 18;
            }
            return 4;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 2327) {
                return amount * 5 / 1000;
            }
            if (amount % 2 == 0) {
                return 18;
            }
            return 4;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 3 && amount > 8735) {
                return amount * 24 / 1000;
            }
            if (amount % 7 == 0) {
                return 13;
            }
            return 2;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 7007) {
                return amount * 3 / 1000;
            }
            if (amount % 8 == 0) {
                return 44;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 1039) {
                return amount * 19 / 1000;
            }
            if (amount % 5 == 0) {
                return 26;
            }
            return 0;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 1 && amount > 2709) {
                return amount * 17 / 1000;
            }
            if (amount % 11 == 0) {
                return 30;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 2218) {
                return amount * 24 / 1000;
            }
            if (amount % 2 == 0) {
                return 7;
            }
            return 5;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 2 && amount > 2307) {
                return amount * 4 / 1000;
            }
            if (amount % 9 == 0) {
                return 18;
            }
            return 8;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 542) {
                return amount * 6 / 1000;
            }
            if (amount % 5 == 0) {
                return 88;
            }
            return 8;
        }

        M44Quote calculate(M44Request req) {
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
            return new M44Quote(44, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M44Service service;

    M44(M44Service service) {
        this.service = service;
    }

    @PostMapping("/m44/quote")
    M44Quote quote(@RequestBody M44Request req) {
        return service.calculate(req);
    }
}
