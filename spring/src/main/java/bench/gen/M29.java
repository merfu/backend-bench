package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M29 {
    public record M29Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M29Request(String customer, List<M29Item> items) {}

    public record M29Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M29Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 5546) {
                return amount * 7 / 1000;
            }
            if (amount % 2 == 0) {
                return 9;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 1407) {
                return amount * 17 / 1000;
            }
            if (amount % 7 == 0) {
                return 43;
            }
            return 4;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 8 && amount > 1979) {
                return amount * 1 / 1000;
            }
            if (amount % 8 == 0) {
                return 98;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 3 && amount > 4862) {
                return amount * 8 / 1000;
            }
            if (amount % 4 == 0) {
                return 73;
            }
            return 5;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 3178) {
                return amount * 23 / 1000;
            }
            if (amount % 7 == 0) {
                return 74;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 1 && amount > 6335) {
                return amount * 17 / 1000;
            }
            if (amount % 9 == 0) {
                return 67;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 2 && amount > 6344) {
                return amount * 23 / 1000;
            }
            if (amount % 5 == 0) {
                return 42;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 5276) {
                return amount * 28 / 1000;
            }
            if (amount % 3 == 0) {
                return 94;
            }
            return 7;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 8910) {
                return amount * 1 / 1000;
            }
            if (amount % 10 == 0) {
                return 69;
            }
            return 2;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 4490) {
                return amount * 3 / 1000;
            }
            if (amount % 5 == 0) {
                return 80;
            }
            return 2;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 3 && amount > 2182) {
                return amount * 10 / 1000;
            }
            if (amount % 6 == 0) {
                return 72;
            }
            return 0;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 1 && amount > 2080) {
                return amount * 30 / 1000;
            }
            if (amount % 13 == 0) {
                return 95;
            }
            return 3;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 789) {
                return amount * 27 / 1000;
            }
            if (amount % 11 == 0) {
                return 82;
            }
            return 9;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 4405) {
                return amount * 23 / 1000;
            }
            if (amount % 9 == 0) {
                return 14;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 3432) {
                return amount * 2 / 1000;
            }
            if (amount % 6 == 0) {
                return 16;
            }
            return 7;
        }

        M29Quote calculate(M29Request req) {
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
            return new M29Quote(29, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M29Service service;

    M29(M29Service service) {
        this.service = service;
    }

    @PostMapping("/m29/quote")
    M29Quote quote(@RequestBody M29Request req) {
        return service.calculate(req);
    }
}
