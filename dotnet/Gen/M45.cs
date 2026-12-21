using System.Text.Json.Serialization;

namespace Gen;

public record M45Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M45Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M45Item> Items);

public record M45Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M45
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 8703)
        {
            return amount * 4 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 46;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 6225)
        {
            return amount * 7 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 94;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 5 && amount > 3403)
        {
            return amount * 1 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 35;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 3718)
        {
            return amount * 17 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 53;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 6 && amount > 4877)
        {
            return amount * 1 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 89;
        }
        return 0;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 5122)
        {
            return amount * 18 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 89;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 7041)
        {
            return amount * 14 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 70;
        }
        return 6;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 7 && amount > 2977)
        {
            return amount * 13 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 53;
        }
        return 2;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 4417)
        {
            return amount * 20 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 33;
        }
        return 9;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 7 && amount > 4444)
        {
            return amount * 27 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 85;
        }
        return 1;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 2 && amount > 1051)
        {
            return amount * 30 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 7;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 5814)
        {
            return amount * 22 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 57;
        }
        return 8;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 7962)
        {
            return amount * 19 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 61;
        }
        return 7;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 9 && amount > 6109)
        {
            return amount * 19 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 49;
        }
        return 3;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 7 && amount > 6319)
        {
            return amount * 23 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 51;
        }
        return 8;
    }

    static M45Quote Calculate(M45Request req)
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
        return new M45Quote(45, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m45/quote", (M45Request req) => Calculate(req));
}
