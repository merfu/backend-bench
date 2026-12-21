using System.Text.Json.Serialization;

namespace Gen;

public record M2Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M2Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M2Item> Items);

public record M2Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M2
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 2 && amount > 5640)
        {
            return amount * 11 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 45;
        }
        return 9;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 8 && amount > 7974)
        {
            return amount * 3 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 35;
        }
        return 7;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 2 && amount > 1494)
        {
            return amount * 24 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 40;
        }
        return 9;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 5162)
        {
            return amount * 23 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 86;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 8064)
        {
            return amount * 12 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 79;
        }
        return 1;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 1465)
        {
            return amount * 7 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 17;
        }
        return 3;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 7 && amount > 6905)
        {
            return amount * 30 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 11;
        }
        return 2;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 7080)
        {
            return amount * 18 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 18;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 9 && amount > 5061)
        {
            return amount * 23 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 46;
        }
        return 6;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 2972)
        {
            return amount * 3 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 20;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 4 && amount > 697)
        {
            return amount * 16 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 24;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 5 && amount > 567)
        {
            return amount * 5 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 69;
        }
        return 5;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 6 && amount > 2556)
        {
            return amount * 23 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 80;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 6928)
        {
            return amount * 13 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 51;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 8 && amount > 7060)
        {
            return amount * 2 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 9;
        }
        return 3;
    }

    static M2Quote Calculate(M2Request req)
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
        return new M2Quote(2, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m2/quote", (M2Request req) => Calculate(req));
}
