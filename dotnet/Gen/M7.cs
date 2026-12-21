using System.Text.Json.Serialization;

namespace Gen;

public record M7Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M7Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M7Item> Items);

public record M7Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M7
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 4261)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 91;
        }
        return 2;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 7 && amount > 6194)
        {
            return amount * 2 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 2;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 5 && amount > 7557)
        {
            return amount * 6 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 11;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 9 && amount > 5119)
        {
            return amount * 20 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 89;
        }
        return 4;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 8027)
        {
            return amount * 6 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 35;
        }
        return 7;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 1 && amount > 4812)
        {
            return amount * 12 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 71;
        }
        return 5;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 1064)
        {
            return amount * 29 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 28;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 3 && amount > 517)
        {
            return amount * 11 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 11;
        }
        return 7;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 8737)
        {
            return amount * 21 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 32;
        }
        return 8;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 1988)
        {
            return amount * 9 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 19;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 1 && amount > 6954)
        {
            return amount * 1 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 39;
        }
        return 3;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 3043)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 77;
        }
        return 6;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 8596)
        {
            return amount * 5 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 93;
        }
        return 9;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 3 && amount > 1217)
        {
            return amount * 27 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 66;
        }
        return 6;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 2782)
        {
            return amount * 30 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 97;
        }
        return 8;
    }

    static M7Quote Calculate(M7Request req)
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
        return new M7Quote(7, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m7/quote", (M7Request req) => Calculate(req));
}
