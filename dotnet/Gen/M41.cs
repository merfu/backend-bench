using System.Text.Json.Serialization;

namespace Gen;

public record M41Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M41Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M41Item> Items);

public record M41Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M41
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 3963)
        {
            return amount * 6 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 94;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 6 && amount > 8174)
        {
            return amount * 13 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 41;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 8420)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 3;
        }
        return 3;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 1243)
        {
            return amount * 21 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 94;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 5 && amount > 6798)
        {
            return amount * 9 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 65;
        }
        return 4;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 6 && amount > 2778)
        {
            return amount * 23 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 72;
        }
        return 1;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 7483)
        {
            return amount * 21 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 82;
        }
        return 1;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 6 && amount > 5113)
        {
            return amount * 26 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 19;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 6095)
        {
            return amount * 24 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 66;
        }
        return 3;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 6 && amount > 7151)
        {
            return amount * 11 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 91;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 8388)
        {
            return amount * 17 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 32;
        }
        return 3;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 2970)
        {
            return amount * 5 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 1;
        }
        return 7;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 7799)
        {
            return amount * 13 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 99;
        }
        return 4;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 3 && amount > 1586)
        {
            return amount * 5 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 93;
        }
        return 4;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 6078)
        {
            return amount * 3 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 75;
        }
        return 1;
    }

    static M41Quote Calculate(M41Request req)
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
        return new M41Quote(41, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m41/quote", (M41Request req) => Calculate(req));
}
