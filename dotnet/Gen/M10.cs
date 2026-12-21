using System.Text.Json.Serialization;

namespace Gen;

public record M10Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M10Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M10Item> Items);

public record M10Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M10
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 7 && amount > 4410)
        {
            return amount * 10 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 72;
        }
        return 6;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 3241)
        {
            return amount * 21 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 10;
        }
        return 3;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 9 && amount > 8644)
        {
            return amount * 18 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 58;
        }
        return 5;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 7502)
        {
            return amount * 5 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 25;
        }
        return 3;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 3362)
        {
            return amount * 11 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 12;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 6534)
        {
            return amount * 9 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 26;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 7 && amount > 6772)
        {
            return amount * 14 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 68;
        }
        return 3;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 7 && amount > 4927)
        {
            return amount * 11 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 64;
        }
        return 4;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 2562)
        {
            return amount * 22 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 68;
        }
        return 3;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 4940)
        {
            return amount * 29 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 50;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 7575)
        {
            return amount * 10 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 17;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 7 && amount > 8254)
        {
            return amount * 19 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 1;
        }
        return 1;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 8170)
        {
            return amount * 15 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 14;
        }
        return 3;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 3 && amount > 2991)
        {
            return amount * 17 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 14;
        }
        return 7;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 1147)
        {
            return amount * 1 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 30;
        }
        return 9;
    }

    static M10Quote Calculate(M10Request req)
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
        return new M10Quote(10, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m10/quote", (M10Request req) => Calculate(req));
}
