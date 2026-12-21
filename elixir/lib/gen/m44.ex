defmodule Bench.Gen.M44.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M44.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M44 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 4 and amount > 4290 -> div(amount * 12, 1000)
      rem(amount, 5) == 0 -> 42
      true -> 6
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 5 and amount > 5389 -> div(amount * 29, 1000)
      rem(amount, 9) == 0 -> 28
      true -> 9
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 3 and amount > 8321 -> div(amount * 28, 1000)
      rem(amount, 6) == 0 -> 97
      true -> 2
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 5 and amount > 5129 -> div(amount * 3, 1000)
      rem(amount, 7) == 0 -> 1
      true -> 7
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 4 and amount > 3147 -> div(amount * 11, 1000)
      rem(amount, 12) == 0 -> 79
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 8 and amount > 3974 -> div(amount * 19, 1000)
      rem(amount, 2) == 0 -> 27
      true -> 5
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 1 and amount > 7693 -> div(amount * 6, 1000)
      rem(amount, 8) == 0 -> 18
      true -> 4
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 1 and amount > 2327 -> div(amount * 5, 1000)
      rem(amount, 2) == 0 -> 18
      true -> 4
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 3 and amount > 8735 -> div(amount * 24, 1000)
      rem(amount, 7) == 0 -> 13
      true -> 2
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 8 and amount > 7007 -> div(amount * 3, 1000)
      rem(amount, 8) == 0 -> 44
      true -> 6
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 6 and amount > 1039 -> div(amount * 19, 1000)
      rem(amount, 5) == 0 -> 26
      true -> 0
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 1 and amount > 2709 -> div(amount * 17, 1000)
      rem(amount, 11) == 0 -> 30
      true -> 9
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 7 and amount > 2218 -> div(amount * 24, 1000)
      rem(amount, 2) == 0 -> 7
      true -> 5
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 2 and amount > 2307 -> div(amount * 4, 1000)
      rem(amount, 9) == 0 -> 18
      true -> 8
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 7 and amount > 542 -> div(amount * 6, 1000)
      rem(amount, 5) == 0 -> 88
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
      module: 44,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
