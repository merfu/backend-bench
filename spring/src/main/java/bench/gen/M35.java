package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M35 {
    public record M35Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M35Request(String customer, List<M35Item> items) {}

    public record M35Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M35Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 4918) {
                return amount * 18 / 1000;
            }
            if (amount % 4 == 0) {
                return 72;
            }
            return 7;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 8 && amount > 4435) {
                return amount * 6 / 1000;
            }
            if (amount % 7 == 0) {
                return 46;
            }
            return 3;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 7 && amount > 6675) {
                return amount * 21 / 1000;
            }
            if (amount % 11 == 0) {
                return 27;
            }
            return 4;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 8 && amount > 8771) {
                return amount * 7 / 1000;
            }
            if (amount % 5 == 0) {
                return 58;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 7714) {
                return amount * 19 / 1000;
            }
            if (amount % 7 == 0) {
                return 69;
            }
            return 3;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 8859) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 97;
            }
            return 1;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 9 && amount > 1998) {
                return amount * 18 / 1000;
            }
            if (amount % 6 == 0) {
                return 95;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 2876) {
                return amount * 10 / 1000;
            }
            if (amount % 2 == 0) {
                return 50;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 3 && amount > 4293) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 85;
            }
            return 1;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 6422) {
                return amount * 26 / 1000;
            }
            if (amount % 10 == 0) {
                return 98;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 1579) {
                return amount * 23 / 1000;
            }
            if (amount % 6 == 0) {
                return 12;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 5 && amount > 2566) {
                return amount * 27 / 1000;
            }
            if (amount % 13 == 0) {
                return 52;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 6 && amount > 7108) {
                return amount * 28 / 1000;
            }
            if (amount % 9 == 0) {
                return 81;
            }
            return 2;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 5 && amount > 3390) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 87;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 7 && amount > 913) {
                return amount * 22 / 1000;
            }
            if (amount % 13 == 0) {
                return 90;
            }
            return 7;
        }

        M35Quote calculate(M35Request req) {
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
            return new M35Quote(35, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M35Service service;

    M35(M35Service service) {
        this.service = service;
    }

    @PostMapping("/m35/quote")
    M35Quote quote(@RequestBody M35Request req) {
        return service.calculate(req);
    }
}
