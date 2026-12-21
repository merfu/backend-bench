using System.Text.Json.Serialization;

namespace Gen;

public record M22Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M22Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M22Item> Items);

public record M22Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M22
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 9 && amount > 4086)
        {
            return amount * 26 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 60;
        }
        return 3;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 2618)
        {
            return amount * 30 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 82;
        }
        return 3;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 8 && amount > 4202)
        {
            return amount * 27 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 46;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 5322)
        {
            return amount * 25 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 84;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 8 && amount > 6312)
        {
            return amount * 26 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 35;
        }
        return 6;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 5 && amount > 7481)
        {
            return amount * 22 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 62;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 6365)
        {
            return amount * 8 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 39;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 8444)
        {
            return amount * 14 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 82;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 3002)
        {
            return amount * 30 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 50;
        }
        return 0;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 5819)
        {
            return amount * 26 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 68;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 1 && amount > 688)
        {
            return amount * 7 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 84;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 5 && amount > 2163)
        {
            return amount * 19 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 30;
        }
        return 2;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 8 && amount > 6176)
        {
            return amount * 26 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 27;
        }
        return 6;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 9 && amount > 3251)
        {
            return amount * 20 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 78;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 5366)
        {
            return amount * 7 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 89;
        }
        return 3;
    }

    static M22Quote Calculate(M22Request req)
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
        return new M22Quote(22, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m22/quote", (M22Request req) => Calculate(req));
}
