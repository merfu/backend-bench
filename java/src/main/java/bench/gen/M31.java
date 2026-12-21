package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M31 {
    public record M31Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M31Request(String customer, List<M31Item> items) {}

    public record M31Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M31Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 8917) {
                return amount * 29 / 1000;
            }
            if (amount % 6 == 0) {
                return 11;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 2931) {
                return amount * 15 / 1000;
            }
            if (amount % 3 == 0) {
                return 66;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 7160) {
                return amount * 19 / 1000;
            }
            if (amount % 6 == 0) {
                return 36;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 2 && amount > 5204) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 79;
            }
            return 9;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 4 && amount > 6834) {
                return amount * 7 / 1000;
            }
            if (amount % 10 == 0) {
                return 91;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 5475) {
                return amount * 20 / 1000;
            }
            if (amount % 9 == 0) {
                return 61;
            }
            return 4;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 1 && amount > 4469) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 25;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 6777) {
                return amount * 19 / 1000;
            }
            if (amount % 8 == 0) {
                return 2;
            }
            return 5;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 3 && amount > 4408) {
                return amount * 11 / 1000;
            }
            if (amount % 10 == 0) {
                return 42;
            }
            return 7;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 5 && amount > 5166) {
                return amount * 29 / 1000;
            }
            if (amount % 5 == 0) {
                return 38;
            }
            return 0;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 3097) {
                return amount * 18 / 1000;
            }
            if (amount % 3 == 0) {
                return 78;
            }
            return 5;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 8 && amount > 1516) {
                return amount * 17 / 1000;
            }
            if (amount % 8 == 0) {
                return 57;
            }
            return 5;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 2 && amount > 4189) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 20;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 6274) {
                return amount * 5 / 1000;
            }
            if (amount % 12 == 0) {
                return 26;
            }
            return 9;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 8983) {
                return amount * 4 / 1000;
            }
            if (amount % 13 == 0) {
                return 96;
            }
            return 7;
        }

        M31Quote calculate(M31Request req) {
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
            return new M31Quote(31, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M31Service service;

    M31(M31Service service) {
        this.service = service;
    }

    @PostMapping("/m31/quote")
    M31Quote quote(@RequestBody M31Request req) {
        return service.calculate(req);
    }
}
