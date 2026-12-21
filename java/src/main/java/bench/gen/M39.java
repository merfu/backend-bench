package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M39 {
    public record M39Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M39Request(String customer, List<M39Item> items) {}

    public record M39Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M39Service {
        static long rule1(long amount, long qty) {
            if (qty >= 7 && amount > 1834) {
                return amount * 26 / 1000;
            }
            if (amount % 2 == 0) {
                return 93;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 5 && amount > 7399) {
                return amount * 12 / 1000;
            }
            if (amount % 9 == 0) {
                return 85;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 6126) {
                return amount * 17 / 1000;
            }
            if (amount % 12 == 0) {
                return 4;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 7829) {
                return amount * 23 / 1000;
            }
            if (amount % 3 == 0) {
                return 19;
            }
            return 9;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 6 && amount > 7321) {
                return amount * 12 / 1000;
            }
            if (amount % 10 == 0) {
                return 31;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 6993) {
                return amount * 9 / 1000;
            }
            if (amount % 3 == 0) {
                return 30;
            }
            return 2;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 2339) {
                return amount * 8 / 1000;
            }
            if (amount % 6 == 0) {
                return 84;
            }
            return 1;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 4621) {
                return amount * 23 / 1000;
            }
            if (amount % 9 == 0) {
                return 30;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 4211) {
                return amount * 18 / 1000;
            }
            if (amount % 11 == 0) {
                return 90;
            }
            return 1;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 9 && amount > 1814) {
                return amount * 28 / 1000;
            }
            if (amount % 8 == 0) {
                return 87;
            }
            return 1;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 2700) {
                return amount * 28 / 1000;
            }
            if (amount % 10 == 0) {
                return 71;
            }
            return 8;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 8940) {
                return amount * 4 / 1000;
            }
            if (amount % 9 == 0) {
                return 88;
            }
            return 6;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 9 && amount > 3305) {
                return amount * 7 / 1000;
            }
            if (amount % 11 == 0) {
                return 61;
            }
            return 1;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 3 && amount > 6617) {
                return amount * 25 / 1000;
            }
            if (amount % 11 == 0) {
                return 8;
            }
            return 6;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 4 && amount > 1273) {
                return amount * 12 / 1000;
            }
            if (amount % 2 == 0) {
                return 2;
            }
            return 9;
        }

        M39Quote calculate(M39Request req) {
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
            return new M39Quote(39, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M39Service service;

    M39(M39Service service) {
        this.service = service;
    }

    @PostMapping("/m39/quote")
    M39Quote quote(@RequestBody M39Request req) {
        return service.calculate(req);
    }
}
