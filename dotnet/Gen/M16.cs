using System.Text.Json.Serialization;

namespace Gen;

public record M16Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M16Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M16Item> Items);

public record M16Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M16
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 1587)
        {
            return amount * 20 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 89;
        }
        return 1;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 4 && amount > 2656)
        {
            return amount * 29 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 37;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 1573)
        {
            return amount * 27 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 79;
        }
        return 4;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 3 && amount > 5805)
        {
            return amount * 29 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 36;
        }
        return 7;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 3 && amount > 4664)
        {
            return amount * 17 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 27;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 5 && amount > 8790)
        {
            return amount * 8 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 48;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 3483)
        {
            return amount * 13 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 82;
        }
        return 4;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 6 && amount > 6674)
        {
            return amount * 6 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 15;
        }
        return 8;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 6394)
        {
            return amount * 28 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 72;
        }
        return 8;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 2 && amount > 4629)
        {
            return amount * 18 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 51;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 5 && amount > 6656)
        {
            return amount * 12 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 19;
        }
        return 5;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 1833)
        {
            return amount * 15 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 23;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 1 && amount > 5355)
        {
            return amount * 27 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 33;
        }
        return 4;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 6 && amount > 529)
        {
            return amount * 24 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 29;
        }
        return 2;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 7581)
        {
            return amount * 14 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 47;
        }
        return 0;
    }

    static M16Quote Calculate(M16Request req)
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
        return new M16Quote(16, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m16/quote", (M16Request req) => Calculate(req));
}
