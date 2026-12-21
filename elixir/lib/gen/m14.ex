defmodule Bench.Gen.M14.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M14.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M14 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 5 and amount > 603 -> div(amount * 4, 1000)
      rem(amount, 12) == 0 -> 77
      true -> 9
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 6 and amount > 4065 -> div(amount * 2, 1000)
      rem(amount, 7) == 0 -> 44
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 1 and amount > 3841 -> div(amount * 9, 1000)
      rem(amount, 2) == 0 -> 77
      true -> 3
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 1 and amount > 5861 -> div(amount * 14, 1000)
      rem(amount, 12) == 0 -> 48
      true -> 2
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 5 and amount > 1776 -> div(amount * 7, 1000)
      rem(amount, 2) == 0 -> 64
      true -> 8
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 8 and amount > 1536 -> div(amount * 14, 1000)
      rem(amount, 3) == 0 -> 51
      true -> 8
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 3 and amount > 1993 -> div(amount * 21, 1000)
      rem(amount, 4) == 0 -> 51
      true -> 4
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 7 and amount > 5141 -> div(amount * 22, 1000)
      rem(amount, 6) == 0 -> 54
      true -> 0
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 5 and amount > 6352 -> div(amount * 14, 1000)
      rem(amount, 8) == 0 -> 3
      true -> 5
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 4 and amount > 6901 -> div(amount * 24, 1000)
      rem(amount, 8) == 0 -> 27
      true -> 0
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 7 and amount > 3065 -> div(amount * 14, 1000)
      rem(amount, 3) == 0 -> 12
      true -> 6
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 8051 -> div(amount * 25, 1000)
      rem(amount, 4) == 0 -> 17
      true -> 0
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 1 and amount > 2834 -> div(amount * 21, 1000)
      rem(amount, 8) == 0 -> 12
      true -> 9
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 6 and amount > 8765 -> div(amount * 6, 1000)
      rem(amount, 4) == 0 -> 45
      true -> 4
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 3 and amount > 3314 -> div(amount * 30, 1000)
      rem(amount, 3) == 0 -> 14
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
      module: 14,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
