using System.Text.Json.Serialization;

namespace Gen;

public record M21Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M21Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M21Item> Items);

public record M21Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M21
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 7 && amount > 4244)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 84;
        }
        return 9;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 4 && amount > 3473)
        {
            return amount * 21 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 59;
        }
        return 6;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 4756)
        {
            return amount * 21 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 13;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 4 && amount > 7055)
        {
            return amount * 23 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 81;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 5 && amount > 7439)
        {
            return amount * 16 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 3;
        }
        return 9;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 8991)
        {
            return amount * 22 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 24;
        }
        return 5;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 1 && amount > 6868)
        {
            return amount * 27 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 14;
        }
        return 0;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 5 && amount > 4069)
        {
            return amount * 6 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 26;
        }
        return 8;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 2156)
        {
            return amount * 28 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 59;
        }
        return 8;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 8294)
        {
            return amount * 17 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 82;
        }
        return 5;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 9 && amount > 6117)
        {
            return amount * 14 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 59;
        }
        return 3;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 3 && amount > 6930)
        {
            return amount * 17 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 94;
        }
        return 9;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 1427)
        {
            return amount * 9 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 49;
        }
        return 6;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 1 && amount > 718)
        {
            return amount * 3 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 54;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 5 && amount > 2290)
        {
            return amount * 8 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 95;
        }
        return 6;
    }

    static M21Quote Calculate(M21Request req)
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
        return new M21Quote(21, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m21/quote", (M21Request req) => Calculate(req));
}
