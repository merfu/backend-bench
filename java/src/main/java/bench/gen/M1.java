package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M1 {
    public record M1Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M1Request(String customer, List<M1Item> items) {}

    public record M1Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M1Service {
        static long rule1(long amount, long qty) {
            if (qty >= 6 && amount > 2971) {
                return amount * 13 / 1000;
            }
            if (amount % 12 == 0) {
                return 7;
            }
            return 1;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 9 && amount > 2042) {
                return amount * 12 / 1000;
            }
            if (amount % 11 == 0) {
                return 8;
            }
            return 8;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 1114) {
                return amount * 3 / 1000;
            }
            if (amount % 8 == 0) {
                return 54;
            }
            return 1;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 1986) {
                return amount * 18 / 1000;
            }
            if (amount % 8 == 0) {
                return 8;
            }
            return 9;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 2 && amount > 4157) {
                return amount * 21 / 1000;
            }
            if (amount % 12 == 0) {
                return 75;
            }
            return 0;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 7 && amount > 1312) {
                return amount * 8 / 1000;
            }
            if (amount % 2 == 0) {
                return 72;
            }
            return 2;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 7367) {
                return amount * 5 / 1000;
            }
            if (amount % 10 == 0) {
                return 16;
            }
            return 9;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 5 && amount > 3461) {
                return amount * 4 / 1000;
            }
            if (amount % 11 == 0) {
                return 74;
            }
            return 3;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 6 && amount > 2096) {
                return amount * 18 / 1000;
            }
            if (amount % 13 == 0) {
                return 9;
            }
            return 9;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 3874) {
                return amount * 16 / 1000;
            }
            if (amount % 12 == 0) {
                return 69;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 6 && amount > 8128) {
                return amount * 19 / 1000;
            }
            if (amount % 9 == 0) {
                return 47;
            }
            return 4;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 4 && amount > 3445) {
                return amount * 23 / 1000;
            }
            if (amount % 5 == 0) {
                return 11;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 5 && amount > 8611) {
                return amount * 29 / 1000;
            }
            if (amount % 7 == 0) {
                return 94;
            }
            return 7;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 5 && amount > 1699) {
                return amount * 4 / 1000;
            }
            if (amount % 10 == 0) {
                return 54;
            }
            return 2;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 6 && amount > 2990) {
                return amount * 30 / 1000;
            }
            if (amount % 9 == 0) {
                return 54;
            }
            return 0;
        }

        M1Quote calculate(M1Request req) {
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
            return new M1Quote(1, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M1Service service;

    M1(M1Service service) {
        this.service = service;
    }

    @PostMapping("/m1/quote")
    M1Quote quote(@RequestBody M1Request req) {
        return service.calculate(req);
    }
}
