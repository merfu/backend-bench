using System.Text.Json.Serialization;

namespace Gen;

public record M12Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M12Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M12Item> Items);

public record M12Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M12
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 2 && amount > 1800)
        {
            return amount * 30 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 43;
        }
        return 3;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 8161)
        {
            return amount * 2 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 86;
        }
        return 6;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 5934)
        {
            return amount * 15 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 14;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 2 && amount > 5084)
        {
            return amount * 3 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 54;
        }
        return 1;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 3898)
        {
            return amount * 13 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 99;
        }
        return 4;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 1937)
        {
            return amount * 2 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 61;
        }
        return 3;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 6 && amount > 7812)
        {
            return amount * 7 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 47;
        }
        return 7;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 7230)
        {
            return amount * 8 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 99;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 6653)
        {
            return amount * 2 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 9;
        }
        return 0;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 5 && amount > 3693)
        {
            return amount * 24 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 78;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 4961)
        {
            return amount * 11 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 6;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 5015)
        {
            return amount * 10 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 93;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 2 && amount > 897)
        {
            return amount * 27 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 14;
        }
        return 7;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 6832)
        {
            return amount * 26 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 56;
        }
        return 7;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 3 && amount > 8635)
        {
            return amount * 6 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 95;
        }
        return 4;
    }

    static M12Quote Calculate(M12Request req)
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
        return new M12Quote(12, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m12/quote", (M12Request req) => Calculate(req));
}
