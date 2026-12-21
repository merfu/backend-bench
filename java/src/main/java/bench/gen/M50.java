package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M50 {
    public record M50Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M50Request(String customer, List<M50Item> items) {}

    public record M50Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M50Service {
        static long rule1(long amount, long qty) {
            if (qty >= 8 && amount > 2023) {
                return amount * 7 / 1000;
            }
            if (amount % 9 == 0) {
                return 36;
            }
            return 4;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 1948) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 61;
            }
            return 4;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 5412) {
                return amount * 2 / 1000;
            }
            if (amount % 11 == 0) {
                return 77;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 6140) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 85;
            }
            return 4;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 3317) {
                return amount * 11 / 1000;
            }
            if (amount % 7 == 0) {
                return 58;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 5899) {
                return amount * 24 / 1000;
            }
            if (amount % 7 == 0) {
                return 23;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 1637) {
                return amount * 24 / 1000;
            }
            if (amount % 10 == 0) {
                return 59;
            }
            return 1;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 2350) {
                return amount * 26 / 1000;
            }
            if (amount % 4 == 0) {
                return 77;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 1088) {
                return amount * 2 / 1000;
            }
            if (amount % 2 == 0) {
                return 66;
            }
            return 9;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 7266) {
                return amount * 21 / 1000;
            }
            if (amount % 13 == 0) {
                return 17;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 1749) {
                return amount * 12 / 1000;
            }
            if (amount % 13 == 0) {
                return 85;
            }
            return 2;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 3280) {
                return amount * 22 / 1000;
            }
            if (amount % 3 == 0) {
                return 43;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 8 && amount > 5470) {
                return amount * 5 / 1000;
            }
            if (amount % 6 == 0) {
                return 13;
            }
            return 1;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 2418) {
                return amount * 5 / 1000;
            }
            if (amount % 9 == 0) {
                return 35;
            }
            return 8;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 2426) {
                return amount * 11 / 1000;
            }
            if (amount % 9 == 0) {
                return 32;
            }
            return 2;
        }

        M50Quote calculate(M50Request req) {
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
            return new M50Quote(50, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M50Service service;

    M50(M50Service service) {
        this.service = service;
    }

    @PostMapping("/m50/quote")
    M50Quote quote(@RequestBody M50Request req) {
        return service.calculate(req);
    }
}
