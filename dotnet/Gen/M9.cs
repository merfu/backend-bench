using System.Text.Json.Serialization;

namespace Gen;

public record M9Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M9Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M9Item> Items);

public record M9Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M9
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 8835)
        {
            return amount * 9 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 91;
        }
        return 5;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 4 && amount > 8657)
        {
            return amount * 29 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 51;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 3 && amount > 558)
        {
            return amount * 16 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 58;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 2805)
        {
            return amount * 14 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 49;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 5928)
        {
            return amount * 1 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 97;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 2466)
        {
            return amount * 30 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 92;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 4648)
        {
            return amount * 12 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 51;
        }
        return 6;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 2 && amount > 6409)
        {
            return amount * 30 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 97;
        }
        return 4;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 5097)
        {
            return amount * 4 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 85;
        }
        return 4;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 3 && amount > 4584)
        {
            return amount * 9 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 66;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 4 && amount > 6616)
        {
            return amount * 26 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 4;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 3833)
        {
            return amount * 24 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 7;
        }
        return 6;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 8 && amount > 2770)
        {
            return amount * 21 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 63;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 9 && amount > 2585)
        {
            return amount * 6 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 54;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 5378)
        {
            return amount * 9 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 95;
        }
        return 4;
    }

    static M9Quote Calculate(M9Request req)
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
        return new M9Quote(9, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m9/quote", (M9Request req) => Calculate(req));
}
