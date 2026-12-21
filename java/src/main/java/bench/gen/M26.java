package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M26 {
    public record M26Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M26Request(String customer, List<M26Item> items) {}

    public record M26Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M26Service {
        static long rule1(long amount, long qty) {
            if (qty >= 5 && amount > 2804) {
                return amount * 26 / 1000;
            }
            if (amount % 11 == 0) {
                return 19;
            }
            return 4;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 8691) {
                return amount * 12 / 1000;
            }
            if (amount % 10 == 0) {
                return 11;
            }
            return 8;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 9 && amount > 8442) {
                return amount * 26 / 1000;
            }
            if (amount % 8 == 0) {
                return 26;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 1443) {
                return amount * 22 / 1000;
            }
            if (amount % 8 == 0) {
                return 60;
            }
            return 3;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 653) {
                return amount * 26 / 1000;
            }
            if (amount % 8 == 0) {
                return 59;
            }
            return 8;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 2 && amount > 6318) {
                return amount * 25 / 1000;
            }
            if (amount % 3 == 0) {
                return 30;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 9 && amount > 4752) {
                return amount * 29 / 1000;
            }
            if (amount % 10 == 0) {
                return 42;
            }
            return 7;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 3807) {
                return amount * 7 / 1000;
            }
            if (amount % 5 == 0) {
                return 25;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 3 && amount > 5248) {
                return amount * 12 / 1000;
            }
            if (amount % 11 == 0) {
                return 73;
            }
            return 5;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 8974) {
                return amount * 28 / 1000;
            }
            if (amount % 4 == 0) {
                return 32;
            }
            return 0;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 6628) {
                return amount * 28 / 1000;
            }
            if (amount % 3 == 0) {
                return 48;
            }
            return 7;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 2 && amount > 3058) {
                return amount * 11 / 1000;
            }
            if (amount % 11 == 0) {
                return 4;
            }
            return 5;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 837) {
                return amount * 4 / 1000;
            }
            if (amount % 2 == 0) {
                return 27;
            }
            return 9;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 8 && amount > 3999) {
                return amount * 9 / 1000;
            }
            if (amount % 6 == 0) {
                return 55;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 8 && amount > 2644) {
                return amount * 9 / 1000;
            }
            if (amount % 2 == 0) {
                return 44;
            }
            return 3;
        }

        M26Quote calculate(M26Request req) {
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
            return new M26Quote(26, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M26Service service;

    M26(M26Service service) {
        this.service = service;
    }

    @PostMapping("/m26/quote")
    M26Quote quote(@RequestBody M26Request req) {
        return service.calculate(req);
    }
}
