defmodule Bench.Gen.M21.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M21.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M21 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 7 and amount > 4244 -> div(amount * 22, 1000)
      rem(amount, 13) == 0 -> 84
      true -> 9
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 4 and amount > 3473 -> div(amount * 21, 1000)
      rem(amount, 3) == 0 -> 59
      true -> 6
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 6 and amount > 4756 -> div(amount * 21, 1000)
      rem(amount, 13) == 0 -> 13
      true -> 6
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 4 and amount > 7055 -> div(amount * 23, 1000)
      rem(amount, 13) == 0 -> 81
      true -> 2
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 5 and amount > 7439 -> div(amount * 16, 1000)
      rem(amount, 9) == 0 -> 3
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 8991 -> div(amount * 22, 1000)
      rem(amount, 12) == 0 -> 24
      true -> 5
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 1 and amount > 6868 -> div(amount * 27, 1000)
      rem(amount, 9) == 0 -> 14
      true -> 0
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 5 and amount > 4069 -> div(amount * 6, 1000)
      rem(amount, 13) == 0 -> 26
      true -> 8
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 6 and amount > 2156 -> div(amount * 28, 1000)
      rem(amount, 11) == 0 -> 59
      true -> 8
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 4 and amount > 8294 -> div(amount * 17, 1000)
      rem(amount, 2) == 0 -> 82
      true -> 5
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 9 and amount > 6117 -> div(amount * 14, 1000)
      rem(amount, 13) == 0 -> 59
      true -> 3
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 3 and amount > 6930 -> div(amount * 17, 1000)
      rem(amount, 3) == 0 -> 94
      true -> 9
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 6 and amount > 1427 -> div(amount * 9, 1000)
      rem(amount, 6) == 0 -> 49
      true -> 6
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 1 and amount > 718 -> div(amount * 3, 1000)
      rem(amount, 8) == 0 -> 54
      true -> 5
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 5 and amount > 2290 -> div(amount * 8, 1000)
      rem(amount, 6) == 0 -> 95
      true -> 6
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
      module: 21,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
