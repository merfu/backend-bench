using System.Text.Json.Serialization;

namespace Gen;

public record M6Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M6Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M6Item> Items);

public record M6Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M6
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 7 && amount > 5931)
        {
            return amount * 17 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 38;
        }
        return 8;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 2348)
        {
            return amount * 30 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 14;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 5 && amount > 4955)
        {
            return amount * 2 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 35;
        }
        return 2;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 7 && amount > 4737)
        {
            return amount * 13 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 69;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 8 && amount > 5858)
        {
            return amount * 3 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 8;
        }
        return 2;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 1686)
        {
            return amount * 9 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 82;
        }
        return 1;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 1872)
        {
            return amount * 20 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 9;
        }
        return 4;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 2 && amount > 7934)
        {
            return amount * 1 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 71;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 2617)
        {
            return amount * 2 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 91;
        }
        return 3;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 3145)
        {
            return amount * 9 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 24;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 5 && amount > 5497)
        {
            return amount * 17 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 38;
        }
        return 7;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 3414)
        {
            return amount * 9 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 3;
        }
        return 4;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 1 && amount > 751)
        {
            return amount * 1 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 65;
        }
        return 8;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 8925)
        {
            return amount * 16 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 58;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 7 && amount > 8610)
        {
            return amount * 18 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 65;
        }
        return 4;
    }

    static M6Quote Calculate(M6Request req)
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
        return new M6Quote(6, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m6/quote", (M6Request req) => Calculate(req));
}
