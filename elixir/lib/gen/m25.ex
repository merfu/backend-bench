defmodule Bench.Gen.M25.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M25.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M25 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 1 and amount > 5012 -> div(amount * 24, 1000)
      rem(amount, 11) == 0 -> 32
      true -> 7
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 3 and amount > 1321 -> div(amount * 12, 1000)
      rem(amount, 13) == 0 -> 92
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 2 and amount > 5302 -> div(amount * 21, 1000)
      rem(amount, 10) == 0 -> 91
      true -> 7
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 8 and amount > 4662 -> div(amount * 30, 1000)
      rem(amount, 2) == 0 -> 92
      true -> 0
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 1 and amount > 1492 -> div(amount * 1, 1000)
      rem(amount, 12) == 0 -> 88
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 2 and amount > 6872 -> div(amount * 10, 1000)
      rem(amount, 6) == 0 -> 94
      true -> 9
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 3 and amount > 8468 -> div(amount * 20, 1000)
      rem(amount, 2) == 0 -> 41
      true -> 5
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 8 and amount > 8197 -> div(amount * 22, 1000)
      rem(amount, 4) == 0 -> 19
      true -> 1
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 6 and amount > 3187 -> div(amount * 21, 1000)
      rem(amount, 8) == 0 -> 62
      true -> 6
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 8 and amount > 4956 -> div(amount * 26, 1000)
      rem(amount, 11) == 0 -> 43
      true -> 4
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 5 and amount > 1493 -> div(amount * 20, 1000)
      rem(amount, 12) == 0 -> 91
      true -> 9
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 753 -> div(amount * 27, 1000)
      rem(amount, 4) == 0 -> 77
      true -> 4
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 7 and amount > 4532 -> div(amount * 13, 1000)
      rem(amount, 8) == 0 -> 88
      true -> 6
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 4 and amount > 7893 -> div(amount * 10, 1000)
      rem(amount, 13) == 0 -> 1
      true -> 5
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 5 and amount > 4891 -> div(amount * 14, 1000)
      rem(amount, 4) == 0 -> 76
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
      module: 25,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
