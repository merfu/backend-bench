package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M3 {
    public record M3Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M3Request(String customer, List<M3Item> items) {}

    public record M3Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M3Service {
        static long rule1(long amount, long qty) {
            if (qty >= 8 && amount > 3159) {
                return amount * 4 / 1000;
            }
            if (amount % 7 == 0) {
                return 77;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 503) {
                return amount * 19 / 1000;
            }
            if (amount % 4 == 0) {
                return 69;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 917) {
                return amount * 3 / 1000;
            }
            if (amount % 5 == 0) {
                return 79;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 3 && amount > 4632) {
                return amount * 12 / 1000;
            }
            if (amount % 11 == 0) {
                return 47;
            }
            return 7;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 2389) {
                return amount * 28 / 1000;
            }
            if (amount % 9 == 0) {
                return 60;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 5609) {
                return amount * 3 / 1000;
            }
            if (amount % 4 == 0) {
                return 14;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 8341) {
                return amount * 27 / 1000;
            }
            if (amount % 13 == 0) {
                return 21;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 3862) {
                return amount * 17 / 1000;
            }
            if (amount % 7 == 0) {
                return 19;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 5383) {
                return amount * 21 / 1000;
            }
            if (amount % 3 == 0) {
                return 90;
            }
            return 4;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 9 && amount > 6508) {
                return amount * 30 / 1000;
            }
            if (amount % 4 == 0) {
                return 46;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 9 && amount > 8736) {
                return amount * 11 / 1000;
            }
            if (amount % 12 == 0) {
                return 29;
            }
            return 9;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 4 && amount > 4422) {
                return amount * 27 / 1000;
            }
            if (amount % 8 == 0) {
                return 95;
            }
            return 3;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 4 && amount > 8980) {
                return amount * 16 / 1000;
            }
            if (amount % 7 == 0) {
                return 94;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 5077) {
                return amount * 16 / 1000;
            }
            if (amount % 6 == 0) {
                return 25;
            }
            return 9;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 6 && amount > 7827) {
                return amount * 26 / 1000;
            }
            if (amount % 13 == 0) {
                return 45;
            }
            return 5;
        }

        M3Quote calculate(M3Request req) {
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
            return new M3Quote(3, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M3Service service;

    M3(M3Service service) {
        this.service = service;
    }

    @PostMapping("/m3/quote")
    M3Quote quote(@RequestBody M3Request req) {
        return service.calculate(req);
    }
}
