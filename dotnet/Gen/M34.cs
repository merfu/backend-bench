using System.Text.Json.Serialization;

namespace Gen;

public record M34Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M34Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M34Item> Items);

public record M34Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M34
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 1038)
        {
            return amount * 9 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 13;
        }
        return 9;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 6216)
        {
            return amount * 7 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 80;
        }
        return 6;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 1395)
        {
            return amount * 8 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 75;
        }
        return 0;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 8 && amount > 1394)
        {
            return amount * 20 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 32;
        }
        return 3;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 1 && amount > 3111)
        {
            return amount * 30 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 23;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 1 && amount > 7961)
        {
            return amount * 10 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 78;
        }
        return 4;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 8 && amount > 1606)
        {
            return amount * 8 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 50;
        }
        return 9;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 4 && amount > 7274)
        {
            return amount * 10 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 92;
        }
        return 7;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 4487)
        {
            return amount * 3 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 22;
        }
        return 5;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 7 && amount > 3556)
        {
            return amount * 1 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 51;
        }
        return 8;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 2382)
        {
            return amount * 11 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 50;
        }
        return 5;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 7 && amount > 1572)
        {
            return amount * 4 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 45;
        }
        return 8;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 4 && amount > 6846)
        {
            return amount * 7 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 37;
        }
        return 5;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 4 && amount > 7636)
        {
            return amount * 2 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 86;
        }
        return 0;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 6 && amount > 3054)
        {
            return amount * 8 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 17;
        }
        return 1;
    }

    static M34Quote Calculate(M34Request req)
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
        return new M34Quote(34, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m34/quote", (M34Request req) => Calculate(req));
}
