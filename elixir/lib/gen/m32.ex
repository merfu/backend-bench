defmodule Bench.Gen.M32.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M32.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M32 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 5 and amount > 2585 -> div(amount * 14, 1000)
      rem(amount, 3) == 0 -> 1
      true -> 6
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 9 and amount > 2424 -> div(amount * 16, 1000)
      rem(amount, 8) == 0 -> 74
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 7 and amount > 5076 -> div(amount * 28, 1000)
      rem(amount, 11) == 0 -> 78
      true -> 1
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 7 and amount > 7910 -> div(amount * 23, 1000)
      rem(amount, 9) == 0 -> 37
      true -> 5
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 5 and amount > 6282 -> div(amount * 13, 1000)
      rem(amount, 10) == 0 -> 72
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 5775 -> div(amount * 1, 1000)
      rem(amount, 13) == 0 -> 64
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 8 and amount > 5415 -> div(amount * 6, 1000)
      rem(amount, 10) == 0 -> 39
      true -> 2
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 7 and amount > 6676 -> div(amount * 19, 1000)
      rem(amount, 5) == 0 -> 12
      true -> 5
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 6 and amount > 4475 -> div(amount * 11, 1000)
      rem(amount, 5) == 0 -> 55
      true -> 0
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 1 and amount > 1277 -> div(amount * 9, 1000)
      rem(amount, 11) == 0 -> 64
      true -> 4
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 9 and amount > 5618 -> div(amount * 18, 1000)
      rem(amount, 11) == 0 -> 56
      true -> 8
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 9 and amount > 7546 -> div(amount * 13, 1000)
      rem(amount, 9) == 0 -> 46
      true -> 0
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 6 and amount > 7923 -> div(amount * 1, 1000)
      rem(amount, 12) == 0 -> 9
      true -> 8
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 4 and amount > 2121 -> div(amount * 14, 1000)
      rem(amount, 7) == 0 -> 65
      true -> 6
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 9 and amount > 3026 -> div(amount * 29, 1000)
      rem(amount, 5) == 0 -> 54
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
      module: 32,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
