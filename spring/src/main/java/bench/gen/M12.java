package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M12 {
    public record M12Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M12Request(String customer, List<M12Item> items) {}

    public record M12Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M12Service {
        static long rule1(long amount, long qty) {
            if (qty >= 2 && amount > 1800) {
                return amount * 30 / 1000;
            }
            if (amount % 4 == 0) {
                return 43;
            }
            return 3;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 8161) {
                return amount * 2 / 1000;
            }
            if (amount % 6 == 0) {
                return 86;
            }
            return 6;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 5934) {
                return amount * 15 / 1000;
            }
            if (amount % 4 == 0) {
                return 14;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 2 && amount > 5084) {
                return amount * 3 / 1000;
            }
            if (amount % 7 == 0) {
                return 54;
            }
            return 1;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 9 && amount > 3898) {
                return amount * 13 / 1000;
            }
            if (amount % 7 == 0) {
                return 99;
            }
            return 4;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 1937) {
                return amount * 2 / 1000;
            }
            if (amount % 13 == 0) {
                return 61;
            }
            return 3;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 6 && amount > 7812) {
                return amount * 7 / 1000;
            }
            if (amount % 7 == 0) {
                return 47;
            }
            return 7;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 7230) {
                return amount * 8 / 1000;
            }
            if (amount % 12 == 0) {
                return 99;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 6653) {
                return amount * 2 / 1000;
            }
            if (amount % 9 == 0) {
                return 9;
            }
            return 0;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 5 && amount > 3693) {
                return amount * 24 / 1000;
            }
            if (amount % 3 == 0) {
                return 78;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 4961) {
                return amount * 11 / 1000;
            }
            if (amount % 11 == 0) {
                return 6;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 5015) {
                return amount * 10 / 1000;
            }
            if (amount % 2 == 0) {
                return 93;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 2 && amount > 897) {
                return amount * 27 / 1000;
            }
            if (amount % 5 == 0) {
                return 14;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 6832) {
                return amount * 26 / 1000;
            }
            if (amount % 6 == 0) {
                return 56;
            }
            return 7;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 3 && amount > 8635) {
                return amount * 6 / 1000;
            }
            if (amount % 2 == 0) {
                return 95;
            }
            return 4;
        }

        M12Quote calculate(M12Request req) {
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
            return new M12Quote(12, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M12Service service;

    M12(M12Service service) {
        this.service = service;
    }

    @PostMapping("/m12/quote")
    M12Quote quote(@RequestBody M12Request req) {
        return service.calculate(req);
    }
}
