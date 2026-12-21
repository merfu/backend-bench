using System.Text.Json.Serialization;

namespace Gen;

public record M15Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M15Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M15Item> Items);

public record M15Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M15
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 8 && amount > 3733)
        {
            return amount * 10 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 6;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 6 && amount > 1374)
        {
            return amount * 20 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 50;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 3 && amount > 4138)
        {
            return amount * 20 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 79;
        }
        return 3;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 3497)
        {
            return amount * 19 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 6;
        }
        return 6;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 3063)
        {
            return amount * 13 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 16;
        }
        return 2;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 3655)
        {
            return amount * 2 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 97;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 6 && amount > 2428)
        {
            return amount * 13 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 59;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 5 && amount > 7382)
        {
            return amount * 10 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 32;
        }
        return 6;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 7 && amount > 6520)
        {
            return amount * 15 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 57;
        }
        return 2;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 557)
        {
            return amount * 20 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 60;
        }
        return 3;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 8008)
        {
            return amount * 27 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 61;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 1599)
        {
            return amount * 5 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 56;
        }
        return 5;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 2 && amount > 7741)
        {
            return amount * 17 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 85;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 1 && amount > 2634)
        {
            return amount * 3 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 41;
        }
        return 8;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 1389)
        {
            return amount * 25 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 49;
        }
        return 2;
    }

    static M15Quote Calculate(M15Request req)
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
        return new M15Quote(15, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m15/quote", (M15Request req) => Calculate(req));
}
