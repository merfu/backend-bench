defmodule Bench.Gen.M49.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M49.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M49 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 1 and amount > 2744 -> div(amount * 28, 1000)
      rem(amount, 3) == 0 -> 77
      true -> 7
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 3 and amount > 732 -> div(amount * 30, 1000)
      rem(amount, 13) == 0 -> 72
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 8 and amount > 4117 -> div(amount * 22, 1000)
      rem(amount, 13) == 0 -> 87
      true -> 4
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 4 and amount > 3104 -> div(amount * 5, 1000)
      rem(amount, 13) == 0 -> 27
      true -> 8
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 2 and amount > 8129 -> div(amount * 4, 1000)
      rem(amount, 5) == 0 -> 12
      true -> 0
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 4166 -> div(amount * 22, 1000)
      rem(amount, 6) == 0 -> 91
      true -> 7
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 7 and amount > 3036 -> div(amount * 28, 1000)
      rem(amount, 2) == 0 -> 90
      true -> 2
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 1 and amount > 3123 -> div(amount * 27, 1000)
      rem(amount, 9) == 0 -> 38
      true -> 3
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 6 and amount > 3022 -> div(amount * 10, 1000)
      rem(amount, 6) == 0 -> 42
      true -> 8
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 4 and amount > 2988 -> div(amount * 26, 1000)
      rem(amount, 12) == 0 -> 30
      true -> 6
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 1 and amount > 5867 -> div(amount * 13, 1000)
      rem(amount, 4) == 0 -> 83
      true -> 4
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 4 and amount > 2033 -> div(amount * 7, 1000)
      rem(amount, 9) == 0 -> 20
      true -> 2
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 7 and amount > 5958 -> div(amount * 22, 1000)
      rem(amount, 8) == 0 -> 15
      true -> 0
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 6 and amount > 2500 -> div(amount * 22, 1000)
      rem(amount, 5) == 0 -> 84
      true -> 8
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 9 and amount > 1694 -> div(amount * 10, 1000)
      rem(amount, 9) == 0 -> 45
      true -> 0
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
      module: 49,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
