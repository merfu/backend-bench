using System.Text.Json.Serialization;

namespace Gen;

public record M40Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M40Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M40Item> Items);

public record M40Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M40
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 4 && amount > 8031)
        {
            return amount * 10 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 91;
        }
        return 2;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 7 && amount > 1936)
        {
            return amount * 20 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 73;
        }
        return 1;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 3252)
        {
            return amount * 12 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 44;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 2510)
        {
            return amount * 8 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 66;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 6 && amount > 8511)
        {
            return amount * 2 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 46;
        }
        return 1;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 6 && amount > 5863)
        {
            return amount * 26 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 15;
        }
        return 0;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 4671)
        {
            return amount * 12 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 89;
        }
        return 7;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 7706)
        {
            return amount * 4 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 63;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 2 && amount > 4733)
        {
            return amount * 6 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 71;
        }
        return 4;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 7 && amount > 2863)
        {
            return amount * 19 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 69;
        }
        return 4;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 726)
        {
            return amount * 1 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 20;
        }
        return 7;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 9 && amount > 8429)
        {
            return amount * 28 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 5;
        }
        return 1;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 3 && amount > 6931)
        {
            return amount * 27 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 21;
        }
        return 7;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 7 && amount > 4255)
        {
            return amount * 28 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 67;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 6 && amount > 5894)
        {
            return amount * 17 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 40;
        }
        return 2;
    }

    static M40Quote Calculate(M40Request req)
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
        return new M40Quote(40, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m40/quote", (M40Request req) => Calculate(req));
}
