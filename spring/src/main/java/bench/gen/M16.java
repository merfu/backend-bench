package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M16 {
    public record M16Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M16Request(String customer, List<M16Item> items) {}

    public record M16Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M16Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 1587) {
                return amount * 20 / 1000;
            }
            if (amount % 13 == 0) {
                return 89;
            }
            return 1;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 4 && amount > 2656) {
                return amount * 29 / 1000;
            }
            if (amount % 9 == 0) {
                return 37;
            }
            return 2;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 4 && amount > 1573) {
                return amount * 27 / 1000;
            }
            if (amount % 7 == 0) {
                return 79;
            }
            return 4;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 3 && amount > 5805) {
                return amount * 29 / 1000;
            }
            if (amount % 11 == 0) {
                return 36;
            }
            return 7;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 3 && amount > 4664) {
                return amount * 17 / 1000;
            }
            if (amount % 9 == 0) {
                return 27;
            }
            return 9;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 5 && amount > 8790) {
                return amount * 8 / 1000;
            }
            if (amount % 7 == 0) {
                return 48;
            }
            return 0;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 4 && amount > 3483) {
                return amount * 13 / 1000;
            }
            if (amount % 4 == 0) {
                return 82;
            }
            return 4;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 6 && amount > 6674) {
                return amount * 6 / 1000;
            }
            if (amount % 6 == 0) {
                return 15;
            }
            return 8;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 1 && amount > 6394) {
                return amount * 28 / 1000;
            }
            if (amount % 9 == 0) {
                return 72;
            }
            return 8;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 2 && amount > 4629) {
                return amount * 18 / 1000;
            }
            if (amount % 12 == 0) {
                return 51;
            }
            return 5;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 5 && amount > 6656) {
                return amount * 12 / 1000;
            }
            if (amount % 11 == 0) {
                return 19;
            }
            return 5;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 6 && amount > 1833) {
                return amount * 15 / 1000;
            }
            if (amount % 5 == 0) {
                return 23;
            }
            return 9;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 1 && amount > 5355) {
                return amount * 27 / 1000;
            }
            if (amount % 10 == 0) {
                return 33;
            }
            return 4;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 529) {
                return amount * 24 / 1000;
            }
            if (amount % 2 == 0) {
                return 29;
            }
            return 2;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 5 && amount > 7581) {
                return amount * 14 / 1000;
            }
            if (amount % 10 == 0) {
                return 47;
            }
            return 0;
        }

        M16Quote calculate(M16Request req) {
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
            return new M16Quote(16, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M16Service service;

    M16(M16Service service) {
        this.service = service;
    }

    @PostMapping("/m16/quote")
    M16Quote quote(@RequestBody M16Request req) {
        return service.calculate(req);
    }
}
