package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M22 {
    public record M22Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M22Request(String customer, List<M22Item> items) {}

    public record M22Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M22Service {
        static long rule1(long amount, long qty) {
            if (qty >= 9 && amount > 4086) {
                return amount * 26 / 1000;
            }
            if (amount % 8 == 0) {
                return 60;
            }
            return 3;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 2618) {
                return amount * 30 / 1000;
            }
            if (amount % 3 == 0) {
                return 82;
            }
            return 3;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 8 && amount > 4202) {
                return amount * 27 / 1000;
            }
            if (amount % 4 == 0) {
                return 46;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 5322) {
                return amount * 25 / 1000;
            }
            if (amount % 10 == 0) {
                return 84;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 8 && amount > 6312) {
                return amount * 26 / 1000;
            }
            if (amount % 5 == 0) {
                return 35;
            }
            return 6;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 5 && amount > 7481) {
                return amount * 22 / 1000;
            }
            if (amount % 4 == 0) {
                return 62;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 6365) {
                return amount * 8 / 1000;
            }
            if (amount % 12 == 0) {
                return 39;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 8444) {
                return amount * 14 / 1000;
            }
            if (amount % 11 == 0) {
                return 82;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 3002) {
                return amount * 30 / 1000;
            }
            if (amount % 6 == 0) {
                return 50;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 5819) {
                return amount * 26 / 1000;
            }
            if (amount % 4 == 0) {
                return 68;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 688) {
                return amount * 7 / 1000;
            }
            if (amount % 3 == 0) {
                return 84;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 5 && amount > 2163) {
                return amount * 19 / 1000;
            }
            if (amount % 4 == 0) {
                return 30;
            }
            return 2;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 8 && amount > 6176) {
                return amount * 26 / 1000;
            }
            if (amount % 4 == 0) {
                return 27;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 3251) {
                return amount * 20 / 1000;
            }
            if (amount % 13 == 0) {
                return 78;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 5366) {
                return amount * 7 / 1000;
            }
            if (amount % 9 == 0) {
                return 89;
            }
            return 3;
        }

        M22Quote calculate(M22Request req) {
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
            return new M22Quote(22, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M22Service service;

    M22(M22Service service) {
        this.service = service;
    }

    @PostMapping("/m22/quote")
    M22Quote quote(@RequestBody M22Request req) {
        return service.calculate(req);
    }
}
