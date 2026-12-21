package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M11 {
    public record M11Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M11Request(String customer, List<M11Item> items) {}

    public record M11Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M11Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 5477) {
                return amount * 5 / 1000;
            }
            if (amount % 12 == 0) {
                return 33;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 2337) {
                return amount * 4 / 1000;
            }
            if (amount % 3 == 0) {
                return 39;
            }
            return 8;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 6858) {
                return amount * 9 / 1000;
            }
            if (amount % 5 == 0) {
                return 77;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 5440) {
                return amount * 15 / 1000;
            }
            if (amount % 6 == 0) {
                return 41;
            }
            return 3;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 8 && amount > 4346) {
                return amount * 18 / 1000;
            }
            if (amount % 5 == 0) {
                return 4;
            }
            return 6;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 5 && amount > 1406) {
                return amount * 1 / 1000;
            }
            if (amount % 5 == 0) {
                return 64;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 2 && amount > 4714) {
                return amount * 8 / 1000;
            }
            if (amount % 12 == 0) {
                return 55;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 8576) {
                return amount * 2 / 1000;
            }
            if (amount % 13 == 0) {
                return 44;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 6993) {
                return amount * 7 / 1000;
            }
            if (amount % 2 == 0) {
                return 38;
            }
            return 8;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 3862) {
                return amount * 16 / 1000;
            }
            if (amount % 5 == 0) {
                return 40;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 8120) {
                return amount * 8 / 1000;
            }
            if (amount % 6 == 0) {
                return 98;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 8622) {
                return amount * 20 / 1000;
            }
            if (amount % 4 == 0) {
                return 29;
            }
            return 7;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 1424) {
                return amount * 20 / 1000;
            }
            if (amount % 4 == 0) {
                return 51;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 887) {
                return amount * 20 / 1000;
            }
            if (amount % 4 == 0) {
                return 54;
            }
            return 0;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 1 && amount > 3516) {
                return amount * 13 / 1000;
            }
            if (amount % 9 == 0) {
                return 92;
            }
            return 5;
        }

        M11Quote calculate(M11Request req) {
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
            return new M11Quote(11, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M11Service service;

    M11(M11Service service) {
        this.service = service;
    }

    @PostMapping("/m11/quote")
    M11Quote quote(@RequestBody M11Request req) {
        return service.calculate(req);
    }
}
