package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M42 {
    public record M42Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M42Request(String customer, List<M42Item> items) {}

    public record M42Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M42Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 5484) {
                return amount * 19 / 1000;
            }
            if (amount % 7 == 0) {
                return 60;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 1609) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 41;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 4719) {
                return amount * 18 / 1000;
            }
            if (amount % 2 == 0) {
                return 98;
            }
            return 2;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 4381) {
                return amount * 23 / 1000;
            }
            if (amount % 2 == 0) {
                return 28;
            }
            return 0;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 7 && amount > 7838) {
                return amount * 7 / 1000;
            }
            if (amount % 11 == 0) {
                return 37;
            }
            return 8;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 2 && amount > 3722) {
                return amount * 8 / 1000;
            }
            if (amount % 13 == 0) {
                return 8;
            }
            return 2;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 1 && amount > 1799) {
                return amount * 3 / 1000;
            }
            if (amount % 11 == 0) {
                return 44;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 3583) {
                return amount * 9 / 1000;
            }
            if (amount % 10 == 0) {
                return 83;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 951) {
                return amount * 7 / 1000;
            }
            if (amount % 7 == 0) {
                return 42;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 7140) {
                return amount * 20 / 1000;
            }
            if (amount % 12 == 0) {
                return 44;
            }
            return 2;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 7287) {
                return amount * 26 / 1000;
            }
            if (amount % 2 == 0) {
                return 12;
            }
            return 9;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 8599) {
                return amount * 20 / 1000;
            }
            if (amount % 8 == 0) {
                return 33;
            }
            return 7;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 921) {
                return amount * 30 / 1000;
            }
            if (amount % 7 == 0) {
                return 73;
            }
            return 5;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 7301) {
                return amount * 20 / 1000;
            }
            if (amount % 13 == 0) {
                return 93;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 3 && amount > 2031) {
                return amount * 1 / 1000;
            }
            if (amount % 4 == 0) {
                return 27;
            }
            return 2;
        }

        M42Quote calculate(M42Request req) {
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
            return new M42Quote(42, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M42Service service;

    M42(M42Service service) {
        this.service = service;
    }

    @PostMapping("/m42/quote")
    M42Quote quote(@RequestBody M42Request req) {
        return service.calculate(req);
    }
}
