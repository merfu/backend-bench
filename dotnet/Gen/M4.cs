using System.Text.Json.Serialization;

namespace Gen;

public record M4Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M4Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M4Item> Items);

public record M4Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M4
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 2 && amount > 4112)
        {
            return amount * 4 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 61;
        }
        return 3;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 6 && amount > 3848)
        {
            return amount * 16 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 79;
        }
        return 0;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 8 && amount > 6136)
        {
            return amount * 26 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 11;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 7 && amount > 3765)
        {
            return amount * 16 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 56;
        }
        return 5;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 6985)
        {
            return amount * 15 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 96;
        }
        return 1;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 3 && amount > 3285)
        {
            return amount * 5 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 20;
        }
        return 9;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 8 && amount > 2894)
        {
            return amount * 20 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 61;
        }
        return 5;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 3 && amount > 2646)
        {
            return amount * 1 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 93;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 9 && amount > 2781)
        {
            return amount * 14 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 28;
        }
        return 0;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 5 && amount > 3986)
        {
            return amount * 10 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 31;
        }
        return 9;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 4749)
        {
            return amount * 18 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 17;
        }
        return 0;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 8006)
        {
            return amount * 22 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 67;
        }
        return 6;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 9 && amount > 2642)
        {
            return amount * 18 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 68;
        }
        return 8;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 1 && amount > 7711)
        {
            return amount * 25 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 78;
        }
        return 0;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 3 && amount > 3323)
        {
            return amount * 5 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 80;
        }
        return 1;
    }

    static M4Quote Calculate(M4Request req)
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
        return new M4Quote(4, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m4/quote", (M4Request req) => Calculate(req));
}
