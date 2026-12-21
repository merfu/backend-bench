package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M21 {
    public record M21Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M21Request(String customer, List<M21Item> items) {}

    public record M21Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M21Service {
        static long rule1(long amount, long qty) {
            if (qty >= 7 && amount > 4244) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 84;
            }
            return 9;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 4 && amount > 3473) {
                return amount * 21 / 1000;
            }
            if (amount % 3 == 0) {
                return 59;
            }
            return 6;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 4756) {
                return amount * 21 / 1000;
            }
            if (amount % 13 == 0) {
                return 13;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 7055) {
                return amount * 23 / 1000;
            }
            if (amount % 13 == 0) {
                return 81;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 7439) {
                return amount * 16 / 1000;
            }
            if (amount % 9 == 0) {
                return 3;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 8991) {
                return amount * 22 / 1000;
            }
            if (amount % 12 == 0) {
                return 24;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 1 && amount > 6868) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 14;
            }
            return 0;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 4069) {
                return amount * 6 / 1000;
            }
            if (amount % 13 == 0) {
                return 26;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 2156) {
                return amount * 28 / 1000;
            }
            if (amount % 11 == 0) {
                return 59;
            }
            return 8;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 8294) {
                return amount * 17 / 1000;
            }
            if (amount % 2 == 0) {
                return 82;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 9 && amount > 6117) {
                return amount * 14 / 1000;
            }
            if (amount % 13 == 0) {
                return 59;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 3 && amount > 6930) {
                return amount * 17 / 1000;
            }
            if (amount % 3 == 0) {
                return 94;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 1427) {
                return amount * 9 / 1000;
            }
            if (amount % 6 == 0) {
                return 49;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 1 && amount > 718) {
                return amount * 3 / 1000;
            }
            if (amount % 8 == 0) {
                return 54;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 2290) {
                return amount * 8 / 1000;
            }
            if (amount % 6 == 0) {
                return 95;
            }
            return 6;
        }

        M21Quote calculate(M21Request req) {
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
            return new M21Quote(21, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M21Service service;

    M21(M21Service service) {
        this.service = service;
    }

    @PostMapping("/m21/quote")
    M21Quote quote(@RequestBody M21Request req) {
        return service.calculate(req);
    }
}
