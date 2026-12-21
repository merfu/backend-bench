package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M5 {
    public record M5Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M5Request(String customer, List<M5Item> items) {}

    public record M5Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M5Service {
        static long rule1(long amount, long qty) {
            if (qty >= 9 && amount > 1511) {
                return amount * 11 / 1000;
            }
            if (amount % 12 == 0) {
                return 67;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 8405) {
                return amount * 26 / 1000;
            }
            if (amount % 3 == 0) {
                return 72;
            }
            return 0;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 3634) {
                return amount * 9 / 1000;
            }
            if (amount % 2 == 0) {
                return 99;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 7908) {
                return amount * 18 / 1000;
            }
            if (amount % 2 == 0) {
                return 98;
            }
            return 1;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 8 && amount > 5834) {
                return amount * 20 / 1000;
            }
            if (amount % 10 == 0) {
                return 78;
            }
            return 8;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 5041) {
                return amount * 15 / 1000;
            }
            if (amount % 10 == 0) {
                return 69;
            }
            return 7;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 9 && amount > 4557) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 34;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 7832) {
                return amount * 5 / 1000;
            }
            if (amount % 8 == 0) {
                return 16;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 5677) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 31;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 3984) {
                return amount * 22 / 1000;
            }
            if (amount % 6 == 0) {
                return 16;
            }
            return 2;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 2842) {
                return amount * 9 / 1000;
            }
            if (amount % 4 == 0) {
                return 60;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 7025) {
                return amount * 29 / 1000;
            }
            if (amount % 9 == 0) {
                return 21;
            }
            return 3;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 3 && amount > 7570) {
                return amount * 17 / 1000;
            }
            if (amount % 8 == 0) {
                return 44;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 6342) {
                return amount * 11 / 1000;
            }
            if (amount % 3 == 0) {
                return 93;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 1 && amount > 6037) {
                return amount * 18 / 1000;
            }
            if (amount % 9 == 0) {
                return 57;
            }
            return 0;
        }

        M5Quote calculate(M5Request req) {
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
            return new M5Quote(5, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M5Service service;

    M5(M5Service service) {
        this.service = service;
    }

    @PostMapping("/m5/quote")
    M5Quote quote(@RequestBody M5Request req) {
        return service.calculate(req);
    }
}
