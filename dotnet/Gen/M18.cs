using System.Text.Json.Serialization;

namespace Gen;

public record M18Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M18Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M18Item> Items);

public record M18Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M18
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 3 && amount > 4201)
        {
            return amount * 4 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 30;
        }
        return 0;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 2 && amount > 5997)
        {
            return amount * 29 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 89;
        }
        return 4;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 4857)
        {
            return amount * 21 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 87;
        }
        return 6;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 9 && amount > 4846)
        {
            return amount * 10 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 28;
        }
        return 1;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 9 && amount > 749)
        {
            return amount * 6 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 31;
        }
        return 3;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 3 && amount > 5855)
        {
            return amount * 7 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 43;
        }
        return 9;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 4 && amount > 6716)
        {
            return amount * 30 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 89;
        }
        return 8;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 8 && amount > 8235)
        {
            return amount * 27 / 1000;
        }
        if (amount % 10 == 0)
        {
            return 90;
        }
        return 0;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 1 && amount > 7663)
        {
            return amount * 24 / 1000;
        }
        if (amount % 5 == 0)
        {
            return 74;
        }
        return 4;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 6915)
        {
            return amount * 20 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 10;
        }
        return 9;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 3 && amount > 2869)
        {
            return amount * 2 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 15;
        }
        return 1;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 3 && amount > 6150)
        {
            return amount * 5 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 4;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 1 && amount > 2767)
        {
            return amount * 23 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 82;
        }
        return 0;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 2 && amount > 1264)
        {
            return amount * 3 / 1000;
        }
        if (amount % 11 == 0)
        {
            return 98;
        }
        return 5;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 4 && amount > 1580)
        {
            return amount * 29 / 1000;
        }
        if (amount % 13 == 0)
        {
            return 50;
        }
        return 1;
    }

    static M18Quote Calculate(M18Request req)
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
        return new M18Quote(18, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m18/quote", (M18Request req) => Calculate(req));
}
