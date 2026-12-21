package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M40 {
    public record M40Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M40Request(String customer, List<M40Item> items) {}

    public record M40Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M40Service {
        static long rule1(long amount, long qty) {
            if (qty >= 4 && amount > 8031) {
                return amount * 10 / 1000;
            }
            if (amount % 3 == 0) {
                return 91;
            }
            return 2;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 7 && amount > 1936) {
                return amount * 20 / 1000;
            }
            if (amount % 5 == 0) {
                return 73;
            }
            return 1;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 3252) {
                return amount * 12 / 1000;
            }
            if (amount % 13 == 0) {
                return 44;
            }
            return 0;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 5 && amount > 2510) {
                return amount * 8 / 1000;
            }
            if (amount % 7 == 0) {
                return 66;
            }
            return 8;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 6 && amount > 8511) {
                return amount * 2 / 1000;
            }
            if (amount % 11 == 0) {
                return 46;
            }
            return 1;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 6 && amount > 5863) {
                return amount * 26 / 1000;
            }
            if (amount % 11 == 0) {
                return 15;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 4671) {
                return amount * 12 / 1000;
            }
            if (amount % 5 == 0) {
                return 89;
            }
            return 7;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 1 && amount > 7706) {
                return amount * 4 / 1000;
            }
            if (amount % 2 == 0) {
                return 63;
            }
            return 1;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 2 && amount > 4733) {
                return amount * 6 / 1000;
            }
            if (amount % 4 == 0) {
                return 71;
            }
            return 4;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 7 && amount > 2863) {
                return amount * 19 / 1000;
            }
            if (amount % 6 == 0) {
                return 69;
            }
            return 4;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 8 && amount > 726) {
                return amount * 1 / 1000;
            }
            if (amount % 7 == 0) {
                return 20;
            }
            return 7;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 9 && amount > 8429) {
                return amount * 28 / 1000;
            }
            if (amount % 2 == 0) {
                return 5;
            }
            return 1;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 3 && amount > 6931) {
                return amount * 27 / 1000;
            }
            if (amount % 9 == 0) {
                return 21;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 7 && amount > 4255) {
                return amount * 28 / 1000;
            }
            if (amount % 11 == 0) {
                return 67;
            }
            return 1;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 6 && amount > 5894) {
                return amount * 17 / 1000;
            }
            if (amount % 5 == 0) {
                return 40;
            }
            return 2;
        }

        M40Quote calculate(M40Request req) {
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
            return new M40Quote(40, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M40Service service;

    M40(M40Service service) {
        this.service = service;
    }

    @PostMapping("/m40/quote")
    M40Quote quote(@RequestBody M40Request req) {
        return service.calculate(req);
    }
}
