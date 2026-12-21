using System.Text.Json.Serialization;

namespace Gen;

public record M24Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M24Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M24Item> Items);

public record M24Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M24
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 1934)
        {
            return amount * 26 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 52;
        }
        return 8;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 7 && amount > 1314)
        {
            return amount * 13 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 14;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 3611)
        {
            return amount * 27 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 78;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 9 && amount > 6661)
        {
            return amount * 20 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 81;
        }
        return 9;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 3981)
        {
            return amount * 2 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 82;
        }
        return 7;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 3 && amount > 2160)
        {
            return amount * 22 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 5;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 2 && amount > 719)
        {
            return amount * 12 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 40;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 5 && amount > 5448)
        {
            return amount * 6 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 5;
        }
        return 5;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 7556)
        {
            return amount * 19 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 75;
        }
        return 0;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 8 && amount > 1145)
        {
            return amount * 27 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 54;
        }
        return 9;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 7 && amount > 7814)
        {
            return amount * 3 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 88;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 3 && amount > 8289)
        {
            return amount * 25 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 71;
        }
        return 1;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 2 && amount > 8236)
        {
            return amount * 7 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 81;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 7 && amount > 578)
        {
            return amount * 1 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 86;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 4075)
        {
            return amount * 28 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 17;
        }
        return 7;
    }

    static M24Quote Calculate(M24Request req)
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
        return new M24Quote(24, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m24/quote", (M24Request req) => Calculate(req));
}
