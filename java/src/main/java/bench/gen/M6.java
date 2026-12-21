package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M6 {
    public record M6Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M6Request(String customer, List<M6Item> items) {}

    public record M6Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M6Service {
        static long rule1(long amount, long qty) {
            if (qty >= 7 && amount > 5931) {
                return amount * 17 / 1000;
            }
            if (amount % 11 == 0) {
                return 38;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 2348) {
                return amount * 30 / 1000;
            }
            if (amount % 5 == 0) {
                return 14;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 4955) {
                return amount * 2 / 1000;
            }
            if (amount % 4 == 0) {
                return 35;
            }
            return 2;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 7 && amount > 4737) {
                return amount * 13 / 1000;
            }
            if (amount % 4 == 0) {
                return 69;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 8 && amount > 5858) {
                return amount * 3 / 1000;
            }
            if (amount % 6 == 0) {
                return 8;
            }
            return 2;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 1686) {
                return amount * 9 / 1000;
            }
            if (amount % 2 == 0) {
                return 82;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 1872) {
                return amount * 20 / 1000;
            }
            if (amount % 5 == 0) {
                return 9;
            }
            return 4;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 2 && amount > 7934) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 71;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 2617) {
                return amount * 2 / 1000;
            }
            if (amount % 10 == 0) {
                return 91;
            }
            return 3;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 3145) {
                return amount * 9 / 1000;
            }
            if (amount % 2 == 0) {
                return 24;
            }
            return 3;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 5 && amount > 5497) {
                return amount * 17 / 1000;
            }
            if (amount % 5 == 0) {
                return 38;
            }
            return 7;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 3414) {
                return amount * 9 / 1000;
            }
            if (amount % 7 == 0) {
                return 3;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 751) {
                return amount * 1 / 1000;
            }
            if (amount % 13 == 0) {
                return 65;
            }
            return 8;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 4 && amount > 8925) {
                return amount * 16 / 1000;
            }
            if (amount % 5 == 0) {
                return 58;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 8610) {
                return amount * 18 / 1000;
            }
            if (amount % 8 == 0) {
                return 65;
            }
            return 4;
        }

        M6Quote calculate(M6Request req) {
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
            return new M6Quote(6, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M6Service service;

    M6(M6Service service) {
        this.service = service;
    }

    @PostMapping("/m6/quote")
    M6Quote quote(@RequestBody M6Request req) {
        return service.calculate(req);
    }
}
