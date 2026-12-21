using System.Text.Json.Serialization;

namespace Gen;

public record M46Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M46Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M46Item> Items);

public record M46Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M46
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 5 && amount > 5777)
        {
            return amount * 3 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 70;
        }
        return 3;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 5 && amount > 4797)
        {
            return amount * 30 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 93;
        }
        return 5;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 9 && amount > 8308)
        {
            return amount * 19 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 19;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 9 && amount > 6465)
        {
            return amount * 17 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 68;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 6 && amount > 4409)
        {
            return amount * 22 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 20;
        }
        return 7;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 3 && amount > 1208)
        {
            return amount * 11 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 47;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 2 && amount > 7217)
        {
            return amount * 5 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 33;
        }
        return 6;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 2 && amount > 6476)
        {
            return amount * 12 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 67;
        }
        return 8;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 7918)
        {
            return amount * 22 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 36;
        }
        return 6;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 5 && amount > 7810)
        {
            return amount * 23 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 58;
        }
        return 7;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 3 && amount > 8976)
        {
            return amount * 5 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 88;
        }
        return 2;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 8508)
        {
            return amount * 17 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 31;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 6072)
        {
            return amount * 26 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 33;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 9 && amount > 3790)
        {
            return amount * 1 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 34;
        }
        return 0;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 3 && amount > 5522)
        {
            return amount * 23 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 36;
        }
        return 5;
    }

    static M46Quote Calculate(M46Request req)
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
        return new M46Quote(46, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m46/quote", (M46Request req) => Calculate(req));
}
