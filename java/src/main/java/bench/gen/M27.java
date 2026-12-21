package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M27 {
    public record M27Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M27Request(String customer, List<M27Item> items) {}

    public record M27Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M27Service {
        static long rule1(long amount, long qty) {
            if (qty >= 3 && amount > 6696) {
                return amount * 3 / 1000;
            }
            if (amount % 2 == 0) {
                return 7;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 6556) {
                return amount * 28 / 1000;
            }
            if (amount % 13 == 0) {
                return 59;
            }
            return 7;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 2 && amount > 7010) {
                return amount * 30 / 1000;
            }
            if (amount % 3 == 0) {
                return 91;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 5721) {
                return amount * 19 / 1000;
            }
            if (amount % 5 == 0) {
                return 83;
            }
            return 1;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 6940) {
                return amount * 6 / 1000;
            }
            if (amount % 9 == 0) {
                return 21;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 4132) {
                return amount * 6 / 1000;
            }
            if (amount % 2 == 0) {
                return 33;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 1 && amount > 955) {
                return amount * 27 / 1000;
            }
            if (amount % 2 == 0) {
                return 34;
            }
            return 8;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 1413) {
                return amount * 4 / 1000;
            }
            if (amount % 4 == 0) {
                return 41;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 4 && amount > 5395) {
                return amount * 19 / 1000;
            }
            if (amount % 11 == 0) {
                return 57;
            }
            return 1;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 5807) {
                return amount * 12 / 1000;
            }
            if (amount % 6 == 0) {
                return 50;
            }
            return 1;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 8385) {
                return amount * 13 / 1000;
            }
            if (amount % 4 == 0) {
                return 57;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 3 && amount > 706) {
                return amount * 15 / 1000;
            }
            if (amount % 13 == 0) {
                return 25;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 3 && amount > 4113) {
                return amount * 3 / 1000;
            }
            if (amount % 11 == 0) {
                return 48;
            }
            return 2;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 2089) {
                return amount * 30 / 1000;
            }
            if (amount % 8 == 0) {
                return 3;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 8 && amount > 6066) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 62;
            }
            return 1;
        }

        M27Quote calculate(M27Request req) {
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
            return new M27Quote(27, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M27Service service;

    M27(M27Service service) {
        this.service = service;
    }

    @PostMapping("/m27/quote")
    M27Quote quote(@RequestBody M27Request req) {
        return service.calculate(req);
    }
}
