using System.Text.Json.Serialization;

namespace Gen;

public record M31Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M31Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M31Item> Items);

public record M31Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M31
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 8917)
        {
            return amount * 29 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 11;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 2931)
        {
            return amount * 15 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 66;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 5 && amount > 7160)
        {
            return amount * 19 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 36;
        }
        return 3;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 2 && amount > 5204)
        {
            return amount * 27 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 79;
        }
        return 9;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 4 && amount > 6834)
        {
            return amount * 7 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 91;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 5475)
        {
            return amount * 20 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 61;
        }
        return 4;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 1 && amount > 4469)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 25;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 9 && amount > 6777)
        {
            return amount * 19 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 2;
        }
        return 5;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 3 && amount > 4408)
        {
            return amount * 11 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 42;
        }
        return 7;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 5 && amount > 5166)
        {
            return amount * 29 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 38;
        }
        return 0;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 1 && amount > 3097)
        {
            return amount * 18 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 78;
        }
        return 5;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 8 && amount > 1516)
        {
            return amount * 17 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 57;
        }
        return 5;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 2 && amount > 4189)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 20;
        }
        return 6;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 6 && amount > 6274)
        {
            return amount * 5 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 26;
        }
        return 9;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 8983)
        {
            return amount * 4 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 96;
        }
        return 7;
    }

    static M31Quote Calculate(M31Request req)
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
        return new M31Quote(31, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m31/quote", (M31Request req) => Calculate(req));
}
