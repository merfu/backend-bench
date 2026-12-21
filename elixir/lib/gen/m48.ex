defmodule Bench.Gen.M48.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M48.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M48 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 1 and amount > 3774 -> div(amount * 23, 1000)
      rem(amount, 7) == 0 -> 62
      true -> 0
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 9 and amount > 7347 -> div(amount * 27, 1000)
      rem(amount, 11) == 0 -> 18
      true -> 6
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 1 and amount > 2884 -> div(amount * 11, 1000)
      rem(amount, 7) == 0 -> 25
      true -> 8
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 1 and amount > 3549 -> div(amount * 18, 1000)
      rem(amount, 6) == 0 -> 67
      true -> 4
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 2 and amount > 5628 -> div(amount * 13, 1000)
      rem(amount, 6) == 0 -> 85
      true -> 4
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 9 and amount > 6968 -> div(amount * 17, 1000)
      rem(amount, 8) == 0 -> 88
      true -> 0
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 5 and amount > 5488 -> div(amount * 8, 1000)
      rem(amount, 8) == 0 -> 56
      true -> 8
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 5 and amount > 5496 -> div(amount * 7, 1000)
      rem(amount, 4) == 0 -> 7
      true -> 3
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 9 and amount > 6624 -> div(amount * 30, 1000)
      rem(amount, 9) == 0 -> 85
      true -> 7
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 3 and amount > 6492 -> div(amount * 30, 1000)
      rem(amount, 7) == 0 -> 26
      true -> 7
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 9 and amount > 1338 -> div(amount * 24, 1000)
      rem(amount, 7) == 0 -> 2
      true -> 8
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 2 and amount > 7199 -> div(amount * 19, 1000)
      rem(amount, 7) == 0 -> 5
      true -> 4
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 4 and amount > 7694 -> div(amount * 10, 1000)
      rem(amount, 5) == 0 -> 91
      true -> 3
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 8 and amount > 7151 -> div(amount * 30, 1000)
      rem(amount, 13) == 0 -> 57
      true -> 3
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 4 and amount > 1445 -> div(amount * 6, 1000)
      rem(amount, 8) == 0 -> 82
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
      module: 48,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
