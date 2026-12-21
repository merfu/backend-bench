using System.Text.Json.Serialization;

namespace Gen;

public record M38Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M38Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M38Item> Items);

public record M38Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M38
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 1 && amount > 6976)
        {
            return amount * 27 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 38;
        }
        return 5;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 3 && amount > 3260)
        {
            return amount * 4 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 40;
        }
        return 9;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 6 && amount > 6715)
        {
            return amount * 6 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 46;
        }
        return 5;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 4 && amount > 6537)
        {
            return amount * 5 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 48;
        }
        return 4;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 4 && amount > 1445)
        {
            return amount * 2 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 73;
        }
        return 6;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 1 && amount > 4046)
        {
            return amount * 16 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 64;
        }
        return 2;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 5 && amount > 1814)
        {
            return amount * 5 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 30;
        }
        return 2;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 3 && amount > 7761)
        {
            return amount * 21 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 12;
        }
        return 0;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 8 && amount > 8354)
        {
            return amount * 7 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 93;
        }
        return 5;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 1 && amount > 1024)
        {
            return amount * 27 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 66;
        }
        return 6;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 3 && amount > 5140)
        {
            return amount * 3 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 8;
        }
        return 8;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 7 && amount > 6048)
        {
            return amount * 3 / 1000;
        }
        if (amount % 9 == 0)
        {
            return 2;
        }
        return 2;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 3 && amount > 6706)
        {
            return amount * 10 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 57;
        }
        return 9;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 6 && amount > 3701)
        {
            return amount * 16 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 70;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 9 && amount > 8044)
        {
            return amount * 14 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 81;
        }
        return 2;
    }

    static M38Quote Calculate(M38Request req)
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
        return new M38Quote(38, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m38/quote", (M38Request req) => Calculate(req));
}
