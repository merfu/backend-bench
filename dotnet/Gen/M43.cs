using System.Text.Json.Serialization;

namespace Gen;

public record M43Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M43Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M43Item> Items);

public record M43Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M43
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 9 && amount > 1972)
        {
            return amount * 12 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 55;
        }
        return 5;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 3013)
        {
            return amount * 22 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 74;
        }
        return 5;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 4724)
        {
            return amount * 27 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 62;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 7924)
        {
            return amount * 18 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 47;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 4988)
        {
            return amount * 5 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 2;
        }
        return 8;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 2134)
        {
            return amount * 21 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 20;
        }
        return 3;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 7 && amount > 1973)
        {
            return amount * 30 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 80;
        }
        return 2;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 2 && amount > 1485)
        {
            return amount * 18 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 27;
        }
        return 8;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 3 && amount > 4745)
        {
            return amount * 20 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 95;
        }
        return 2;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 3 && amount > 3155)
        {
            return amount * 17 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 45;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 8674)
        {
            return amount * 7 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 45;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 8 && amount > 3974)
        {
            return amount * 11 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 14;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 2 && amount > 7083)
        {
            return amount * 22 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 8;
        }
        return 3;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 7 && amount > 7216)
        {
            return amount * 30 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 85;
        }
        return 3;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 1 && amount > 4627)
        {
            return amount * 1 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 91;
        }
        return 6;
    }

    static M43Quote Calculate(M43Request req)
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
        return new M43Quote(43, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m43/quote", (M43Request req) => Calculate(req));
}
