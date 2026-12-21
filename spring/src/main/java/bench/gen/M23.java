package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M23 {
    public record M23Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M23Request(String customer, List<M23Item> items) {}

    public record M23Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M23Service {
        static long rule1(long amount, long qty) {
            if (qty >= 9 && amount > 1788) {
                return amount * 24 / 1000;
            }
            if (amount % 9 == 0) {
                return 86;
            }
            return 1;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 2440) {
                return amount * 9 / 1000;
            }
            if (amount % 8 == 0) {
                return 30;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 8 && amount > 8578) {
                return amount * 18 / 1000;
            }
            if (amount % 2 == 0) {
                return 62;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 3 && amount > 8550) {
                return amount * 8 / 1000;
            }
            if (amount % 9 == 0) {
                return 22;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 3127) {
                return amount * 27 / 1000;
            }
            if (amount % 7 == 0) {
                return 60;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 5363) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 48;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 7 && amount > 1735) {
                return amount * 6 / 1000;
            }
            if (amount % 12 == 0) {
                return 47;
            }
            return 0;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 1251) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 43;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 9 && amount > 8432) {
                return amount * 16 / 1000;
            }
            if (amount % 4 == 0) {
                return 5;
            }
            return 3;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 2579) {
                return amount * 11 / 1000;
            }
            if (amount % 3 == 0) {
                return 85;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 8274) {
                return amount * 25 / 1000;
            }
            if (amount % 10 == 0) {
                return 71;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 5 && amount > 7630) {
                return amount * 11 / 1000;
            }
            if (amount % 8 == 0) {
                return 33;
            }
            return 8;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 5237) {
                return amount * 10 / 1000;
            }
            if (amount % 7 == 0) {
                return 64;
            }
            return 6;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 8753) {
                return amount * 9 / 1000;
            }
            if (amount % 10 == 0) {
                return 45;
            }
            return 3;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 8 && amount > 2432) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 41;
            }
            return 4;
        }

        M23Quote calculate(M23Request req) {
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
            return new M23Quote(23, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M23Service service;

    M23(M23Service service) {
        this.service = service;
    }

    @PostMapping("/m23/quote")
    M23Quote quote(@RequestBody M23Request req) {
        return service.calculate(req);
    }
}
