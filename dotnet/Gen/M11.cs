using System.Text.Json.Serialization;

namespace Gen;

public record M11Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M11Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M11Item> Items);

public record M11Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M11
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 5477)
        {
            return amount * 5 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 33;
        }
        return 8;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 7 && amount > 2337)
        {
            return amount * 4 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 39;
        }
        return 8;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 6858)
        {
            return amount * 9 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 77;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 5440)
        {
            return amount * 15 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 41;
        }
        return 3;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 8 && amount > 4346)
        {
            return amount * 18 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 4;
        }
        return 6;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 5 && amount > 1406)
        {
            return amount * 1 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 64;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 2 && amount > 4714)
        {
            return amount * 8 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 55;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 4 && amount > 8576)
        {
            return amount * 2 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 44;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 6993)
        {
            return amount * 7 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 38;
        }
        return 8;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 3862)
        {
            return amount * 16 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 40;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 4 && amount > 8120)
        {
            return amount * 8 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 98;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 8622)
        {
            return amount * 20 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 29;
        }
        return 7;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 1424)
        {
            return amount * 20 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 51;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 887)
        {
            return amount * 20 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 54;
        }
        return 0;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 1 && amount > 3516)
        {
            return amount * 13 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 92;
        }
        return 5;
    }

    static M11Quote Calculate(M11Request req)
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
        return new M11Quote(11, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m11/quote", (M11Request req) => Calculate(req));
}
