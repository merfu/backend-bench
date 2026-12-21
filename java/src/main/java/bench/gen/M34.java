package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M34 {
    public record M34Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M34Request(String customer, List<M34Item> items) {}

    public record M34Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M34Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 1038) {
                return amount * 9 / 1000;
            }
            if (amount % 12 == 0) {
                return 13;
            }
            return 9;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 6216) {
                return amount * 7 / 1000;
            }
            if (amount % 9 == 0) {
                return 80;
            }
            return 6;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 1395) {
                return amount * 8 / 1000;
            }
            if (amount % 8 == 0) {
                return 75;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 1394) {
                return amount * 20 / 1000;
            }
            if (amount % 5 == 0) {
                return 32;
            }
            return 3;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 3111) {
                return amount * 30 / 1000;
            }
            if (amount % 11 == 0) {
                return 23;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 1 && amount > 7961) {
                return amount * 10 / 1000;
            }
            if (amount % 8 == 0) {
                return 78;
            }
            return 4;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 8 && amount > 1606) {
                return amount * 8 / 1000;
            }
            if (amount % 12 == 0) {
                return 50;
            }
            return 9;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 7274) {
                return amount * 10 / 1000;
            }
            if (amount % 8 == 0) {
                return 92;
            }
            return 7;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 4487) {
                return amount * 3 / 1000;
            }
            if (amount % 4 == 0) {
                return 22;
            }
            return 5;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 3556) {
                return amount * 1 / 1000;
            }
            if (amount % 6 == 0) {
                return 51;
            }
            return 8;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 2382) {
                return amount * 11 / 1000;
            }
            if (amount % 10 == 0) {
                return 50;
            }
            return 5;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 7 && amount > 1572) {
                return amount * 4 / 1000;
            }
            if (amount % 8 == 0) {
                return 45;
            }
            return 8;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 4 && amount > 6846) {
                return amount * 7 / 1000;
            }
            if (amount % 9 == 0) {
                return 37;
            }
            return 5;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 7636) {
                return amount * 2 / 1000;
            }
            if (amount % 6 == 0) {
                return 86;
            }
            return 0;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 6 && amount > 3054) {
                return amount * 8 / 1000;
            }
            if (amount % 13 == 0) {
                return 17;
            }
            return 1;
        }

        M34Quote calculate(M34Request req) {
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
            return new M34Quote(34, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M34Service service;

    M34(M34Service service) {
        this.service = service;
    }

    @PostMapping("/m34/quote")
    M34Quote quote(@RequestBody M34Request req) {
        return service.calculate(req);
    }
}
