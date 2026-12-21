defmodule Bench.Gen.M16.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M16.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M16 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 1 and amount > 1587 -> div(amount * 20, 1000)
      rem(amount, 13) == 0 -> 89
      true -> 1
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 4 and amount > 2656 -> div(amount * 29, 1000)
      rem(amount, 9) == 0 -> 37
      true -> 2
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 4 and amount > 1573 -> div(amount * 27, 1000)
      rem(amount, 7) == 0 -> 79
      true -> 4
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 3 and amount > 5805 -> div(amount * 29, 1000)
      rem(amount, 11) == 0 -> 36
      true -> 7
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 3 and amount > 4664 -> div(amount * 17, 1000)
      rem(amount, 9) == 0 -> 27
      true -> 9
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 5 and amount > 8790 -> div(amount * 8, 1000)
      rem(amount, 7) == 0 -> 48
      true -> 0
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 4 and amount > 3483 -> div(amount * 13, 1000)
      rem(amount, 4) == 0 -> 82
      true -> 4
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 6 and amount > 6674 -> div(amount * 6, 1000)
      rem(amount, 6) == 0 -> 15
      true -> 8
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 1 and amount > 6394 -> div(amount * 28, 1000)
      rem(amount, 9) == 0 -> 72
      true -> 8
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 2 and amount > 4629 -> div(amount * 18, 1000)
      rem(amount, 12) == 0 -> 51
      true -> 5
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 5 and amount > 6656 -> div(amount * 12, 1000)
      rem(amount, 11) == 0 -> 19
      true -> 5
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 1833 -> div(amount * 15, 1000)
      rem(amount, 5) == 0 -> 23
      true -> 9
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 1 and amount > 5355 -> div(amount * 27, 1000)
      rem(amount, 10) == 0 -> 33
      true -> 4
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 6 and amount > 529 -> div(amount * 24, 1000)
      rem(amount, 2) == 0 -> 29
      true -> 2
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 5 and amount > 7581 -> div(amount * 14, 1000)
      rem(amount, 10) == 0 -> 47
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
      module: 16,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
