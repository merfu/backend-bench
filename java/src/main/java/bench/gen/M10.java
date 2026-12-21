package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M10 {
    public record M10Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M10Request(String customer, List<M10Item> items) {}

    public record M10Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M10Service {
        static long rule1(long amount, long qty) {
            if (qty >= 7 && amount > 4410) {
                return amount * 10 / 1000;
            }
            if (amount % 9 == 0) {
                return 72;
            }
            return 6;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 3241) {
                return amount * 21 / 1000;
            }
            if (amount % 4 == 0) {
                return 10;
            }
            return 3;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 9 && amount > 8644) {
                return amount * 18 / 1000;
            }
            if (amount % 5 == 0) {
                return 58;
            }
            return 5;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 7502) {
                return amount * 5 / 1000;
            }
            if (amount % 10 == 0) {
                return 25;
            }
            return 3;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 3362) {
                return amount * 11 / 1000;
            }
            if (amount % 10 == 0) {
                return 12;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 6534) {
                return amount * 9 / 1000;
            }
            if (amount % 11 == 0) {
                return 26;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 6772) {
                return amount * 14 / 1000;
            }
            if (amount % 13 == 0) {
                return 68;
            }
            return 3;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 7 && amount > 4927) {
                return amount * 11 / 1000;
            }
            if (amount % 2 == 0) {
                return 64;
            }
            return 4;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 2562) {
                return amount * 22 / 1000;
            }
            if (amount % 10 == 0) {
                return 68;
            }
            return 3;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 4940) {
                return amount * 29 / 1000;
            }
            if (amount % 5 == 0) {
                return 50;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 7575) {
                return amount * 10 / 1000;
            }
            if (amount % 2 == 0) {
                return 17;
            }
            return 0;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 7 && amount > 8254) {
                return amount * 19 / 1000;
            }
            if (amount % 9 == 0) {
                return 1;
            }
            return 1;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 7 && amount > 8170) {
                return amount * 15 / 1000;
            }
            if (amount % 5 == 0) {
                return 14;
            }
            return 3;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 3 && amount > 2991) {
                return amount * 17 / 1000;
            }
            if (amount % 12 == 0) {
                return 14;
            }
            return 7;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 1147) {
                return amount * 1 / 1000;
            }
            if (amount % 4 == 0) {
                return 30;
            }
            return 9;
        }

        M10Quote calculate(M10Request req) {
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
            return new M10Quote(10, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M10Service service;

    M10(M10Service service) {
        this.service = service;
    }

    @PostMapping("/m10/quote")
    M10Quote quote(@RequestBody M10Request req) {
        return service.calculate(req);
    }
}
