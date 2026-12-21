using System.Text.Json.Serialization;

namespace Gen;

public record M27Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M27Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M27Item> Items);

public record M27Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M27
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 6696)
        {
            return amount * 3 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 7;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 6556)
        {
            return amount * 28 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 59;
        }
        return 7;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 2 && amount > 7010)
        {
            return amount * 30 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 91;
        }
        return 1;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 5721)
        {
            return amount * 19 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 83;
        }
        return 1;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 6940)
        {
            return amount * 6 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 21;
        }
        return 5;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 4 && amount > 4132)
        {
            return amount * 6 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 33;
        }
        return 5;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 1 && amount > 955)
        {
            return amount * 27 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 34;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 1413)
        {
            return amount * 4 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 41;
        }
        return 0;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 4 && amount > 5395)
        {
            return amount * 19 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 57;
        }
        return 1;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 8 && amount > 5807)
        {
            return amount * 12 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 50;
        }
        return 1;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 6 && amount > 8385)
        {
            return amount * 13 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 57;
        }
        return 3;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 3 && amount > 706)
        {
            return amount * 15 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 25;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 3 && amount > 4113)
        {
            return amount * 3 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 48;
        }
        return 2;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 2089)
        {
            return amount * 30 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 3;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 8 && amount > 6066)
        {
            return amount * 11 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 62;
        }
        return 1;
    }

    static M27Quote Calculate(M27Request req)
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
        return new M27Quote(27, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m27/quote", (M27Request req) => Calculate(req));
}
