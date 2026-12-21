defmodule Bench.Gen.M23.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M23.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M23 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 9 and amount > 1788 -> div(amount * 24, 1000)
      rem(amount, 9) == 0 -> 86
      true -> 1
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 9 and amount > 2440 -> div(amount * 9, 1000)
      rem(amount, 8) == 0 -> 30
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 8 and amount > 8578 -> div(amount * 18, 1000)
      rem(amount, 2) == 0 -> 62
      true -> 7
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 3 and amount > 8550 -> div(amount * 8, 1000)
      rem(amount, 9) == 0 -> 22
      true -> 8
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 1 and amount > 3127 -> div(amount * 27, 1000)
      rem(amount, 7) == 0 -> 60
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 8 and amount > 5363 -> div(amount * 27, 1000)
      rem(amount, 9) == 0 -> 48
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 7 and amount > 1735 -> div(amount * 6, 1000)
      rem(amount, 12) == 0 -> 47
      true -> 0
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 1 and amount > 1251 -> div(amount * 22, 1000)
      rem(amount, 13) == 0 -> 43
      true -> 1
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 9 and amount > 8432 -> div(amount * 16, 1000)
      rem(amount, 4) == 0 -> 5
      true -> 3
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 7 and amount > 2579 -> div(amount * 11, 1000)
      rem(amount, 3) == 0 -> 85
      true -> 5
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 6 and amount > 8274 -> div(amount * 25, 1000)
      rem(amount, 10) == 0 -> 71
      true -> 3
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 5 and amount > 7630 -> div(amount * 11, 1000)
      rem(amount, 8) == 0 -> 33
      true -> 8
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 1 and amount > 5237 -> div(amount * 10, 1000)
      rem(amount, 7) == 0 -> 64
      true -> 6
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 6 and amount > 8753 -> div(amount * 9, 1000)
      rem(amount, 10) == 0 -> 45
      true -> 3
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 8 and amount > 2432 -> div(amount * 11, 1000)
      rem(amount, 5) == 0 -> 41
      true -> 4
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
      module: 23,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
