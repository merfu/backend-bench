package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M20 {
    public record M20Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M20Request(String customer, List<M20Item> items) {}

    public record M20Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M20Service {
        static long rule1(long amount, long qty) {
            if (qty >= 9 && amount > 8711) {
                return amount * 6 / 1000;
            }
            if (amount % 8 == 0) {
                return 81;
            }
            return 3;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 8 && amount > 2578) {
                return amount * 18 / 1000;
            }
            if (amount % 11 == 0) {
                return 97;
            }
            return 9;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 6209) {
                return amount * 19 / 1000;
            }
            if (amount % 7 == 0) {
                return 67;
            }
            return 2;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 5797) {
                return amount * 6 / 1000;
            }
            if (amount % 9 == 0) {
                return 57;
            }
            return 4;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 4 && amount > 2565) {
                return amount * 11 / 1000;
            }
            if (amount % 9 == 0) {
                return 83;
            }
            return 3;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 9 && amount > 3638) {
                return amount * 9 / 1000;
            }
            if (amount % 6 == 0) {
                return 97;
            }
            return 9;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 3 && amount > 3055) {
                return amount * 8 / 1000;
            }
            if (amount % 13 == 0) {
                return 42;
            }
            return 9;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 6211) {
                return amount * 6 / 1000;
            }
            if (amount % 5 == 0) {
                return 42;
            }
            return 3;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 2167) {
                return amount * 6 / 1000;
            }
            if (amount % 12 == 0) {
                return 14;
            }
            return 3;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 2973) {
                return amount * 5 / 1000;
            }
            if (amount % 6 == 0) {
                return 94;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 7 && amount > 4986) {
                return amount * 7 / 1000;
            }
            if (amount % 3 == 0) {
                return 82;
            }
            return 1;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 5 && amount > 3882) {
                return amount * 29 / 1000;
            }
            if (amount % 8 == 0) {
                return 60;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 7037) {
                return amount * 28 / 1000;
            }
            if (amount % 8 == 0) {
                return 89;
            }
            return 3;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 5353) {
                return amount * 15 / 1000;
            }
            if (amount % 2 == 0) {
                return 19;
            }
            return 4;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 590) {
                return amount * 24 / 1000;
            }
            if (amount % 5 == 0) {
                return 56;
            }
            return 9;
        }

        M20Quote calculate(M20Request req) {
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
            return new M20Quote(20, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M20Service service;

    M20(M20Service service) {
        this.service = service;
    }

    @PostMapping("/m20/quote")
    M20Quote quote(@RequestBody M20Request req) {
        return service.calculate(req);
    }
}
