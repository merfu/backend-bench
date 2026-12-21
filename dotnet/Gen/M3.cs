using System.Text.Json.Serialization;

namespace Gen;

public record M3Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M3Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M3Item> Items);

public record M3Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M3
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 8 && amount > 3159)
        {
            return amount * 4 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 77;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 503)
        {
            return amount * 19 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 69;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 917)
        {
            return amount * 3 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 79;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 3 && amount > 4632)
        {
            return amount * 12 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 47;
        }
        return 7;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 2389)
        {
            return amount * 28 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 60;
        }
        return 7;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 5609)
        {
            return amount * 3 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 14;
        }
        return 5;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 8341)
        {
            return amount * 27 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 21;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 3862)
        {
            return amount * 17 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 19;
        }
        return 8;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 5383)
        {
            return amount * 21 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 90;
        }
        return 4;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 9 && amount > 6508)
        {
            return amount * 30 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 46;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 9 && amount > 8736)
        {
            return amount * 11 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 29;
        }
        return 9;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 4 && amount > 4422)
        {
            return amount * 27 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 95;
        }
        return 3;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 4 && amount > 8980)
        {
            return amount * 16 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 94;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 1 && amount > 5077)
        {
            return amount * 16 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 25;
        }
        return 9;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 6 && amount > 7827)
        {
            return amount * 26 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 45;
        }
        return 5;
    }

    static M3Quote Calculate(M3Request req)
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
        return new M3Quote(3, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m3/quote", (M3Request req) => Calculate(req));
}
