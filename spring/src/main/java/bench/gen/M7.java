package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M7 {
    public record M7Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M7Request(String customer, List<M7Item> items) {}

    public record M7Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M7Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 4261) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 91;
            }
            return 2;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 6194) {
                return amount * 2 / 1000;
            }
            if (amount % 4 == 0) {
                return 2;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 7557) {
                return amount * 6 / 1000;
            }
            if (amount % 2 == 0) {
                return 11;
            }
            return 6;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 9 && amount > 5119) {
                return amount * 20 / 1000;
            }
            if (amount % 5 == 0) {
                return 89;
            }
            return 4;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 1 && amount > 8027) {
                return amount * 6 / 1000;
            }
            if (amount % 4 == 0) {
                return 35;
            }
            return 7;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 1 && amount > 4812) {
                return amount * 12 / 1000;
            }
            if (amount % 7 == 0) {
                return 71;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 1064) {
                return amount * 29 / 1000;
            }
            if (amount % 6 == 0) {
                return 28;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 3 && amount > 517) {
                return amount * 11 / 1000;
            }
            if (amount % 8 == 0) {
                return 11;
            }
            return 7;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 8737) {
                return amount * 21 / 1000;
            }
            if (amount % 5 == 0) {
                return 32;
            }
            return 8;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 1988) {
                return amount * 9 / 1000;
            }
            if (amount % 3 == 0) {
                return 19;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 1 && amount > 6954) {
                return amount * 1 / 1000;
            }
            if (amount % 6 == 0) {
                return 39;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 3043) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 77;
            }
            return 6;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 8596) {
                return amount * 5 / 1000;
            }
            if (amount % 6 == 0) {
                return 93;
            }
            return 9;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 3 && amount > 1217) {
                return amount * 27 / 1000;
            }
            if (amount % 13 == 0) {
                return 66;
            }
            return 6;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 2782) {
                return amount * 30 / 1000;
            }
            if (amount % 10 == 0) {
                return 97;
            }
            return 8;
        }

        M7Quote calculate(M7Request req) {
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
            return new M7Quote(7, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M7Service service;

    M7(M7Service service) {
        this.service = service;
    }

    @PostMapping("/m7/quote")
    M7Quote quote(@RequestBody M7Request req) {
        return service.calculate(req);
    }
}
