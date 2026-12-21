using System.Text.Json.Serialization;

namespace Gen;

public record M8Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M8Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M8Item> Items);

public record M8Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M8
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 4267)
        {
            return amount * 3 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 6;
        }
        return 2;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 6 && amount > 2218)
        {
            return amount * 13 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 72;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 4506)
        {
            return amount * 16 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 1;
        }
        return 7;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 2 && amount > 8740)
        {
            return amount * 29 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 12;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 8263)
        {
            return amount * 9 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 34;
        }
        return 3;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 4280)
        {
            return amount * 24 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 59;
        }
        return 7;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 7 && amount > 1757)
        {
            return amount * 16 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 37;
        }
        return 0;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 4 && amount > 1769)
        {
            return amount * 20 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 43;
        }
        return 4;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 2686)
        {
            return amount * 1 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 8;
        }
        return 7;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 5 && amount > 2130)
        {
            return amount * 23 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 87;
        }
        return 7;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 5 && amount > 8962)
        {
            return amount * 10 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 60;
        }
        return 7;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 3764)
        {
            return amount * 10 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 61;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 8019)
        {
            return amount * 3 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 58;
        }
        return 4;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 7 && amount > 3937)
        {
            return amount * 30 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 10;
        }
        return 9;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 2 && amount > 2822)
        {
            return amount * 24 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 34;
        }
        return 5;
    }

    static M8Quote Calculate(M8Request req)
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
        return new M8Quote(8, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m8/quote", (M8Request req) => Calculate(req));
}
