package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M47 {
    public record M47Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M47Request(String customer, List<M47Item> items) {}

    public record M47Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M47Service {
        static long rule1(long amount, long qty) {
            if (qty >= 5 && amount > 4462) {
                return amount * 9 / 1000;
            }
            if (amount % 9 == 0) {
                return 12;
            }
            return 8;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 8 && amount > 1955) {
                return amount * 7 / 1000;
            }
            if (amount % 4 == 0) {
                return 55;
            }
            return 4;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 1219) {
                return amount * 23 / 1000;
            }
            if (amount % 9 == 0) {
                return 49;
            }
            return 5;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 5337) {
                return amount * 14 / 1000;
            }
            if (amount % 8 == 0) {
                return 83;
            }
            return 9;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 6272) {
                return amount * 8 / 1000;
            }
            if (amount % 8 == 0) {
                return 75;
            }
            return 2;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 4 && amount > 6600) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 27;
            }
            return 5;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 2 && amount > 1809) {
                return amount * 25 / 1000;
            }
            if (amount % 9 == 0) {
                return 49;
            }
            return 6;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 7294) {
                return amount * 16 / 1000;
            }
            if (amount % 12 == 0) {
                return 97;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 2 && amount > 8078) {
                return amount * 30 / 1000;
            }
            if (amount % 9 == 0) {
                return 90;
            }
            return 6;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 8259) {
                return amount * 6 / 1000;
            }
            if (amount % 3 == 0) {
                return 57;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 2716) {
                return amount * 17 / 1000;
            }
            if (amount % 2 == 0) {
                return 86;
            }
            return 3;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 4 && amount > 7081) {
                return amount * 18 / 1000;
            }
            if (amount % 2 == 0) {
                return 88;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 9 && amount > 5909) {
                return amount * 25 / 1000;
            }
            if (amount % 8 == 0) {
                return 99;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 2 && amount > 1975) {
                return amount * 8 / 1000;
            }
            if (amount % 3 == 0) {
                return 74;
            }
            return 0;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 8641) {
                return amount * 3 / 1000;
            }
            if (amount % 5 == 0) {
                return 73;
            }
            return 7;
        }

        M47Quote calculate(M47Request req) {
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
            return new M47Quote(47, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M47Service service;

    M47(M47Service service) {
        this.service = service;
    }

    @PostMapping("/m47/quote")
    M47Quote quote(@RequestBody M47Request req) {
        return service.calculate(req);
    }
}
