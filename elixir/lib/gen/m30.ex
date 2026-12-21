defmodule Bench.Gen.M30.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M30.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M30 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 8 and amount > 8704 -> div(amount * 25, 1000)
      rem(amount, 6) == 0 -> 15
      true -> 1
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 2 and amount > 7146 -> div(amount * 29, 1000)
      rem(amount, 4) == 0 -> 70
      true -> 9
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 4 and amount > 4219 -> div(amount * 5, 1000)
      rem(amount, 12) == 0 -> 74
      true -> 7
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 7 and amount > 3192 -> div(amount * 27, 1000)
      rem(amount, 2) == 0 -> 82
      true -> 6
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 7 and amount > 1093 -> div(amount * 13, 1000)
      rem(amount, 2) == 0 -> 47
      true -> 5
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 4438 -> div(amount * 27, 1000)
      rem(amount, 7) == 0 -> 92
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 6 and amount > 7063 -> div(amount * 28, 1000)
      rem(amount, 10) == 0 -> 7
      true -> 5
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 9 and amount > 2902 -> div(amount * 22, 1000)
      rem(amount, 7) == 0 -> 32
      true -> 6
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 1 and amount > 6470 -> div(amount * 4, 1000)
      rem(amount, 10) == 0 -> 24
      true -> 1
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 6 and amount > 7594 -> div(amount * 7, 1000)
      rem(amount, 10) == 0 -> 86
      true -> 0
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 4 and amount > 2784 -> div(amount * 14, 1000)
      rem(amount, 8) == 0 -> 59
      true -> 0
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 1 and amount > 1063 -> div(amount * 28, 1000)
      rem(amount, 12) == 0 -> 80
      true -> 4
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 5 and amount > 1086 -> div(amount * 20, 1000)
      rem(amount, 3) == 0 -> 33
      true -> 1
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 9 and amount > 723 -> div(amount * 14, 1000)
      rem(amount, 5) == 0 -> 6
      true -> 4
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 2 and amount > 5503 -> div(amount * 12, 1000)
      rem(amount, 12) == 0 -> 22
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
      module: 30,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
