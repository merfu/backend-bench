package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M18 {
    public record M18Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M18Request(String customer, List<M18Item> items) {}

    public record M18Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M18Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 4201) {
                return amount * 4 / 1000;
            }
            if (amount % 6 == 0) {
                return 30;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 5997) {
                return amount * 29 / 1000;
            }
            if (amount % 13 == 0) {
                return 89;
            }
            return 4;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 4857) {
                return amount * 21 / 1000;
            }
            if (amount % 10 == 0) {
                return 87;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 4846) {
                return amount * 10 / 1000;
            }
            if (amount % 12 == 0) {
                return 28;
            }
            return 1;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 749) {
                return amount * 6 / 1000;
            }
            if (amount % 6 == 0) {
                return 31;
            }
            return 3;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 3 && amount > 5855) {
                return amount * 7 / 1000;
            }
            if (amount % 8 == 0) {
                return 43;
            }
            return 9;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 6716) {
                return amount * 30 / 1000;
            }
            if (amount % 12 == 0) {
                return 89;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 8235) {
                return amount * 27 / 1000;
            }
            if (amount % 10 == 0) {
                return 90;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 7663) {
                return amount * 24 / 1000;
            }
            if (amount % 5 == 0) {
                return 74;
            }
            return 4;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 6915) {
                return amount * 20 / 1000;
            }
            if (amount % 11 == 0) {
                return 10;
            }
            return 9;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 3 && amount > 2869) {
                return amount * 2 / 1000;
            }
            if (amount % 2 == 0) {
                return 15;
            }
            return 1;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 3 && amount > 6150) {
                return amount * 5 / 1000;
            }
            if (amount % 13 == 0) {
                return 4;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 2767) {
                return amount * 23 / 1000;
            }
            if (amount % 12 == 0) {
                return 82;
            }
            return 0;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 2 && amount > 1264) {
                return amount * 3 / 1000;
            }
            if (amount % 11 == 0) {
                return 98;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 4 && amount > 1580) {
                return amount * 29 / 1000;
            }
            if (amount % 13 == 0) {
                return 50;
            }
            return 1;
        }

        M18Quote calculate(M18Request req) {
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
            return new M18Quote(18, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M18Service service;

    M18(M18Service service) {
        this.service = service;
    }

    @PostMapping("/m18/quote")
    M18Quote quote(@RequestBody M18Request req) {
        return service.calculate(req);
    }
}
