package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M15 {
    public record M15Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M15Request(String customer, List<M15Item> items) {}

    public record M15Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M15Service {
        static long rule1(long amount, long qty) {
            if (qty >= 8 && amount > 3733) {
                return amount * 10 / 1000;
            }
            if (amount % 4 == 0) {
                return 6;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 6 && amount > 1374) {
                return amount * 20 / 1000;
            }
            if (amount % 12 == 0) {
                return 50;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 3 && amount > 4138) {
                return amount * 20 / 1000;
            }
            if (amount % 8 == 0) {
                return 79;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 3497) {
                return amount * 19 / 1000;
            }
            if (amount % 5 == 0) {
                return 6;
            }
            return 6;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 3063) {
                return amount * 13 / 1000;
            }
            if (amount % 7 == 0) {
                return 16;
            }
            return 2;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 3655) {
                return amount * 2 / 1000;
            }
            if (amount % 10 == 0) {
                return 97;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 6 && amount > 2428) {
                return amount * 13 / 1000;
            }
            if (amount % 11 == 0) {
                return 59;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 7382) {
                return amount * 10 / 1000;
            }
            if (amount % 11 == 0) {
                return 32;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 7 && amount > 6520) {
                return amount * 15 / 1000;
            }
            if (amount % 10 == 0) {
                return 57;
            }
            return 2;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 557) {
                return amount * 20 / 1000;
            }
            if (amount % 9 == 0) {
                return 60;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 8008) {
                return amount * 27 / 1000;
            }
            if (amount % 4 == 0) {
                return 61;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 1599) {
                return amount * 5 / 1000;
            }
            if (amount % 7 == 0) {
                return 56;
            }
            return 5;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 2 && amount > 7741) {
                return amount * 17 / 1000;
            }
            if (amount % 10 == 0) {
                return 85;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 2634) {
                return amount * 3 / 1000;
            }
            if (amount % 13 == 0) {
                return 41;
            }
            return 8;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 1389) {
                return amount * 25 / 1000;
            }
            if (amount % 10 == 0) {
                return 49;
            }
            return 2;
        }

        M15Quote calculate(M15Request req) {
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
            return new M15Quote(15, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M15Service service;

    M15(M15Service service) {
        this.service = service;
    }

    @PostMapping("/m15/quote")
    M15Quote quote(@RequestBody M15Request req) {
        return service.calculate(req);
    }
}
