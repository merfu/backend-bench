using System.Text.Json.Serialization;

namespace Gen;

public record M1Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M1Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M1Item> Items);

public record M1Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M1
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 6 && amount > 2971)
        {
            return amount * 13 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 7;
        }
        return 1;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 2042)
        {
            return amount * 12 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 8;
        }
        return 8;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 1114)
        {
            return amount * 3 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 54;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 4 && amount > 1986)
        {
            return amount * 18 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 8;
        }
        return 9;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 4157)
        {
            return amount * 21 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 75;
        }
        return 0;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 1312)
        {
            return amount * 8 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 72;
        }
        return 2;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 7367)
        {
            return amount * 5 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 16;
        }
        return 9;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 5 && amount > 3461)
        {
            return amount * 4 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 74;
        }
        return 3;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 2096)
        {
            return amount * 18 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 9;
        }
        return 9;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 3874)
        {
            return amount * 16 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 69;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 8128)
        {
            return amount * 19 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 47;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 4 && amount > 3445)
        {
            return amount * 23 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 11;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 8611)
        {
            return amount * 29 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 94;
        }
        return 7;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 5 && amount > 1699)
        {
            return amount * 4 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 54;
        }
        return 2;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 6 && amount > 2990)
        {
            return amount * 30 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 54;
        }
        return 0;
    }

    static M1Quote Calculate(M1Request req)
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
        return new M1Quote(1, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m1/quote", (M1Request req) => Calculate(req));
}
