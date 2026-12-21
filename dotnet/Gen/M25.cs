using System.Text.Json.Serialization;

namespace Gen;

public record M25Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M25Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M25Item> Items);

public record M25Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M25
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 5012)
        {
            return amount * 24 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 32;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 1321)
        {
            return amount * 12 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 92;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 2 && amount > 5302)
        {
            return amount * 21 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 91;
        }
        return 7;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 4662)
        {
            return amount * 30 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 92;
        }
        return 0;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 1492)
        {
            return amount * 1 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 88;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 2 && amount > 6872)
        {
            return amount * 10 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 94;
        }
        return 9;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 3 && amount > 8468)
        {
            return amount * 20 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 41;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 8197)
        {
            return amount * 22 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 19;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 3187)
        {
            return amount * 21 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 62;
        }
        return 6;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 8 && amount > 4956)
        {
            return amount * 26 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 43;
        }
        return 4;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 5 && amount > 1493)
        {
            return amount * 20 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 91;
        }
        return 9;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 753)
        {
            return amount * 27 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 77;
        }
        return 4;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 4532)
        {
            return amount * 13 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 88;
        }
        return 6;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 7893)
        {
            return amount * 10 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 1;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 4891)
        {
            return amount * 14 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 76;
        }
        return 0;
    }

    static M25Quote Calculate(M25Request req)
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
        return new M25Quote(25, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m25/quote", (M25Request req) => Calculate(req));
}
