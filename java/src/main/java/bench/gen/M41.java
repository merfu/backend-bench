package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M41 {
    public record M41Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M41Request(String customer, List<M41Item> items) {}

    public record M41Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M41Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 3963) {
                return amount * 6 / 1000;
            }
            if (amount % 7 == 0) {
                return 94;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 6 && amount > 8174) {
                return amount * 13 / 1000;
            }
            if (amount % 7 == 0) {
                return 41;
            }
            return 0;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 8420) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 3;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 1243) {
                return amount * 21 / 1000;
            }
            if (amount % 4 == 0) {
                return 94;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 6798) {
                return amount * 9 / 1000;
            }
            if (amount % 3 == 0) {
                return 65;
            }
            return 4;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 6 && amount > 2778) {
                return amount * 23 / 1000;
            }
            if (amount % 2 == 0) {
                return 72;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 7483) {
                return amount * 21 / 1000;
            }
            if (amount % 11 == 0) {
                return 82;
            }
            return 1;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 6 && amount > 5113) {
                return amount * 26 / 1000;
            }
            if (amount % 5 == 0) {
                return 19;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 6095) {
                return amount * 24 / 1000;
            }
            if (amount % 7 == 0) {
                return 66;
            }
            return 3;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 6 && amount > 7151) {
                return amount * 11 / 1000;
            }
            if (amount % 2 == 0) {
                return 91;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 8388) {
                return amount * 17 / 1000;
            }
            if (amount % 7 == 0) {
                return 32;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 2970) {
                return amount * 5 / 1000;
            }
            if (amount % 5 == 0) {
                return 1;
            }
            return 7;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 7799) {
                return amount * 13 / 1000;
            }
            if (amount % 11 == 0) {
                return 99;
            }
            return 4;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 3 && amount > 1586) {
                return amount * 5 / 1000;
            }
            if (amount % 6 == 0) {
                return 93;
            }
            return 4;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 6078) {
                return amount * 3 / 1000;
            }
            if (amount % 5 == 0) {
                return 75;
            }
            return 1;
        }

        M41Quote calculate(M41Request req) {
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
            return new M41Quote(41, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M41Service service;

    M41(M41Service service) {
        this.service = service;
    }

    @PostMapping("/m41/quote")
    M41Quote quote(@RequestBody M41Request req) {
        return service.calculate(req);
    }
}
