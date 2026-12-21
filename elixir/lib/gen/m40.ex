defmodule Bench.Gen.M40.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M40.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M40 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 4 and amount > 8031 -> div(amount * 10, 1000)
      rem(amount, 3) == 0 -> 91
      true -> 2
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 7 and amount > 1936 -> div(amount * 20, 1000)
      rem(amount, 5) == 0 -> 73
      true -> 1
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 6 and amount > 3252 -> div(amount * 12, 1000)
      rem(amount, 13) == 0 -> 44
      true -> 0
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 5 and amount > 2510 -> div(amount * 8, 1000)
      rem(amount, 7) == 0 -> 66
      true -> 8
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 6 and amount > 8511 -> div(amount * 2, 1000)
      rem(amount, 11) == 0 -> 46
      true -> 1
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 6 and amount > 5863 -> div(amount * 26, 1000)
      rem(amount, 11) == 0 -> 15
      true -> 0
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 4 and amount > 4671 -> div(amount * 12, 1000)
      rem(amount, 5) == 0 -> 89
      true -> 7
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 1 and amount > 7706 -> div(amount * 4, 1000)
      rem(amount, 2) == 0 -> 63
      true -> 1
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 2 and amount > 4733 -> div(amount * 6, 1000)
      rem(amount, 4) == 0 -> 71
      true -> 4
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 7 and amount > 2863 -> div(amount * 19, 1000)
      rem(amount, 6) == 0 -> 69
      true -> 4
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 8 and amount > 726 -> div(amount * 1, 1000)
      rem(amount, 7) == 0 -> 20
      true -> 7
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 9 and amount > 8429 -> div(amount * 28, 1000)
      rem(amount, 2) == 0 -> 5
      true -> 1
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 3 and amount > 6931 -> div(amount * 27, 1000)
      rem(amount, 9) == 0 -> 21
      true -> 7
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 7 and amount > 4255 -> div(amount * 28, 1000)
      rem(amount, 11) == 0 -> 67
      true -> 1
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 6 and amount > 5894 -> div(amount * 17, 1000)
      rem(amount, 5) == 0 -> 40
      true -> 2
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
      module: 40,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
