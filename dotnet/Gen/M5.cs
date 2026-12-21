using System.Text.Json.Serialization;

namespace Gen;

public record M5Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M5Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M5Item> Items);

public record M5Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M5
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 9 && amount > 1511)
        {
            return amount * 11 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 67;
        }
        return 8;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 8405)
        {
            return amount * 26 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 72;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 3634)
        {
            return amount * 9 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 99;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 9 && amount > 7908)
        {
            return amount * 18 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 98;
        }
        return 1;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 8 && amount > 5834)
        {
            return amount * 20 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 78;
        }
        return 8;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 5041)
        {
            return amount * 15 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 69;
        }
        return 7;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 9 && amount > 4557)
        {
            return amount * 23 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 34;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 4 && amount > 7832)
        {
            return amount * 5 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 16;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 8 && amount > 5677)
        {
            return amount * 3 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 31;
        }
        return 6;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 3984)
        {
            return amount * 22 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 16;
        }
        return 2;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 2842)
        {
            return amount * 9 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 60;
        }
        return 3;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 7025)
        {
            return amount * 29 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 21;
        }
        return 3;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 3 && amount > 7570)
        {
            return amount * 17 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 44;
        }
        return 6;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 6342)
        {
            return amount * 11 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 93;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 1 && amount > 6037)
        {
            return amount * 18 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 57;
        }
        return 0;
    }

    static M5Quote Calculate(M5Request req)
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
        return new M5Quote(5, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m5/quote", (M5Request req) => Calculate(req));
}
