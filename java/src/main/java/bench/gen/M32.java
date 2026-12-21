package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M32 {
    public record M32Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M32Request(String customer, List<M32Item> items) {}

    public record M32Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M32Service {
        static long rule1(long amount, long qty) {
            if (qty >= 5 && amount > 2585) {
                return amount * 14 / 1000;
            }
            if (amount % 3 == 0) {
                return 1;
            }
            return 6;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 2424) {
                return amount * 16 / 1000;
            }
            if (amount % 8 == 0) {
                return 74;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 7 && amount > 5076) {
                return amount * 28 / 1000;
            }
            if (amount % 11 == 0) {
                return 78;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 7 && amount > 7910) {
                return amount * 23 / 1000;
            }
            if (amount % 9 == 0) {
                return 37;
            }
            return 5;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 6282) {
                return amount * 13 / 1000;
            }
            if (amount % 10 == 0) {
                return 72;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 5775) {
                return amount * 1 / 1000;
            }
            if (amount % 13 == 0) {
                return 64;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 8 && amount > 5415) {
                return amount * 6 / 1000;
            }
            if (amount % 10 == 0) {
                return 39;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 7 && amount > 6676) {
                return amount * 19 / 1000;
            }
            if (amount % 5 == 0) {
                return 12;
            }
            return 5;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 4475) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 55;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 1277) {
                return amount * 9 / 1000;
            }
            if (amount % 11 == 0) {
                return 64;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 9 && amount > 5618) {
                return amount * 18 / 1000;
            }
            if (amount % 11 == 0) {
                return 56;
            }
            return 8;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 7546) {
                return amount * 13 / 1000;
            }
            if (amount % 9 == 0) {
                return 46;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 7923) {
                return amount * 1 / 1000;
            }
            if (amount % 12 == 0) {
                return 9;
            }
            return 8;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 2121) {
                return amount * 14 / 1000;
            }
            if (amount % 7 == 0) {
                return 65;
            }
            return 6;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 3026) {
                return amount * 29 / 1000;
            }
            if (amount % 5 == 0) {
                return 54;
            }
            return 7;
        }

        M32Quote calculate(M32Request req) {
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
            return new M32Quote(32, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M32Service service;

    M32(M32Service service) {
        this.service = service;
    }

    @PostMapping("/m32/quote")
    M32Quote quote(@RequestBody M32Request req) {
        return service.calculate(req);
    }
}
