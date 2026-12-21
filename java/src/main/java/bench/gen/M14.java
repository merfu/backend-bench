package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M14 {
    public record M14Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M14Request(String customer, List<M14Item> items) {}

    public record M14Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M14Service {
        static long rule1(long amount, long qty) {
            if (qty >= 5 && amount > 603) {
                return amount * 4 / 1000;
            }
            if (amount % 12 == 0) {
                return 77;
            }
            return 9;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 6 && amount > 4065) {
                return amount * 2 / 1000;
            }
            if (amount % 7 == 0) {
                return 44;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 1 && amount > 3841) {
                return amount * 9 / 1000;
            }
            if (amount % 2 == 0) {
                return 77;
            }
            return 3;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 1 && amount > 5861) {
                return amount * 14 / 1000;
            }
            if (amount % 12 == 0) {
                return 48;
            }
            return 2;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 5 && amount > 1776) {
                return amount * 7 / 1000;
            }
            if (amount % 2 == 0) {
                return 64;
            }
            return 8;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 8 && amount > 1536) {
                return amount * 14 / 1000;
            }
            if (amount % 3 == 0) {
                return 51;
            }
            return 8;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 3 && amount > 1993) {
                return amount * 21 / 1000;
            }
            if (amount % 4 == 0) {
                return 51;
            }
            return 4;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 7 && amount > 5141) {
                return amount * 22 / 1000;
            }
            if (amount % 6 == 0) {
                return 54;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 5 && amount > 6352) {
                return amount * 14 / 1000;
            }
            if (amount % 8 == 0) {
                return 3;
            }
            return 5;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 4 && amount > 6901) {
                return amount * 24 / 1000;
            }
            if (amount % 8 == 0) {
                return 27;
            }
            return 0;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 7 && amount > 3065) {
                return amount * 14 / 1000;
            }
            if (amount % 3 == 0) {
                return 12;
            }
            return 6;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 8051) {
                return amount * 25 / 1000;
            }
            if (amount % 4 == 0) {
                return 17;
            }
            return 0;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 2834) {
                return amount * 21 / 1000;
            }
            if (amount % 8 == 0) {
                return 12;
            }
            return 9;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 8765) {
                return amount * 6 / 1000;
            }
            if (amount % 4 == 0) {
                return 45;
            }
            return 4;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 3 && amount > 3314) {
                return amount * 30 / 1000;
            }
            if (amount % 3 == 0) {
                return 14;
            }
            return 6;
        }

        M14Quote calculate(M14Request req) {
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
            return new M14Quote(14, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M14Service service;

    M14(M14Service service) {
        this.service = service;
    }

    @PostMapping("/m14/quote")
    M14Quote quote(@RequestBody M14Request req) {
        return service.calculate(req);
    }
}
