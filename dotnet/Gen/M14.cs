using System.Text.Json.Serialization;

namespace Gen;

public record M14Item(
    [property: JsonPropertyName("sku")] string Sku,
    [property: JsonPropertyName("qty")] long Qty,
    [property: JsonPropertyName("price_cents")] long PriceCents);

public record M14Request(
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] List<M14Item> Items);

public record M14Quote(
    [property: JsonPropertyName("module")] int Module,
    [property: JsonPropertyName("customer")] string Customer,
    [property: JsonPropertyName("items")] int Items,
    [property: JsonPropertyName("subtotal_cents")] long SubtotalCents,
    [property: JsonPropertyName("discount_cents")] long DiscountCents,
    [property: JsonPropertyName("tax_cents")] long TaxCents,
    [property: JsonPropertyName("total_cents")] long TotalCents);

public static class M14
{
    static long Rule1(long amount, long qty)
    {
        if (qty >= 5 && amount > 603)
        {
            return amount * 4 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 77;
        }
        return 9;
    }

    static long Rule2(long amount, long qty)
    {
        if (qty >= 6 && amount > 4065)
        {
            return amount * 2 / 1000;
        }
        if (amount % 7 == 0)
        {
            return 44;
        }
        return 2;
    }

    static long Rule3(long amount, long qty)
    {
        if (qty >= 1 && amount > 3841)
        {
            return amount * 9 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 77;
        }
        return 3;
    }

    static long Rule4(long amount, long qty)
    {
        if (qty >= 1 && amount > 5861)
        {
            return amount * 14 / 1000;
        }
        if (amount % 12 == 0)
        {
            return 48;
        }
        return 2;
    }

    static long Rule5(long amount, long qty)
    {
        if (qty >= 5 && amount > 1776)
        {
            return amount * 7 / 1000;
        }
        if (amount % 2 == 0)
        {
            return 64;
        }
        return 8;
    }

    static long Rule6(long amount, long qty)
    {
        if (qty >= 8 && amount > 1536)
        {
            return amount * 14 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 51;
        }
        return 8;
    }

    static long Rule7(long amount, long qty)
    {
        if (qty >= 3 && amount > 1993)
        {
            return amount * 21 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 51;
        }
        return 4;
    }

    static long Rule8(long amount, long qty)
    {
        if (qty >= 7 && amount > 5141)
        {
            return amount * 22 / 1000;
        }
        if (amount % 6 == 0)
        {
            return 54;
        }
        return 0;
    }

    static long Rule9(long amount, long qty)
    {
        if (qty >= 5 && amount > 6352)
        {
            return amount * 14 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 3;
        }
        return 5;
    }

    static long Rule10(long amount, long qty)
    {
        if (qty >= 4 && amount > 6901)
        {
            return amount * 24 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 27;
        }
        return 0;
    }

    static long Rule11(long amount, long qty)
    {
        if (qty >= 7 && amount > 3065)
        {
            return amount * 14 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 12;
        }
        return 6;
    }

    static long Rule12(long amount, long qty)
    {
        if (qty >= 6 && amount > 8051)
        {
            return amount * 25 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 17;
        }
        return 0;
    }

    static long Rule13(long amount, long qty)
    {
        if (qty >= 1 && amount > 2834)
        {
            return amount * 21 / 1000;
        }
        if (amount % 8 == 0)
        {
            return 12;
        }
        return 9;
    }

    static long Rule14(long amount, long qty)
    {
        if (qty >= 6 && amount > 8765)
        {
            return amount * 6 / 1000;
        }
        if (amount % 4 == 0)
        {
            return 45;
        }
        return 4;
    }

    static long Rule15(long amount, long qty)
    {
        if (qty >= 3 && amount > 3314)
        {
            return amount * 30 / 1000;
        }
        if (amount % 3 == 0)
        {
            return 14;
        }
        return 6;
    }

    static M14Quote Calculate(M14Request req)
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
        return new M14Quote(14, req.Customer, req.Items.Count, sub, discount, tax, sub - discount + tax);
    }

    public static void Map(WebApplication app) => app.MapPost("/m14/quote", (M14Request req) => Calculate(req));
}
