using System.Text.Json.Serialization;

namespace Gen;

public record M26Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M26Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M26Item> Items);

public record M26Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M26
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 5 && amount > 2804)
        {
            return amount * 26 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 19;
        }
        return 4;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 9 && amount > 8691)
        {
            return amount * 12 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 11;
        }
        return 8;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 9 && amount > 8442)
        {
            return amount * 26 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 26;
        }
        return 3;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 5 && amount > 1443)
        {
            return amount * 22 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 60;
        }
        return 3;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 5 && amount > 653)
        {
            return amount * 26 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 59;
        }
        return 8;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 2 && amount > 6318)
        {
            return amount * 25 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 30;
        }
        return 6;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 9 && amount > 4752)
        {
            return amount * 29 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 42;
        }
        return 7;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 9 && amount > 3807)
        {
            return amount * 7 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 25;
        }
        return 1;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 3 && amount > 5248)
        {
            return amount * 12 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 73;
        }
        return 5;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 7 && amount > 8974)
        {
            return amount * 28 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 32;
        }
        return 0;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 8 && amount > 6628)
        {
            return amount * 28 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 48;
        }
        return 7;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 2 && amount > 3058)
        {
            return amount * 11 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 4;
        }
        return 5;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 5 && amount > 837)
        {
            return amount * 4 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 27;
        }
        return 9;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 8 && amount > 3999)
        {
            return amount * 9 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 55;
        }
        return 1;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 8 && amount > 2644)
        {
            return amount * 9 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 44;
        }
        return 3;
    }

    static M26Quote Calculate(M26Request req)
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
        return new M26Quote(26, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m26/quote", (M26Request req) => Calculate(req));
}
