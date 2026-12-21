package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M48 {
    public record M48Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M48Request(String customer, List<M48Item> items) {}

    public record M48Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M48Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 3774) {
                return amount * 23 / 1000;
            }
            if (amount % 7 == 0) {
                return 62;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 7347) {
                return amount * 27 / 1000;
            }
            if (amount % 11 == 0) {
                return 18;
            }
            return 6;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 2884) {
                return amount * 11 / 1000;
            }
            if (amount % 7 == 0) {
                return 25;
            }
            return 8;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 3549) {
                return amount * 18 / 1000;
            }
            if (amount % 6 == 0) {
                return 67;
            }
            return 4;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 5628) {
                return amount * 13 / 1000;
            }
            if (amount % 6 == 0) {
                return 85;
            }
            return 4;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 9 && amount > 6968) {
                return amount * 17 / 1000;
            }
            if (amount % 8 == 0) {
                return 88;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 5488) {
                return amount * 8 / 1000;
            }
            if (amount % 8 == 0) {
                return 56;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 5496) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 7;
            }
            return 3;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 9 && amount > 6624) {
                return amount * 30 / 1000;
            }
            if (amount % 9 == 0) {
                return 85;
            }
            return 7;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 3 && amount > 6492) {
                return amount * 30 / 1000;
            }
            if (amount % 7 == 0) {
                return 26;
            }
            return 7;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 9 && amount > 1338) {
                return amount * 24 / 1000;
            }
            if (amount % 7 == 0) {
                return 2;
            }
            return 8;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 7199) {
                return amount * 19 / 1000;
            }
            if (amount % 7 == 0) {
                return 5;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 4 && amount > 7694) {
                return amount * 10 / 1000;
            }
            if (amount % 5 == 0) {
                return 91;
            }
            return 3;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 7151) {
                return amount * 30 / 1000;
            }
            if (amount % 13 == 0) {
                return 57;
            }
            return 3;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 4 && amount > 1445) {
                return amount * 6 / 1000;
            }
            if (amount % 8 == 0) {
                return 82;
            }
            return 1;
        }

        M48Quote calculate(M48Request req) {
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
            return new M48Quote(48, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M48Service service;

    M48(M48Service service) {
        this.service = service;
    }

    @PostMapping("/m48/quote")
    M48Quote quote(@RequestBody M48Request req) {
        return service.calculate(req);
    }
}
