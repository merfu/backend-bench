using System.Text.Json.Serialization;

namespace Gen;

public record M30Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M30Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M30Item> Items);

public record M30Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M30
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 8 && amount > 8704)
        {
            return amount * 25 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 15;
        }
        return 1;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 7146)
        {
            return amount * 29 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 70;
        }
        return 9;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 4219)
        {
            return amount * 5 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 74;
        }
        return 7;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 7 && amount > 3192)
        {
            return amount * 27 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 82;
        }
        return 6;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 7 && amount > 1093)
        {
            return amount * 13 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 47;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 4438)
        {
            return amount * 27 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 92;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 6 && amount > 7063)
        {
            return amount * 28 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 7;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 9 && amount > 2902)
        {
            return amount * 22 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 32;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 6470)
        {
            return amount * 4 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 24;
        }
        return 1;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 6 && amount > 7594)
        {
            return amount * 7 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 86;
        }
        return 0;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 4 && amount > 2784)
        {
            return amount * 14 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 59;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 1 && amount > 1063)
        {
            return amount * 28 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 80;
        }
        return 4;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 1086)
        {
            return amount * 20 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 33;
        }
        return 1;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 9 && amount > 723)
        {
            return amount * 14 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 6;
        }
        return 4;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 5503)
        {
            return amount * 12 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 22;
        }
        return 1;
    }

    static M30Quote Calculate(M30Request req)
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
        return new M30Quote(30, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m30/quote", (M30Request req) => Calculate(req));
}
