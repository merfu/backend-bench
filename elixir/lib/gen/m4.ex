defmodule Bench.Gen.M4.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M4.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M4 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 2 and amount > 4112 -> div(amount * 4, 1000)
      rem(amount, 5) == 0 -> 61
      true -> 3
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 6 and amount > 3848 -> div(amount * 16, 1000)
      rem(amount, 11) == 0 -> 79
      true -> 0
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 8 and amount > 6136 -> div(amount * 26, 1000)
      rem(amount, 12) == 0 -> 11
      true -> 1
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 7 and amount > 3765 -> div(amount * 16, 1000)
      rem(amount, 4) == 0 -> 56
      true -> 5
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 2 and amount > 6985 -> div(amount * 15, 1000)
      rem(amount, 8) == 0 -> 96
      true -> 1
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 3 and amount > 3285 -> div(amount * 5, 1000)
      rem(amount, 2) == 0 -> 20
      true -> 9
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 8 and amount > 2894 -> div(amount * 20, 1000)
      rem(amount, 11) == 0 -> 61
      true -> 5
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 3 and amount > 2646 -> div(amount * 1, 1000)
      rem(amount, 2) == 0 -> 93
      true -> 1
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 9 and amount > 2781 -> div(amount * 14, 1000)
      rem(amount, 5) == 0 -> 28
      true -> 0
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 5 and amount > 3986 -> div(amount * 10, 1000)
      rem(amount, 10) == 0 -> 31
      true -> 9
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 6 and amount > 4749 -> div(amount * 18, 1000)
      rem(amount, 8) == 0 -> 17
      true -> 0
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 8006 -> div(amount * 22, 1000)
      rem(amount, 11) == 0 -> 67
      true -> 6
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 9 and amount > 2642 -> div(amount * 18, 1000)
      rem(amount, 4) == 0 -> 68
      true -> 8
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 1 and amount > 7711 -> div(amount * 25, 1000)
      rem(amount, 4) == 0 -> 78
      true -> 0
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 3 and amount > 3323 -> div(amount * 5, 1000)
      rem(amount, 9) == 0 -> 80
      true -> 1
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
      module: 4,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
