package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M43 {
    public record M43Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M43Request(String customer, List<M43Item> items) {}

    public record M43Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M43Service {
        static long rule1(long amount, long qty) {
            if (qty >= 9 && amount > 1972) {
                return amount * 12 / 1000;
            }
            if (amount % 7 == 0) {
                return 55;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 3013) {
                return amount * 22 / 1000;
            }
            if (amount % 11 == 0) {
                return 74;
            }
            return 5;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 4724) {
                return amount * 27 / 1000;
            }
            if (amount % 13 == 0) {
                return 62;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 7924) {
                return amount * 18 / 1000;
            }
            if (amount % 6 == 0) {
                return 47;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 4988) {
                return amount * 5 / 1000;
            }
            if (amount % 6 == 0) {
                return 2;
            }
            return 8;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 2134) {
                return amount * 21 / 1000;
            }
            if (amount % 7 == 0) {
                return 20;
            }
            return 3;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 1973) {
                return amount * 30 / 1000;
            }
            if (amount % 2 == 0) {
                return 80;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 2 && amount > 1485) {
                return amount * 18 / 1000;
            }
            if (amount % 10 == 0) {
                return 27;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 3 && amount > 4745) {
                return amount * 20 / 1000;
            }
            if (amount % 7 == 0) {
                return 95;
            }
            return 2;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 3 && amount > 3155) {
                return amount * 17 / 1000;
            }
            if (amount % 2 == 0) {
                return 45;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 8674) {
                return amount * 7 / 1000;
            }
            if (amount % 12 == 0) {
                return 45;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 8 && amount > 3974) {
                return amount * 11 / 1000;
            }
            if (amount % 2 == 0) {
                return 14;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 2 && amount > 7083) {
                return amount * 22 / 1000;
            }
            if (amount % 7 == 0) {
                return 8;
            }
            return 3;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 7 && amount > 7216) {
                return amount * 30 / 1000;
            }
            if (amount % 8 == 0) {
                return 85;
            }
            return 3;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 1 && amount > 4627) {
                return amount * 1 / 1000;
            }
            if (amount % 6 == 0) {
                return 91;
            }
            return 6;
        }

        M43Quote calculate(M43Request req) {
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
            return new M43Quote(43, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M43Service service;

    M43(M43Service service) {
        this.service = service;
    }

    @PostMapping("/m43/quote")
    M43Quote quote(@RequestBody M43Request req) {
        return service.calculate(req);
    }
}
