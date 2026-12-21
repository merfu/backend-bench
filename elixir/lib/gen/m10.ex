defmodule Bench.Gen.M10.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M10.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M10 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 7 and amount > 4410 -> div(amount * 10, 1000)
      rem(amount, 9) == 0 -> 72
      true -> 6
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 2 and amount > 3241 -> div(amount * 21, 1000)
      rem(amount, 4) == 0 -> 10
      true -> 3
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 9 and amount > 8644 -> div(amount * 18, 1000)
      rem(amount, 5) == 0 -> 58
      true -> 5
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 8 and amount > 7502 -> div(amount * 5, 1000)
      rem(amount, 10) == 0 -> 25
      true -> 3
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 2 and amount > 3362 -> div(amount * 11, 1000)
      rem(amount, 10) == 0 -> 12
      true -> 5
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 4 and amount > 6534 -> div(amount * 9, 1000)
      rem(amount, 11) == 0 -> 26
      true -> 0
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 7 and amount > 6772 -> div(amount * 14, 1000)
      rem(amount, 13) == 0 -> 68
      true -> 3
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 7 and amount > 4927 -> div(amount * 11, 1000)
      rem(amount, 2) == 0 -> 64
      true -> 4
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 6 and amount > 2562 -> div(amount * 22, 1000)
      rem(amount, 10) == 0 -> 68
      true -> 3
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 2 and amount > 4940 -> div(amount * 29, 1000)
      rem(amount, 5) == 0 -> 50
      true -> 6
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 8 and amount > 7575 -> div(amount * 10, 1000)
      rem(amount, 2) == 0 -> 17
      true -> 0
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 7 and amount > 8254 -> div(amount * 19, 1000)
      rem(amount, 9) == 0 -> 1
      true -> 1
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 7 and amount > 8170 -> div(amount * 15, 1000)
      rem(amount, 5) == 0 -> 14
      true -> 3
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 3 and amount > 2991 -> div(amount * 17, 1000)
      rem(amount, 12) == 0 -> 14
      true -> 7
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 2 and amount > 1147 -> div(amount * 1, 1000)
      rem(amount, 4) == 0 -> 30
      true -> 9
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
      module: 10,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
