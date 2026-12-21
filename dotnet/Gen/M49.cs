using System.Text.Json.Serialization;

namespace Gen;

public record M49Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M49Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M49Item> Items);

public record M49Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M49
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 2744)
        {
            return amount * 28 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 77;
        }
        return 7;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 732)
        {
            return amount * 30 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 72;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 8 && amount > 4117)
        {
            return amount * 22 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 87;
        }
        return 4;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 4 && amount > 3104)
        {
            return amount * 5 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 27;
        }
        return 8;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 2 && amount > 8129)
        {
            return amount * 4 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 12;
        }
        return 0;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 7 && amount > 4166)
        {
            return amount * 22 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 91;
        }
        return 7;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 7 && amount > 3036)
        {
            return amount * 28 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 90;
        }
        return 2;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 1 && amount > 3123)
        {
            return amount * 27 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 38;
        }
        return 3;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 6 && amount > 3022)
        {
            return amount * 10 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 42;
        }
        return 8;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 2988)
        {
            return amount * 26 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 30;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 1 && amount > 5867)
        {
            return amount * 13 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 83;
        }
        return 4;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 4 && amount > 2033)
        {
            return amount * 7 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 20;
        }
        return 2;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 7 && amount > 5958)
        {
            return amount * 22 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 15;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 6 && amount > 2500)
        {
            return amount * 22 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 84;
        }
        return 8;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 1694)
        {
            return amount * 10 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 45;
        }
        return 0;
    }

    static M49Quote Calculate(M49Request req)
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
        return new M49Quote(49, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m49/quote", (M49Request req) => Calculate(req));
}
