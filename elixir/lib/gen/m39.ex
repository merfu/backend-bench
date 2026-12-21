defmodule Bench.Gen.M39.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M39.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M39 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 7 and amount > 1834 -> div(amount * 26, 1000)
      rem(amount, 2) == 0 -> 93
      true -> 5
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 5 and amount > 7399 -> div(amount * 12, 1000)
      rem(amount, 9) == 0 -> 85
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 5 and amount > 6126 -> div(amount * 17, 1000)
      rem(amount, 12) == 0 -> 4
      true -> 3
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 4 and amount > 7829 -> div(amount * 23, 1000)
      rem(amount, 3) == 0 -> 19
      true -> 9
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 6 and amount > 7321 -> div(amount * 12, 1000)
      rem(amount, 10) == 0 -> 31
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 8 and amount > 6993 -> div(amount * 9, 1000)
      rem(amount, 3) == 0 -> 30
      true -> 2
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 4 and amount > 2339 -> div(amount * 8, 1000)
      rem(amount, 6) == 0 -> 84
      true -> 1
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 4 and amount > 4621 -> div(amount * 23, 1000)
      rem(amount, 9) == 0 -> 30
      true -> 8
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 8 and amount > 4211 -> div(amount * 18, 1000)
      rem(amount, 11) == 0 -> 90
      true -> 1
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 9 and amount > 1814 -> div(amount * 28, 1000)
      rem(amount, 8) == 0 -> 87
      true -> 1
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 8 and amount > 2700 -> div(amount * 28, 1000)
      rem(amount, 10) == 0 -> 71
      true -> 8
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 2 and amount > 8940 -> div(amount * 4, 1000)
      rem(amount, 9) == 0 -> 88
      true -> 6
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 9 and amount > 3305 -> div(amount * 7, 1000)
      rem(amount, 11) == 0 -> 61
      true -> 1
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 3 and amount > 6617 -> div(amount * 25, 1000)
      rem(amount, 11) == 0 -> 8
      true -> 6
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 4 and amount > 1273 -> div(amount * 12, 1000)
      rem(amount, 2) == 0 -> 2
      true -> 9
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
      module: 39,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
