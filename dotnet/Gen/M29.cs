using System.Text.Json.Serialization;

namespace Gen;

public record M29Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M29Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M29Item> Items);

public record M29Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M29
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 5546)
        {
            return amount * 7 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 9;
        }
        return 8;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 7 && amount > 1407)
        {
            return amount * 17 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 43;
        }
        return 4;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 8 && amount > 1979)
        {
            return amount * 1 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 98;
        }
        return 7;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 3 && amount > 4862)
        {
            return amount * 8 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 73;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 3178)
        {
            return amount * 23 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 74;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 1 && amount > 6335)
        {
            return amount * 17 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 67;
        }
        return 1;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 2 && amount > 6344)
        {
            return amount * 23 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 42;
        }
        return 6;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 5276)
        {
            return amount * 28 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 94;
        }
        return 7;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 8 && amount > 8910)
        {
            return amount * 1 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 69;
        }
        return 2;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 4490)
        {
            return amount * 3 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 80;
        }
        return 2;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 3 && amount > 2182)
        {
            return amount * 10 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 72;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 1 && amount > 2080)
        {
            return amount * 30 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 95;
        }
        return 3;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 789)
        {
            return amount * 27 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 82;
        }
        return 9;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 4405)
        {
            return amount * 23 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 14;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 3432)
        {
            return amount * 2 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 16;
        }
        return 7;
    }

    static M29Quote Calculate(M29Request req)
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
        return new M29Quote(29, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m29/quote", (M29Request req) => Calculate(req));
}
