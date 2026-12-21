using System.Text.Json.Serialization;

namespace Gen;

public record M48Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M48Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M48Item> Items);

public record M48Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M48
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 3774)
        {
            return amount * 23 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 62;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 7347)
        {
            return amount * 27 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 18;
        }
        return 6;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 2884)
        {
            return amount * 11 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 25;
        }
        return 8;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 3549)
        {
            return amount * 18 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 67;
        }
        return 4;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 5628)
        {
            return amount * 13 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 85;
        }
        return 4;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 9 && amount > 6968)
        {
            return amount * 17 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 88;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 5488)
        {
            return amount * 8 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 56;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 5 && amount > 5496)
        {
            return amount * 7 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 7;
        }
        return 3;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 9 && amount > 6624)
        {
            return amount * 30 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 85;
        }
        return 7;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 3 && amount > 6492)
        {
            return amount * 30 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 26;
        }
        return 7;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 9 && amount > 1338)
        {
            return amount * 24 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 2;
        }
        return 8;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 7199)
        {
            return amount * 19 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 5;
        }
        return 4;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 4 && amount > 7694)
        {
            return amount * 10 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 91;
        }
        return 3;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 7151)
        {
            return amount * 30 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 57;
        }
        return 3;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 4 && amount > 1445)
        {
            return amount * 6 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 82;
        }
        return 1;
    }

    static M48Quote Calculate(M48Request req)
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
        return new M48Quote(48, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m48/quote", (M48Request req) => Calculate(req));
}
