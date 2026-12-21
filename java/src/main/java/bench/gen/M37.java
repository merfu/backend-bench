package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M37 {
    public record M37Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M37Request(String customer, List<M37Item> items) {}

    public record M37Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M37Service {
        static long rule1(long amount, long qty) {
            if (qty >= 6 && amount > 7244) {
                return amount * 3 / 1000;
            }
            if (amount % 5 == 0) {
                return 82;
            }
            return 4;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 2737) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 63;
            }
            return 7;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 4460) {
                return amount * 1 / 1000;
            }
            if (amount % 10 == 0) {
                return 89;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 3 && amount > 6258) {
                return amount * 23 / 1000;
            }
            if (amount % 6 == 0) {
                return 18;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 4 && amount > 5965) {
                return amount * 21 / 1000;
            }
            if (amount % 3 == 0) {
                return 71;
            }
            return 6;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 3 && amount > 3036) {
                return amount * 20 / 1000;
            }
            if (amount % 9 == 0) {
                return 99;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 2375) {
                return amount * 23 / 1000;
            }
            if (amount % 6 == 0) {
                return 2;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 8 && amount > 3882) {
                return amount * 2 / 1000;
            }
            if (amount % 2 == 0) {
                return 36;
            }
            return 4;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 4 && amount > 2311) {
                return amount * 23 / 1000;
            }
            if (amount % 6 == 0) {
                return 58;
            }
            return 1;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 3 && amount > 5816) {
                return amount * 15 / 1000;
            }
            if (amount % 9 == 0) {
                return 73;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 5 && amount > 3254) {
                return amount * 18 / 1000;
            }
            if (amount % 3 == 0) {
                return 6;
            }
            return 0;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 8 && amount > 8454) {
                return amount * 3 / 1000;
            }
            if (amount % 13 == 0) {
                return 92;
            }
            return 5;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 2282) {
                return amount * 21 / 1000;
            }
            if (amount % 9 == 0) {
                return 56;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 5772) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 12;
            }
            return 4;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 4530) {
                return amount * 3 / 1000;
            }
            if (amount % 4 == 0) {
                return 96;
            }
            return 0;
        }

        M37Quote calculate(M37Request req) {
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
            return new M37Quote(37, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M37Service service;

    M37(M37Service service) {
        this.service = service;
    }

    @PostMapping("/m37/quote")
    M37Quote quote(@RequestBody M37Request req) {
        return service.calculate(req);
    }
}
