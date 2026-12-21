package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M2 {
    public record M2Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M2Request(String customer, List<M2Item> items) {}

    public record M2Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M2Service {
        static long rule1(long amount, long qty) {
            if (qty >= 2 && amount > 5640) {
                return amount * 11 / 1000;
            }
            if (amount % 13 == 0) {
                return 45;
            }
            return 9;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 8 && amount > 7974) {
                return amount * 3 / 1000;
            }
            if (amount % 3 == 0) {
                return 35;
            }
            return 7;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 2 && amount > 1494) {
                return amount * 24 / 1000;
            }
            if (amount % 13 == 0) {
                return 40;
            }
            return 9;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 5162) {
                return amount * 23 / 1000;
            }
            if (amount % 8 == 0) {
                return 86;
            }
            return 5;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 8064) {
                return amount * 12 / 1000;
            }
            if (amount % 4 == 0) {
                return 79;
            }
            return 1;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 1465) {
                return amount * 7 / 1000;
            }
            if (amount % 6 == 0) {
                return 17;
            }
            return 3;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 6905) {
                return amount * 30 / 1000;
            }
            if (amount % 9 == 0) {
                return 11;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 7080) {
                return amount * 18 / 1000;
            }
            if (amount % 6 == 0) {
                return 18;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 9 && amount > 5061) {
                return amount * 23 / 1000;
            }
            if (amount % 8 == 0) {
                return 46;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 2972) {
                return amount * 3 / 1000;
            }
            if (amount % 4 == 0) {
                return 20;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 697) {
                return amount * 16 / 1000;
            }
            if (amount % 11 == 0) {
                return 24;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 5 && amount > 567) {
                return amount * 5 / 1000;
            }
            if (amount % 8 == 0) {
                return 69;
            }
            return 5;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 2556) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 80;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 6928) {
                return amount * 13 / 1000;
            }
            if (amount % 8 == 0) {
                return 51;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 8 && amount > 7060) {
                return amount * 2 / 1000;
            }
            if (amount % 5 == 0) {
                return 9;
            }
            return 3;
        }

        M2Quote calculate(M2Request req) {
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
            return new M2Quote(2, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M2Service service;

    M2(M2Service service) {
        this.service = service;
    }

    @PostMapping("/m2/quote")
    M2Quote quote(@RequestBody M2Request req) {
        return service.calculate(req);
    }
}
