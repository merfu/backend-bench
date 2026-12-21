using System.Text.Json.Serialization;

namespace Gen;

public record M36Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M36Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M36Item> Items);

public record M36Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M36
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 7062)
        {
            return amount * 12 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 13;
        }
        return 2;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 5 && amount > 2387)
        {
            return amount * 9 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 94;
        }
        return 3;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 7129)
        {
            return amount * 2 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 21;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 4 && amount > 5465)
        {
            return amount * 5 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 95;
        }
        return 0;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 5594)
        {
            return amount * 21 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 23;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 8657)
        {
            return amount * 23 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 33;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 6 && amount > 515)
        {
            return amount * 4 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 37;
        }
        return 0;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 4505)
        {
            return amount * 22 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 5;
        }
        return 5;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 4 && amount > 6163)
        {
            return amount * 24 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 54;
        }
        return 6;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 5106)
        {
            return amount * 17 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 45;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 6075)
        {
            return amount * 23 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 95;
        }
        return 7;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 1389)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 27;
        }
        return 6;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 9 && amount > 2591)
        {
            return amount * 16 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 6;
        }
        return 8;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 5 && amount > 3359)
        {
            return amount * 18 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 82;
        }
        return 3;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 4764)
        {
            return amount * 8 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 22;
        }
        return 5;
    }

    static M36Quote Calculate(M36Request req)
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
        return new M36Quote(36, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m36/quote", (M36Request req) => Calculate(req));
}
