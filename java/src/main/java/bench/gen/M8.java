package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M8 {
    public record M8Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M8Request(String customer, List<M8Item> items) {}

    public record M8Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M8Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 4267) {
                return amount * 3 / 1000;
            }
            if (amount % 2 == 0) {
                return 6;
            }
            return 2;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 6 && amount > 2218) {
                return amount * 13 / 1000;
            }
            if (amount % 9 == 0) {
                return 72;
            }
            return 0;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 4506) {
                return amount * 16 / 1000;
            }
            if (amount % 6 == 0) {
                return 1;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 2 && amount > 8740) {
                return amount * 29 / 1000;
            }
            if (amount % 10 == 0) {
                return 12;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 8263) {
                return amount * 9 / 1000;
            }
            if (amount % 3 == 0) {
                return 34;
            }
            return 3;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 4280) {
                return amount * 24 / 1000;
            }
            if (amount % 12 == 0) {
                return 59;
            }
            return 7;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 1757) {
                return amount * 16 / 1000;
            }
            if (amount % 12 == 0) {
                return 37;
            }
            return 0;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 1769) {
                return amount * 20 / 1000;
            }
            if (amount % 4 == 0) {
                return 43;
            }
            return 4;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 2686) {
                return amount * 1 / 1000;
            }
            if (amount % 9 == 0) {
                return 8;
            }
            return 7;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 5 && amount > 2130) {
                return amount * 23 / 1000;
            }
            if (amount % 5 == 0) {
                return 87;
            }
            return 7;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 5 && amount > 8962) {
                return amount * 10 / 1000;
            }
            if (amount % 9 == 0) {
                return 60;
            }
            return 7;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 3764) {
                return amount * 10 / 1000;
            }
            if (amount % 3 == 0) {
                return 61;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 8019) {
                return amount * 3 / 1000;
            }
            if (amount % 10 == 0) {
                return 58;
            }
            return 4;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 7 && amount > 3937) {
                return amount * 30 / 1000;
            }
            if (amount % 5 == 0) {
                return 10;
            }
            return 9;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 2822) {
                return amount * 24 / 1000;
            }
            if (amount % 10 == 0) {
                return 34;
            }
            return 5;
        }

        M8Quote calculate(M8Request req) {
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
            return new M8Quote(8, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M8Service service;

    M8(M8Service service) {
        this.service = service;
    }

    @PostMapping("/m8/quote")
    M8Quote quote(@RequestBody M8Request req) {
        return service.calculate(req);
    }
}
