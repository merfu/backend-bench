using System.Text.Json.Serialization;

namespace Gen;

public record M32Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M32Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M32Item> Items);

public record M32Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M32
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 5 && amount > 2585)
        {
            return amount * 14 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 1;
        }
        return 6;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 2424)
        {
            return amount * 16 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 74;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 7 && amount > 5076)
        {
            return amount * 28 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 78;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 7 && amount > 7910)
        {
            return amount * 23 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 37;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 5 && amount > 6282)
        {
            return amount * 13 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 72;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 5775)
        {
            return amount * 1 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 64;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 8 && amount > 5415)
        {
            return amount * 6 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 39;
        }
        return 2;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 7 && amount > 6676)
        {
            return amount * 19 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 12;
        }
        return 5;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 4475)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 55;
        }
        return 0;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 1277)
        {
            return amount * 9 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 64;
        }
        return 4;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 9 && amount > 5618)
        {
            return amount * 18 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 56;
        }
        return 8;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 7546)
        {
            return amount * 13 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 46;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 7923)
        {
            return amount * 1 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 9;
        }
        return 8;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 2121)
        {
            return amount * 14 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 65;
        }
        return 6;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 3026)
        {
            return amount * 29 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 54;
        }
        return 7;
    }

    static M32Quote Calculate(M32Request req)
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
        return new M32Quote(32, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m32/quote", (M32Request req) => Calculate(req));
}
