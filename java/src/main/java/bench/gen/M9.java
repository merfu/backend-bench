package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M9 {
    public record M9Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M9Request(String customer, List<M9Item> items) {}

    public record M9Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M9Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 8835) {
                return amount * 9 / 1000;
            }
            if (amount % 3 == 0) {
                return 91;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 4 && amount > 8657) {
                return amount * 29 / 1000;
            }
            if (amount % 9 == 0) {
                return 51;
            }
            return 0;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 3 && amount > 558) {
                return amount * 16 / 1000;
            }
            if (amount % 12 == 0) {
                return 58;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 2805) {
                return amount * 14 / 1000;
            }
            if (amount % 7 == 0) {
                return 49;
            }
            return 5;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 5928) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 97;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 2466) {
                return amount * 30 / 1000;
            }
            if (amount % 5 == 0) {
                return 92;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 4648) {
                return amount * 12 / 1000;
            }
            if (amount % 3 == 0) {
                return 51;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 2 && amount > 6409) {
                return amount * 30 / 1000;
            }
            if (amount % 8 == 0) {
                return 97;
            }
            return 4;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 5097) {
                return amount * 4 / 1000;
            }
            if (amount % 2 == 0) {
                return 85;
            }
            return 4;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 3 && amount > 4584) {
                return amount * 9 / 1000;
            }
            if (amount % 8 == 0) {
                return 66;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 6616) {
                return amount * 26 / 1000;
            }
            if (amount % 8 == 0) {
                return 4;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 3833) {
                return amount * 24 / 1000;
            }
            if (amount % 3 == 0) {
                return 7;
            }
            return 6;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 8 && amount > 2770) {
                return amount * 21 / 1000;
            }
            if (amount % 6 == 0) {
                return 63;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 2585) {
                return amount * 6 / 1000;
            }
            if (amount % 9 == 0) {
                return 54;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 5378) {
                return amount * 9 / 1000;
            }
            if (amount % 13 == 0) {
                return 95;
            }
            return 4;
        }

        M9Quote calculate(M9Request req) {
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
            return new M9Quote(9, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M9Service service;

    M9(M9Service service) {
        this.service = service;
    }

    @PostMapping("/m9/quote")
    M9Quote quote(@RequestBody M9Request req) {
        return service.calculate(req);
    }
}
