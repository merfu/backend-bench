using System.Text.Json.Serialization;

namespace Gen;

public record M19Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M19Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M19Item> Items);

public record M19Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M19
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 3870)
        {
            return amount * 7 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 5;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 5208)
        {
            return amount * 16 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 17;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 4 && amount > 5324)
        {
            return amount * 11 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 55;
        }
        return 4;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 6249)
        {
            return amount * 9 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 7;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 6 && amount > 8753)
        {
            return amount * 16 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 80;
        }
        return 0;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 1011)
        {
            return amount * 14 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 99;
        }
        return 1;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 6 && amount > 8183)
        {
            return amount * 23 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 69;
        }
        return 9;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 4 && amount > 1989)
        {
            return amount * 19 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 22;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 3810)
        {
            return amount * 10 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 1;
        }
        return 5;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 8 && amount > 2067)
        {
            return amount * 16 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 24;
        }
        return 7;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 8940)
        {
            return amount * 9 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 21;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 4 && amount > 4293)
        {
            return amount * 16 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 15;
        }
        return 1;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 8 && amount > 2213)
        {
            return amount * 21 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 46;
        }
        return 1;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 7 && amount > 6965)
        {
            return amount * 29 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 12;
        }
        return 6;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 1 && amount > 6594)
        {
            return amount * 7 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 34;
        }
        return 6;
    }

    static M19Quote Calculate(M19Request req)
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
        return new M19Quote(19, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m19/quote", (M19Request req) => Calculate(req));
}
