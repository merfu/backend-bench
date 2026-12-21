package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M24 {
    public record M24Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M24Request(String customer, List<M24Item> items) {}

    public record M24Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M24Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 1934) {
                return amount * 26 / 1000;
            }
            if (amount % 2 == 0) {
                return 52;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 1314) {
                return amount * 13 / 1000;
            }
            if (amount % 6 == 0) {
                return 14;
            }
            return 0;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 3611) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 78;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 6661) {
                return amount * 20 / 1000;
            }
            if (amount % 4 == 0) {
                return 81;
            }
            return 9;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 3981) {
                return amount * 2 / 1000;
            }
            if (amount % 12 == 0) {
                return 82;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 3 && amount > 2160) {
                return amount * 22 / 1000;
            }
            if (amount % 4 == 0) {
                return 5;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 2 && amount > 719) {
                return amount * 12 / 1000;
            }
            if (amount % 4 == 0) {
                return 40;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 5448) {
                return amount * 6 / 1000;
            }
            if (amount % 8 == 0) {
                return 5;
            }
            return 5;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 7556) {
                return amount * 19 / 1000;
            }
            if (amount % 12 == 0) {
                return 75;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 1145) {
                return amount * 27 / 1000;
            }
            if (amount % 3 == 0) {
                return 54;
            }
            return 9;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 7 && amount > 7814) {
                return amount * 3 / 1000;
            }
            if (amount % 2 == 0) {
                return 88;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 3 && amount > 8289) {
                return amount * 25 / 1000;
            }
            if (amount % 8 == 0) {
                return 71;
            }
            return 1;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 2 && amount > 8236) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 81;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 7 && amount > 578) {
                return amount * 1 / 1000;
            }
            if (amount % 12 == 0) {
                return 86;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 4075) {
                return amount * 28 / 1000;
            }
            if (amount % 3 == 0) {
                return 17;
            }
            return 7;
        }

        M24Quote calculate(M24Request req) {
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
            return new M24Quote(24, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M24Service service;

    M24(M24Service service) {
        this.service = service;
    }

    @PostMapping("/m24/quote")
    M24Quote quote(@RequestBody M24Request req) {
        return service.calculate(req);
    }
}
