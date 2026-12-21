using System.Text.Json.Serialization;

namespace Gen;

public record M50Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M50Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M50Item> Items);

public record M50Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M50
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 8 && amount > 2023)
        {
            return amount * 7 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 36;
        }
        return 4;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 1948)
        {
            return amount * 7 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 61;
        }
        return 4;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 5412)
        {
            return amount * 2 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 77;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 6140)
        {
            return amount * 7 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 85;
        }
        return 4;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 3317)
        {
            return amount * 11 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 58;
        }
        return 7;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 5899)
        {
            return amount * 24 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 23;
        }
        return 1;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 1637)
        {
            return amount * 24 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 59;
        }
        return 1;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 9 && amount > 2350)
        {
            return amount * 26 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 77;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 8 && amount > 1088)
        {
            return amount * 2 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 66;
        }
        return 9;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 7266)
        {
            return amount * 21 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 17;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 1749)
        {
            return amount * 12 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 85;
        }
        return 2;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 3280)
        {
            return amount * 22 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 43;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 8 && amount > 5470)
        {
            return amount * 5 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 13;
        }
        return 1;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 2418)
        {
            return amount * 5 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 35;
        }
        return 8;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 2426)
        {
            return amount * 11 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 32;
        }
        return 2;
    }

    static M50Quote Calculate(M50Request req)
    {
        long sub = 0, qty = 0, adj = 0;
        foreach (var item in req.Items)
        {
            sub += item.Qty * item.PriceCents;
            qty += item.Qty;
        }
        adj += Rule1(sub, qty);
        adj += Rule2(sub, qty);
        adj += Rule3(sub, qty);
        adj += Rule4(sub, qty);
        adj += Rule5(sub, qty);
        adj += Rule6(sub, qty);
        adj += Rule7(sub, qty);
        adj += Rule8(sub, qty);
        adj += Rule9(sub, qty);
        adj += Rule10(sub, qty);
        adj += Rule11(sub, qty);
        adj += Rule12(sub, qty);
        adj += Rule13(sub, qty);
        adj += Rule14(sub, qty);
        adj += Rule15(sub, qty);
        var discount = adj % (sub / 2 + 1);
        var tax = (sub - discount) * 19 / 100;
        return new M50Quote(50, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m50/quote", (M50Request req) => Calculate(req));
}
