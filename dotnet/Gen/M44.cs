using System.Text.Json.Serialization;

namespace Gen;

public record M44Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M44Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M44Item> Items);

public record M44Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M44
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 4290)
        {
            return amount * 12 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 42;
        }
        return 6;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 5 && amount > 5389)
        {
            return amount * 29 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 28;
        }
        return 9;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 3 && amount > 8321)
        {
            return amount * 28 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 97;
        }
        return 2;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 5129)
        {
            return amount * 3 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 1;
        }
        return 7;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 4 && amount > 3147)
        {
            return amount * 11 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 79;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 3974)
        {
            return amount * 19 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 27;
        }
        return 5;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 1 && amount > 7693)
        {
            return amount * 6 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 18;
        }
        return 4;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 2327)
        {
            return amount * 5 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 18;
        }
        return 4;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 3 && amount > 8735)
        {
            return amount * 24 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 13;
        }
        return 2;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 8 && amount > 7007)
        {
            return amount * 3 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 44;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 1039)
        {
            return amount * 19 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 26;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 1 && amount > 2709)
        {
            return amount * 17 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 30;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 2218)
        {
            return amount * 24 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 7;
        }
        return 5;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 2 && amount > 2307)
        {
            return amount * 4 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 18;
        }
        return 8;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 7 && amount > 542)
        {
            return amount * 6 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 88;
        }
        return 8;
    }

    static M44Quote Calculate(M44Request req)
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
        return new M44Quote(44, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m44/quote", (M44Request req) => Calculate(req));
}
