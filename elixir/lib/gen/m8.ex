defmodule Bench.Gen.M8.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M8.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M8 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 1 and amount > 4267 -> div(amount * 3, 1000)
      rem(amount, 2) == 0 -> 6
      true -> 2
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 6 and amount > 2218 -> div(amount * 13, 1000)
      rem(amount, 9) == 0 -> 72
      true -> 0
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 1 and amount > 4506 -> div(amount * 16, 1000)
      rem(amount, 6) == 0 -> 1
      true -> 7
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 2 and amount > 8740 -> div(amount * 29, 1000)
      rem(amount, 10) == 0 -> 12
      true -> 8
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 2 and amount > 8263 -> div(amount * 9, 1000)
      rem(amount, 3) == 0 -> 34
      true -> 3
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 4 and amount > 4280 -> div(amount * 24, 1000)
      rem(amount, 12) == 0 -> 59
      true -> 7
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 7 and amount > 1757 -> div(amount * 16, 1000)
      rem(amount, 12) == 0 -> 37
      true -> 0
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 4 and amount > 1769 -> div(amount * 20, 1000)
      rem(amount, 4) == 0 -> 43
      true -> 4
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 5 and amount > 2686 -> div(amount * 1, 1000)
      rem(amount, 9) == 0 -> 8
      true -> 7
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 5 and amount > 2130 -> div(amount * 23, 1000)
      rem(amount, 5) == 0 -> 87
      true -> 7
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 5 and amount > 8962 -> div(amount * 10, 1000)
      rem(amount, 9) == 0 -> 60
      true -> 7
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 2 and amount > 3764 -> div(amount * 10, 1000)
      rem(amount, 3) == 0 -> 61
      true -> 0
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 5 and amount > 8019 -> div(amount * 3, 1000)
      rem(amount, 10) == 0 -> 58
      true -> 4
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 7 and amount > 3937 -> div(amount * 30, 1000)
      rem(amount, 5) == 0 -> 10
      true -> 9
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 2 and amount > 2822 -> div(amount * 24, 1000)
      rem(amount, 10) == 0 -> 34
      true -> 5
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
      module: 8,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
