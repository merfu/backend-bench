package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M25 {
    public record M25Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M25Request(String customer, List<M25Item> items) {}

    public record M25Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M25Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 5012) {
                return amount * 24 / 1000;
            }
            if (amount % 11 == 0) {
                return 32;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 1321) {
                return amount * 12 / 1000;
            }
            if (amount % 13 == 0) {
                return 92;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 2 && amount > 5302) {
                return amount * 21 / 1000;
            }
            if (amount % 10 == 0) {
                return 91;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 4662) {
                return amount * 30 / 1000;
            }
            if (amount % 2 == 0) {
                return 92;
            }
            return 0;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 1492) {
                return amount * 1 / 1000;
            }
            if (amount % 12 == 0) {
                return 88;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 2 && amount > 6872) {
                return amount * 10 / 1000;
            }
            if (amount % 6 == 0) {
                return 94;
            }
            return 9;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 3 && amount > 8468) {
                return amount * 20 / 1000;
            }
            if (amount % 2 == 0) {
                return 41;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 8197) {
                return amount * 22 / 1000;
            }
            if (amount % 4 == 0) {
                return 19;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 3187) {
                return amount * 21 / 1000;
            }
            if (amount % 8 == 0) {
                return 62;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 4956) {
                return amount * 26 / 1000;
            }
            if (amount % 11 == 0) {
                return 43;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 5 && amount > 1493) {
                return amount * 20 / 1000;
            }
            if (amount % 12 == 0) {
                return 91;
            }
            return 9;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 753) {
                return amount * 27 / 1000;
            }
            if (amount % 4 == 0) {
                return 77;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 4532) {
                return amount * 13 / 1000;
            }
            if (amount % 8 == 0) {
                return 88;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 7893) {
                return amount * 10 / 1000;
            }
            if (amount % 13 == 0) {
                return 1;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 4891) {
                return amount * 14 / 1000;
            }
            if (amount % 4 == 0) {
                return 76;
            }
            return 0;
        }

        M25Quote calculate(M25Request req) {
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
            return new M25Quote(25, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M25Service service;

    M25(M25Service service) {
        this.service = service;
    }

    @PostMapping("/m25/quote")
    M25Quote quote(@RequestBody M25Request req) {
        return service.calculate(req);
    }
}
