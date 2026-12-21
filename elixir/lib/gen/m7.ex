defmodule Bench.Gen.M7.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M7.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M7 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 4 and amount > 4261 -> div(amount * 11, 1000)
      rem(amount, 5) == 0 -> 91
      true -> 2
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 7 and amount > 6194 -> div(amount * 2, 1000)
      rem(amount, 4) == 0 -> 2
      true -> 1
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 5 and amount > 7557 -> div(amount * 6, 1000)
      rem(amount, 2) == 0 -> 11
      true -> 6
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 9 and amount > 5119 -> div(amount * 20, 1000)
      rem(amount, 5) == 0 -> 89
      true -> 4
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 1 and amount > 8027 -> div(amount * 6, 1000)
      rem(amount, 4) == 0 -> 35
      true -> 7
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 1 and amount > 4812 -> div(amount * 12, 1000)
      rem(amount, 7) == 0 -> 71
      true -> 5
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 4 and amount > 1064 -> div(amount * 29, 1000)
      rem(amount, 6) == 0 -> 28
      true -> 5
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 3 and amount > 517 -> div(amount * 11, 1000)
      rem(amount, 8) == 0 -> 11
      true -> 7
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 5 and amount > 8737 -> div(amount * 21, 1000)
      rem(amount, 5) == 0 -> 32
      true -> 8
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 1 and amount > 1988 -> div(amount * 9, 1000)
      rem(amount, 3) == 0 -> 19
      true -> 6
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 1 and amount > 6954 -> div(amount * 1, 1000)
      rem(amount, 6) == 0 -> 39
      true -> 3
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 2 and amount > 3043 -> div(amount * 22, 1000)
      rem(amount, 13) == 0 -> 77
      true -> 6
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 6 and amount > 8596 -> div(amount * 5, 1000)
      rem(amount, 6) == 0 -> 93
      true -> 9
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 3 and amount > 1217 -> div(amount * 27, 1000)
      rem(amount, 13) == 0 -> 66
      true -> 6
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 9 and amount > 2782 -> div(amount * 30, 1000)
      rem(amount, 10) == 0 -> 97
      true -> 8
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
      module: 7,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
