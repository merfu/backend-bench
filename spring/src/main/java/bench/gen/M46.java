package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M46 {
    public record M46Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M46Request(String customer, List<M46Item> items) {}

    public record M46Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M46Service {
        static long rule1(long amount, long qty) {
            if (qty >= 5 && amount > 5777) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 70;
            }
            return 3;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 5 && amount > 4797) {
                return amount * 30 / 1000;
            }
            if (amount % 9 == 0) {
                return 93;
            }
            return 5;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 9 && amount > 8308) {
                return amount * 19 / 1000;
            }
            if (amount % 5 == 0) {
                return 19;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 6465) {
                return amount * 17 / 1000;
            }
            if (amount % 5 == 0) {
                return 68;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 6 && amount > 4409) {
                return amount * 22 / 1000;
            }
            if (amount % 4 == 0) {
                return 20;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 3 && amount > 1208) {
                return amount * 11 / 1000;
            }
            if (amount % 8 == 0) {
                return 47;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 2 && amount > 7217) {
                return amount * 5 / 1000;
            }
            if (amount % 13 == 0) {
                return 33;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 2 && amount > 6476) {
                return amount * 12 / 1000;
            }
            if (amount % 12 == 0) {
                return 67;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 7918) {
                return amount * 22 / 1000;
            }
            if (amount % 3 == 0) {
                return 36;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 5 && amount > 7810) {
                return amount * 23 / 1000;
            }
            if (amount % 3 == 0) {
                return 58;
            }
            return 7;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 3 && amount > 8976) {
                return amount * 5 / 1000;
            }
            if (amount % 2 == 0) {
                return 88;
            }
            return 2;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 8508) {
                return amount * 17 / 1000;
            }
            if (amount % 12 == 0) {
                return 31;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 6072) {
                return amount * 26 / 1000;
            }
            if (amount % 8 == 0) {
                return 33;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 3790) {
                return amount * 1 / 1000;
            }
            if (amount % 11 == 0) {
                return 34;
            }
            return 0;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 3 && amount > 5522) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 36;
            }
            return 5;
        }

        M46Quote calculate(M46Request req) {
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
            return new M46Quote(46, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M46Service service;

    M46(M46Service service) {
        this.service = service;
    }

    @PostMapping("/m46/quote")
    M46Quote quote(@RequestBody M46Request req) {
        return service.calculate(req);
    }
}
