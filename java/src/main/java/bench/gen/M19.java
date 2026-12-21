package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M19 {
    public record M19Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M19Request(String customer, List<M19Item> items) {}

    public record M19Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M19Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 3870) {
                return amount * 7 / 1000;
            }
            if (amount % 3 == 0) {
                return 5;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 5208) {
                return amount * 16 / 1000;
            }
            if (amount % 3 == 0) {
                return 17;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 5324) {
                return amount * 11 / 1000;
            }
            if (amount % 7 == 0) {
                return 55;
            }
            return 4;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 6249) {
                return amount * 9 / 1000;
            }
            if (amount % 6 == 0) {
                return 7;
            }
            return 5;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 6 && amount > 8753) {
                return amount * 16 / 1000;
            }
            if (amount % 6 == 0) {
                return 80;
            }
            return 0;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 1011) {
                return amount * 14 / 1000;
            }
            if (amount % 10 == 0) {
                return 99;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 6 && amount > 8183) {
                return amount * 23 / 1000;
            }
            if (amount % 2 == 0) {
                return 69;
            }
            return 9;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 4 && amount > 1989) {
                return amount * 19 / 1000;
            }
            if (amount % 6 == 0) {
                return 22;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 3810) {
                return amount * 10 / 1000;
            }
            if (amount % 2 == 0) {
                return 1;
            }
            return 5;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 8 && amount > 2067) {
                return amount * 16 / 1000;
            }
            if (amount % 13 == 0) {
                return 24;
            }
            return 7;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 8940) {
                return amount * 9 / 1000;
            }
            if (amount % 11 == 0) {
                return 21;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 4 && amount > 4293) {
                return amount * 16 / 1000;
            }
            if (amount % 4 == 0) {
                return 15;
            }
            return 1;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 8 && amount > 2213) {
                return amount * 21 / 1000;
            }
            if (amount % 7 == 0) {
                return 46;
            }
            return 1;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 7 && amount > 6965) {
                return amount * 29 / 1000;
            }
            if (amount % 13 == 0) {
                return 12;
            }
            return 6;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 1 && amount > 6594) {
                return amount * 7 / 1000;
            }
            if (amount % 6 == 0) {
                return 34;
            }
            return 6;
        }

        M19Quote calculate(M19Request req) {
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
            return new M19Quote(19, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M19Service service;

    M19(M19Service service) {
        this.service = service;
    }

    @PostMapping("/m19/quote")
    M19Quote quote(@RequestBody M19Request req) {
        return service.calculate(req);
    }
}
