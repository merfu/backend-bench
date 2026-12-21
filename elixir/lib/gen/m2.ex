defmodule Bench.Gen.M2.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M2.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M2 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 2 and amount > 5640 -> div(amount * 11, 1000)
      rem(amount, 13) == 0 -> 45
      true -> 9
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 8 and amount > 7974 -> div(amount * 3, 1000)
      rem(amount, 3) == 0 -> 35
      true -> 7
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 2 and amount > 1494 -> div(amount * 24, 1000)
      rem(amount, 13) == 0 -> 40
      true -> 9
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 8 and amount > 5162 -> div(amount * 23, 1000)
      rem(amount, 8) == 0 -> 86
      true -> 5
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 1 and amount > 8064 -> div(amount * 12, 1000)
      rem(amount, 4) == 0 -> 79
      true -> 1
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 8 and amount > 1465 -> div(amount * 7, 1000)
      rem(amount, 6) == 0 -> 17
      true -> 3
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 7 and amount > 6905 -> div(amount * 30, 1000)
      rem(amount, 9) == 0 -> 11
      true -> 2
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 8 and amount > 7080 -> div(amount * 18, 1000)
      rem(amount, 6) == 0 -> 18
      true -> 6
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 9 and amount > 5061 -> div(amount * 23, 1000)
      rem(amount, 8) == 0 -> 46
      true -> 6
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 4 and amount > 2972 -> div(amount * 3, 1000)
      rem(amount, 4) == 0 -> 20
      true -> 3
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 4 and amount > 697 -> div(amount * 16, 1000)
      rem(amount, 11) == 0 -> 24
      true -> 4
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 5 and amount > 567 -> div(amount * 5, 1000)
      rem(amount, 8) == 0 -> 69
      true -> 5
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 6 and amount > 2556 -> div(amount * 23, 1000)
      rem(amount, 10) == 0 -> 80
      true -> 0
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 8 and amount > 6928 -> div(amount * 13, 1000)
      rem(amount, 8) == 0 -> 51
      true -> 1
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 8 and amount > 7060 -> div(amount * 2, 1000)
      rem(amount, 5) == 0 -> 9
      true -> 3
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
      module: 2,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
