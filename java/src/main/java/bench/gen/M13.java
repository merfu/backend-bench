package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M13 {
    public record M13Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M13Request(String customer, List<M13Item> items) {}

    public record M13Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M13Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 4368) {
                return amount * 11 / 1000;
            }
            if (amount % 7 == 0) {
                return 59;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 8886) {
                return amount * 7 / 1000;
            }
            if (amount % 8 == 0) {
                return 97;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 7180) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 5;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 5837) {
                return amount * 6 / 1000;
            }
            if (amount % 8 == 0) {
                return 14;
            }
            return 1;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 1877) {
                return amount * 7 / 1000;
            }
            if (amount % 3 == 0) {
                return 54;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 3337) {
                return amount * 8 / 1000;
            }
            if (amount % 4 == 0) {
                return 54;
            }
            return 7;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 2485) {
                return amount * 25 / 1000;
            }
            if (amount % 6 == 0) {
                return 38;
            }
            return 4;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 6610) {
                return amount * 9 / 1000;
            }
            if (amount % 13 == 0) {
                return 34;
            }
            return 3;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 4553) {
                return amount * 6 / 1000;
            }
            if (amount % 5 == 0) {
                return 31;
            }
            return 2;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 5 && amount > 3584) {
                return amount * 11 / 1000;
            }
            if (amount % 3 == 0) {
                return 51;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 8812) {
                return amount * 17 / 1000;
            }
            if (amount % 5 == 0) {
                return 84;
            }
            return 1;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 8 && amount > 1106) {
                return amount * 4 / 1000;
            }
            if (amount % 2 == 0) {
                return 61;
            }
            return 3;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 8 && amount > 6625) {
                return amount * 2 / 1000;
            }
            if (amount % 6 == 0) {
                return 30;
            }
            return 1;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 3605) {
                return amount * 20 / 1000;
            }
            if (amount % 11 == 0) {
                return 25;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 6 && amount > 8899) {
                return amount * 28 / 1000;
            }
            if (amount % 4 == 0) {
                return 58;
            }
            return 9;
        }

        M13Quote calculate(M13Request req) {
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
            return new M13Quote(13, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M13Service service;

    M13(M13Service service) {
        this.service = service;
    }

    @PostMapping("/m13/quote")
    M13Quote quote(@RequestBody M13Request req) {
        return service.calculate(req);
    }
}
