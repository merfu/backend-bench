package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M17 {
    public record M17Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M17Request(String customer, List<M17Item> items) {}

    public record M17Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M17Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 8501) {
                return amount * 8 / 1000;
            }
            if (amount % 11 == 0) {
                return 84;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 1 && amount > 1391) {
                return amount * 1 / 1000;
            }
            if (amount % 11 == 0) {
                return 46;
            }
            return 4;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 2 && amount > 6351) {
                return amount * 18 / 1000;
            }
            if (amount % 5 == 0) {
                return 53;
            }
            return 9;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 2690) {
                return amount * 7 / 1000;
            }
            if (amount % 7 == 0) {
                return 80;
            }
            return 7;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 3 && amount > 2707) {
                return amount * 1 / 1000;
            }
            if (amount % 5 == 0) {
                return 91;
            }
            return 2;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 2069) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 19;
            }
            return 4;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 4829) {
                return amount * 1 / 1000;
            }
            if (amount % 2 == 0) {
                return 83;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 6 && amount > 7770) {
                return amount * 20 / 1000;
            }
            if (amount % 10 == 0) {
                return 94;
            }
            return 7;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 4 && amount > 3204) {
                return amount * 29 / 1000;
            }
            if (amount % 2 == 0) {
                return 6;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 9 && amount > 913) {
                return amount * 13 / 1000;
            }
            if (amount % 4 == 0) {
                return 31;
            }
            return 2;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 2218) {
                return amount * 1 / 1000;
            }
            if (amount % 11 == 0) {
                return 71;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 3 && amount > 7269) {
                return amount * 7 / 1000;
            }
            if (amount % 10 == 0) {
                return 78;
            }
            return 8;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 3361) {
                return amount * 17 / 1000;
            }
            if (amount % 6 == 0) {
                return 9;
            }
            return 4;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 8330) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 1;
            }
            return 6;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 8122) {
                return amount * 3 / 1000;
            }
            if (amount % 13 == 0) {
                return 84;
            }
            return 7;
        }

        M17Quote calculate(M17Request req) {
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
            return new M17Quote(17, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M17Service service;

    M17(M17Service service) {
        this.service = service;
    }

    @PostMapping("/m17/quote")
    M17Quote quote(@RequestBody M17Request req) {
        return service.calculate(req);
    }
}
