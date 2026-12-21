defmodule Bench.Gen.M37.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M37.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M37 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 6 and amount > 7244 -> div(amount * 3, 1000)
      rem(amount, 5) == 0 -> 82
      true -> 4
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 3 and amount > 2737 -> div(amount * 22, 1000)
      rem(amount, 13) == 0 -> 63
      true -> 7
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 4 and amount > 4460 -> div(amount * 1, 1000)
      rem(amount, 10) == 0 -> 89
      true -> 7
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 3 and amount > 6258 -> div(amount * 23, 1000)
      rem(amount, 6) == 0 -> 18
      true -> 2
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 4 and amount > 5965 -> div(amount * 21, 1000)
      rem(amount, 3) == 0 -> 71
      true -> 6
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 3 and amount > 3036 -> div(amount * 20, 1000)
      rem(amount, 9) == 0 -> 99
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 4 and amount > 2375 -> div(amount * 23, 1000)
      rem(amount, 6) == 0 -> 2
      true -> 5
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 8 and amount > 3882 -> div(amount * 2, 1000)
      rem(amount, 2) == 0 -> 36
      true -> 4
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 4 and amount > 2311 -> div(amount * 23, 1000)
      rem(amount, 6) == 0 -> 58
      true -> 1
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 3 and amount > 5816 -> div(amount * 15, 1000)
      rem(amount, 9) == 0 -> 73
      true -> 5
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 5 and amount > 3254 -> div(amount * 18, 1000)
      rem(amount, 3) == 0 -> 6
      true -> 0
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 8 and amount > 8454 -> div(amount * 3, 1000)
      rem(amount, 13) == 0 -> 92
      true -> 5
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 5 and amount > 2282 -> div(amount * 21, 1000)
      rem(amount, 9) == 0 -> 56
      true -> 7
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 4 and amount > 5772 -> div(amount * 1, 1000)
      rem(amount, 7) == 0 -> 12
      true -> 4
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 5 and amount > 4530 -> div(amount * 3, 1000)
      rem(amount, 4) == 0 -> 96
      true -> 0
    end
  end

  def calculate(%{"customer" => customer, "items" => raw}) do
    items = Enum.map(raw, fn i -> %Item{sku: i["sku"], qty: i["qty"], price_cents: i["price_cents"]} end)
    sub = Enum.reduce(items, 0, fn i, acc -> acc + i.qty * i.price_cents end)
    qty = Enum.reduce(items, 0, fn i, acc -> acc + i.qty end)
    adj = 0
    adj = adj + rule1(sub, qty)
    adj = adj + rule2(sub, qty)
    adj = adj + rule3(sub, qty)
    adj = adj + rule4(sub, qty)
    adj = adj + rule5(sub, qty)
    adj = adj + rule6(sub, qty)
    adj = adj + rule7(sub, qty)
    adj = adj + rule8(sub, qty)
    adj = adj + rule9(sub, qty)
    adj = adj + rule10(sub, qty)
    adj = adj + rule11(sub, qty)
    adj = adj + rule12(sub, qty)
    adj = adj + rule13(sub, qty)
    adj = adj + rule14(sub, qty)
    adj = adj + rule15(sub, qty)
    discount = rem(adj, div(sub, 2) + 1)
    tax = div((sub - discount) * 19, 100)

    %Quote{
      module: 37,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
