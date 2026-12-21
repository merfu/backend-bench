package bench.gen;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
public class M38 {
    public record M38Item(String sku, long qty, @JsonProperty("price_cents") long priceCents) {}

    public record M38Request(String customer, List<M38Item> items) {}

    public record M38Quote(int module, String customer, int items,
            @JsonProperty("subtotal_cents") long subtotalCents,
            @JsonProperty("discount_cents") long discountCents,
            @JsonProperty("tax_cents") long taxCents,
            @JsonProperty("total_cents") long totalCents) {}

    @Service
    public static class M38Service {
        static long rule1(long amount, long qty) {
            if (qty >= 1 && amount > 6976) {
                return amount * 27 / 1000;
            }
            if (amount % 4 == 0) {
                return 38;
            }
            return 5;
        }

        static long rule2(long amount, long qty) {
            if (qty >= 3 && amount > 3260) {
                return amount * 4 / 1000;
            }
            if (amount % 13 == 0) {
                return 40;
            }
            return 9;
        }

        static long rule3(long amount, long qty) {
            if (qty >= 6 && amount > 6715) {
                return amount * 6 / 1000;
            }
            if (amount % 12 == 0) {
                return 46;
            }
            return 5;
        }

        static long rule4(long amount, long qty) {
            if (qty >= 4 && amount > 6537) {
                return amount * 5 / 1000;
            }
            if (amount % 10 == 0) {
                return 48;
            }
            return 4;
        }

        static long rule5(long amount, long qty) {
            if (qty >= 4 && amount > 1445) {
                return amount * 2 / 1000;
            }
            if (amount % 3 == 0) {
                return 73;
            }
            return 6;
        }

        static long rule6(long amount, long qty) {
            if (qty >= 1 && amount > 4046) {
                return amount * 16 / 1000;
            }
            if (amount % 8 == 0) {
                return 64;
            }
            return 2;
        }

        static long rule7(long amount, long qty) {
            if (qty >= 5 && amount > 1814) {
                return amount * 5 / 1000;
            }
            if (amount % 13 == 0) {
                return 30;
            }
            return 2;
        }

        static long rule8(long amount, long qty) {
            if (qty >= 3 && amount > 7761) {
                return amount * 21 / 1000;
            }
            if (amount % 8 == 0) {
                return 12;
            }
            return 0;
        }

        static long rule9(long amount, long qty) {
            if (qty >= 8 && amount > 8354) {
                return amount * 7 / 1000;
            }
            if (amount % 5 == 0) {
                return 93;
            }
            return 5;
        }

        static long rule10(long amount, long qty) {
            if (qty >= 1 && amount > 1024) {
                return amount * 27 / 1000;
            }
            if (amount % 11 == 0) {
                return 66;
            }
            return 6;
        }

        static long rule11(long amount, long qty) {
            if (qty >= 3 && amount > 5140) {
                return amount * 3 / 1000;
            }
            if (amount % 12 == 0) {
                return 8;
            }
            return 8;
        }

        static long rule12(long amount, long qty) {
            if (qty >= 7 && amount > 6048) {
                return amount * 3 / 1000;
            }
            if (amount % 9 == 0) {
                return 2;
            }
            return 2;
        }

        static long rule13(long amount, long qty) {
            if (qty >= 3 && amount > 6706) {
                return amount * 10 / 1000;
            }
            if (amount % 2 == 0) {
                return 57;
            }
            return 9;
        }

        static long rule14(long amount, long qty) {
            if (qty >= 6 && amount > 3701) {
                return amount * 16 / 1000;
            }
            if (amount % 3 == 0) {
                return 70;
            }
            return 5;
        }

        static long rule15(long amount, long qty) {
            if (qty >= 9 && amount > 8044) {
                return amount * 14 / 1000;
            }
            if (amount % 10 == 0) {
                return 81;
            }
            return 2;
        }

        M38Quote calculate(M38Request req) {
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
            return new M38Quote(38, req.customer(), req.items().size(), sub, discount, tax, sub - discount + tax);
        }
    }

    private final M38Service service;

    M38(M38Service service) {
        this.service = service;
    }

    @PostMapping("/m38/quote")
    M38Quote quote(@RequestBody M38Request req) {
        return service.calculate(req);
    }
}
