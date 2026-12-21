package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M36 {
    public record M36Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M36Request(String customer, List<M36Item> items) {}

    public record M36Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M36Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 7062) {
                return amount * 12 / 1000;
            }
            if (amount % 12 == 0) {
                return 13;
            }
            return 2;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 5 && amount > 2387) {
                return amount * 9 / 1000;
            }
            if (amount % 11 == 0) {
                return 94;
            }
            return 3;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 7129) {
                return amount * 2 / 1000;
            }
            if (amount % 11 == 0) {
                return 21;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 5465) {
                return amount * 5 / 1000;
            }
            if (amount % 8 == 0) {
                return 95;
            }
            return 0;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 5594) {
                return amount * 21 / 1000;
            }
            if (amount % 12 == 0) {
                return 23;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 8657) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 33;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 6 && amount > 515) {
                return amount * 4 / 1000;
            }
            if (amount % 12 == 0) {
                return 37;
            }
            return 0;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 4505) {
                return amount * 22 / 1000;
            }
            if (amount % 3 == 0) {
                return 5;
            }
            return 5;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 4 && amount > 6163) {
                return amount * 24 / 1000;
            }
            if (amount % 3 == 0) {
                return 54;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 5106) {
                return amount * 17 / 1000;
            }
            if (amount % 3 == 0) {
                return 45;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 6075) {
                return amount * 23 / 1000;
            }
            if (amount % 10 == 0) {
                return 95;
            }
            return 7;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 1389) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 27;
            }
            return 6;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 9 && amount > 2591) {
                return amount * 16 / 1000;
            }
            if (amount % 5 == 0) {
                return 6;
            }
            return 8;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 5 && amount > 3359) {
                return amount * 18 / 1000;
            }
            if (amount % 4 == 0) {
                return 82;
            }
            return 3;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 4764) {
                return amount * 8 / 1000;
            }
            if (amount % 2 == 0) {
                return 22;
            }
            return 5;
        }

        M36Quote calculate(M36Request req) {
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
            return new M36Quote(36, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M36Service service;

    M36(M36Service service) {
        this.service = service;
    }

    @PostMapping("/m36/quote")
    M36Quote quote(@RequestBody M36Request req) {
        return service.calculate(req);
    }
}
