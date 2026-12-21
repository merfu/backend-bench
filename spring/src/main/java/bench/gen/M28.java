package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M28 {
    public record M28Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M28Request(String customer, List<M28Item> items) {}

    public record M28Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M28Service {
        static long rule1(long amount, long qty) {
            if (qty >= 6 && amount > 2839) {
                return amount * 11 / 1000;
            }
            if (amount % 5 == 0) {
                return 95;
            }
            return 0;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 7895) {
                return amount * 18 / 1000;
            }
            if (amount % 4 == 0) {
                return 57;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 5 && amount > 7352) {
                return amount * 14 / 1000;
            }
            if (amount % 5 == 0) {
                return 20;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 5358) {
                return amount * 11 / 1000;
            }
            if (amount % 4 == 0) {
                return 34;
            }
            return 7;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 5711) {
                return amount * 15 / 1000;
            }
            if (amount % 9 == 0) {
                return 15;
            }
            return 2;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 9 && amount > 1431) {
                return amount * 21 / 1000;
            }
            if (amount % 12 == 0) {
                return 28;
            }
            return 8;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 8 && amount > 5189) {
                return amount * 4 / 1000;
            }
            if (amount % 6 == 0) {
                return 97;
            }
            return 3;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 6 && amount > 7578) {
                return amount * 9 / 1000;
            }
            if (amount % 5 == 0) {
                return 31;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 7 && amount > 5241) {
                return amount * 14 / 1000;
            }
            if (amount % 4 == 0) {
                return 8;
            }
            return 4;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 3 && amount > 762) {
                return amount * 15 / 1000;
            }
            if (amount % 10 == 0) {
                return 44;
            }
            return 8;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 3 && amount > 7758) {
                return amount * 1 / 1000;
            }
            if (amount % 10 == 0) {
                return 37;
            }
            return 2;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 7631) {
                return amount * 2 / 1000;
            }
            if (amount % 8 == 0) {
                return 28;
            }
            return 4;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 3 && amount > 2762) {
                return amount * 27 / 1000;
            }
            if (amount % 4 == 0) {
                return 67;
            }
            return 3;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 3 && amount > 3722) {
                return amount * 20 / 1000;
            }
            if (amount % 3 == 0) {
                return 12;
            }
            return 9;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 8 && amount > 4987) {
                return amount * 6 / 1000;
            }
            if (amount % 5 == 0) {
                return 18;
            }
            return 9;
        }

        M28Quote calculate(M28Request req) {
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
            return new M28Quote(28, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M28Service service;

    M28(M28Service service) {
        this.service = service;
    }

    @PostMapping("/m28/quote")
    M28Quote quote(@RequestBody M28Request req) {
        return service.calculate(req);
    }
}
