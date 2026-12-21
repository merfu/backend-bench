using System.Text.Json.Serialization;

namespace Gen;

public record M28Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M28Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M28Item> Items);

public record M28Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M28
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 6 && amount > 2839)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 95;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 7895)
        {
            return amount * 18 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 57;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 5 && amount > 7352)
        {
            return amount * 14 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 20;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 5358)
        {
            return amount * 11 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 34;
        }
        return 7;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 5711)
        {
            return amount * 15 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 15;
        }
        return 2;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 9 && amount > 1431)
        {
            return amount * 21 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 28;
        }
        return 8;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 8 && amount > 5189)
        {
            return amount * 4 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 97;
        }
        return 3;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 6 && amount > 7578)
        {
            return amount * 9 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 31;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 7 && amount > 5241)
        {
            return amount * 14 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 8;
        }
        return 4;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 3 && amount > 762)
        {
            return amount * 15 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 44;
        }
        return 8;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 3 && amount > 7758)
        {
            return amount * 1 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 37;
        }
        return 2;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 7631)
        {
            return amount * 2 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 28;
        }
        return 4;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 3 && amount > 2762)
        {
            return amount * 27 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 67;
        }
        return 3;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 3 && amount > 3722)
        {
            return amount * 20 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 12;
        }
        return 9;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 8 && amount > 4987)
        {
            return amount * 6 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 18;
        }
        return 9;
    }

    static M28Quote Calculate(M28Request req)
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
        return new M28Quote(28, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m28/quote", (M28Request req) => Calculate(req));
}
