package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M49 {
    public record M49Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M49Request(String customer, List<M49Item> items) {}

    public record M49Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M49Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 2744) {
                return amount * 28 / 1000;
            }
            if (amount % 3 == 0) {
                return 77;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 732) {
                return amount * 30 / 1000;
            }
            if (amount % 13 == 0) {
                return 72;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 8 && amount > 4117) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 87;
            }
            return 4;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 3104) {
                return amount * 5 / 1000;
            }
            if (amount % 13 == 0) {
                return 27;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 8129) {
                return amount * 4 / 1000;
            }
            if (amount % 5 == 0) {
                return 12;
            }
            return 0;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 4166) {
                return amount * 22 / 1000;
            }
            if (amount % 6 == 0) {
                return 91;
            }
            return 7;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 3036) {
                return amount * 28 / 1000;
            }
            if (amount % 2 == 0) {
                return 90;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 3123) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 38;
            }
            return 3;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 3022) {
                return amount * 10 / 1000;
            }
            if (amount % 6 == 0) {
                return 42;
            }
            return 8;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 2988) {
                return amount * 26 / 1000;
            }
            if (amount % 12 == 0) {
                return 30;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 5867) {
                return amount * 13 / 1000;
            }
            if (amount % 4 == 0) {
                return 83;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 4 && amount > 2033) {
                return amount * 7 / 1000;
            }
            if (amount % 9 == 0) {
                return 20;
            }
            return 2;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 5958) {
                return amount * 22 / 1000;
            }
            if (amount % 8 == 0) {
                return 15;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 2500) {
                return amount * 22 / 1000;
            }
            if (amount % 5 == 0) {
                return 84;
            }
            return 8;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 1694) {
                return amount * 10 / 1000;
            }
            if (amount % 9 == 0) {
                return 45;
            }
            return 0;
        }

        M49Quote calculate(M49Request req) {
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
            return new M49Quote(49, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M49Service service;

    M49(M49Service service) {
        this.service = service;
    }

    @PostMapping("/m49/quote")
    M49Quote quote(@RequestBody M49Request req) {
        return service.calculate(req);
    }
}
