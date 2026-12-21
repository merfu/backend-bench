package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M30 {
    public record M30Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M30Request(String customer, List<M30Item> items) {}

    public record M30Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M30Service {
        static long rule1(long amount, long qty) {
            if (qty >= 8 && amount > 8704) {
                return amount * 25 / 1000;
            }
            if (amount % 6 == 0) {
                return 15;
            }
            return 1;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 2 && amount > 7146) {
                return amount * 29 / 1000;
            }
            if (amount % 4 == 0) {
                return 70;
            }
            return 9;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 4219) {
                return amount * 5 / 1000;
            }
            if (amount % 12 == 0) {
                return 74;
            }
            return 7;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 7 && amount > 3192) {
                return amount * 27 / 1000;
            }
            if (amount % 2 == 0) {
                return 82;
            }
            return 6;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 7 && amount > 1093) {
                return amount * 13 / 1000;
            }
            if (amount % 2 == 0) {
                return 47;
            }
            return 5;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 4438) {
                return amount * 27 / 1000;
            }
            if (amount % 7 == 0) {
                return 92;
            }
            return 6;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 6 && amount > 7063) {
                return amount * 28 / 1000;
            }
            if (amount % 10 == 0) {
                return 7;
            }
            return 5;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 9 && amount > 2902) {
                return amount * 22 / 1000;
            }
            if (amount % 7 == 0) {
                return 32;
            }
            return 6;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 6470) {
                return amount * 4 / 1000;
            }
            if (amount % 10 == 0) {
                return 24;
            }
            return 1;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 6 && amount > 7594) {
                return amount * 7 / 1000;
            }
            if (amount % 10 == 0) {
                return 86;
            }
            return 0;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 4 && amount > 2784) {
                return amount * 14 / 1000;
            }
            if (amount % 8 == 0) {
                return 59;
            }
            return 0;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 1 && amount > 1063) {
                return amount * 28 / 1000;
            }
            if (amount % 12 == 0) {
                return 80;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 1086) {
                return amount * 20 / 1000;
            }
            if (amount % 3 == 0) {
                return 33;
            }
            return 1;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 9 && amount > 723) {
                return amount * 14 / 1000;
            }
            if (amount % 5 == 0) {
                return 6;
            }
            return 4;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 2 && amount > 5503) {
                return amount * 12 / 1000;
            }
            if (amount % 12 == 0) {
                return 22;
            }
            return 1;
        }

        M30Quote calculate(M30Request req) {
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
            return new M30Quote(30, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M30Service service;

    M30(M30Service service) {
        this.service = service;
    }

    @PostMapping("/m30/quote")
    M30Quote quote(@RequestBody M30Request req) {
        return service.calculate(req);
    }
}
