defmodule Bench.Gen.M26.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M26.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M26 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 5 and amount > 2804 -> div(amount * 26, 1000)
      rem(amount, 11) == 0 -> 19
      true -> 4
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 9 and amount > 8691 -> div(amount * 12, 1000)
      rem(amount, 10) == 0 -> 11
      true -> 8
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 9 and amount > 8442 -> div(amount * 26, 1000)
      rem(amount, 8) == 0 -> 26
      true -> 3
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 5 and amount > 1443 -> div(amount * 22, 1000)
      rem(amount, 8) == 0 -> 60
      true -> 3
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 5 and amount > 653 -> div(amount * 26, 1000)
      rem(amount, 8) == 0 -> 59
      true -> 8
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 2 and amount > 6318 -> div(amount * 25, 1000)
      rem(amount, 3) == 0 -> 30
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 9 and amount > 4752 -> div(amount * 29, 1000)
      rem(amount, 10) == 0 -> 42
      true -> 7
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 9 and amount > 3807 -> div(amount * 7, 1000)
      rem(amount, 5) == 0 -> 25
      true -> 1
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 3 and amount > 5248 -> div(amount * 12, 1000)
      rem(amount, 11) == 0 -> 73
      true -> 5
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 7 and amount > 8974 -> div(amount * 28, 1000)
      rem(amount, 4) == 0 -> 32
      true -> 0
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 8 and amount > 6628 -> div(amount * 28, 1000)
      rem(amount, 3) == 0 -> 48
      true -> 7
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 2 and amount > 3058 -> div(amount * 11, 1000)
      rem(amount, 11) == 0 -> 4
      true -> 5
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 5 and amount > 837 -> div(amount * 4, 1000)
      rem(amount, 2) == 0 -> 27
      true -> 9
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 8 and amount > 3999 -> div(amount * 9, 1000)
      rem(amount, 6) == 0 -> 55
      true -> 1
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 8 and amount > 2644 -> div(amount * 9, 1000)
      rem(amount, 2) == 0 -> 44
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
      module: 26,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
