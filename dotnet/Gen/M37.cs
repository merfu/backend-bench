using System.Text.Json.Serialization;

namespace Gen;

public record M37Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M37Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M37Item> Items);

public record M37Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M37
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 6 && amount > 7244)
        {
            return amount * 3 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 82;
        }
        return 4;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 2737)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 63;
        }
        return 7;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 4460)
        {
            return amount * 1 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 89;
        }
        return 7;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 3 && amount > 6258)
        {
            return amount * 23 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 18;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 4 && amount > 5965)
        {
            return amount * 21 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 71;
        }
        return 6;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 3 && amount > 3036)
        {
            return amount * 20 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 99;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 2375)
        {
            return amount * 23 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 2;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 3882)
        {
            return amount * 2 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 36;
        }
        return 4;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 4 && amount > 2311)
        {
            return amount * 23 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 58;
        }
        return 1;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 3 && amount > 5816)
        {
            return amount * 15 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 73;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 5 && amount > 3254)
        {
            return amount * 18 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 6;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 8 && amount > 8454)
        {
            return amount * 3 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 92;
        }
        return 5;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 2282)
        {
            return amount * 21 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 56;
        }
        return 7;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 5772)
        {
            return amount * 1 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 12;
        }
        return 4;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 4530)
        {
            return amount * 3 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 96;
        }
        return 0;
    }

    static M37Quote Calculate(M37Request req)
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
        return new M37Quote(37, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m37/quote", (M37Request req) => Calculate(req));
}
