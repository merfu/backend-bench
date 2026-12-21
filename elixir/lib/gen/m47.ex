defmodule Bench.Gen.M47.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M47.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M47 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 5 and amount > 4462 -> div(amount * 9, 1000)
      rem(amount, 9) == 0 -> 12
      true -> 8
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 8 and amount > 1955 -> div(amount * 7, 1000)
      rem(amount, 4) == 0 -> 55
      true -> 4
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 6 and amount > 1219 -> div(amount * 23, 1000)
      rem(amount, 9) == 0 -> 49
      true -> 5
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 1 and amount > 5337 -> div(amount * 14, 1000)
      rem(amount, 8) == 0 -> 83
      true -> 9
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 5 and amount > 6272 -> div(amount * 8, 1000)
      rem(amount, 8) == 0 -> 75
      true -> 2
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 4 and amount > 6600 -> div(amount * 3, 1000)
      rem(amount, 12) == 0 -> 27
      true -> 5
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 2 and amount > 1809 -> div(amount * 25, 1000)
      rem(amount, 9) == 0 -> 49
      true -> 6
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 9 and amount > 7294 -> div(amount * 16, 1000)
      rem(amount, 12) == 0 -> 97
      true -> 0
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 2 and amount > 8078 -> div(amount * 30, 1000)
      rem(amount, 9) == 0 -> 90
      true -> 6
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 7 and amount > 8259 -> div(amount * 6, 1000)
      rem(amount, 3) == 0 -> 57
      true -> 6
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 8 and amount > 2716 -> div(amount * 17, 1000)
      rem(amount, 2) == 0 -> 86
      true -> 3
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 4 and amount > 7081 -> div(amount * 18, 1000)
      rem(amount, 2) == 0 -> 88
      true -> 4
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 9 and amount > 5909 -> div(amount * 25, 1000)
      rem(amount, 8) == 0 -> 99
      true -> 7
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 2 and amount > 1975 -> div(amount * 8, 1000)
      rem(amount, 3) == 0 -> 74
      true -> 0
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 2 and amount > 8641 -> div(amount * 3, 1000)
      rem(amount, 5) == 0 -> 73
      true -> 7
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
      module: 47,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
