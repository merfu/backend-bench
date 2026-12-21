defmodule Bench.Gen.M46.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M46.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M46 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 5 and amount > 5777 -> div(amount * 3, 1000)
      rem(amount, 12) == 0 -> 70
      true -> 3
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 5 and amount > 4797 -> div(amount * 30, 1000)
      rem(amount, 9) == 0 -> 93
      true -> 5
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 9 and amount > 8308 -> div(amount * 19, 1000)
      rem(amount, 5) == 0 -> 19
      true -> 1
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 9 and amount > 6465 -> div(amount * 17, 1000)
      rem(amount, 5) == 0 -> 68
      true -> 2
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 6 and amount > 4409 -> div(amount * 22, 1000)
      rem(amount, 4) == 0 -> 20
      true -> 7
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 3 and amount > 1208 -> div(amount * 11, 1000)
      rem(amount, 8) == 0 -> 47
      true -> 6
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 2 and amount > 7217 -> div(amount * 5, 1000)
      rem(amount, 13) == 0 -> 33
      true -> 6
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 2 and amount > 6476 -> div(amount * 12, 1000)
      rem(amount, 12) == 0 -> 67
      true -> 8
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 5 and amount > 7918 -> div(amount * 22, 1000)
      rem(amount, 3) == 0 -> 36
      true -> 6
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 5 and amount > 7810 -> div(amount * 23, 1000)
      rem(amount, 3) == 0 -> 58
      true -> 7
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 3 and amount > 8976 -> div(amount * 5, 1000)
      rem(amount, 2) == 0 -> 88
      true -> 2
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 8508 -> div(amount * 17, 1000)
      rem(amount, 12) == 0 -> 31
      true -> 9
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 6 and amount > 6072 -> div(amount * 26, 1000)
      rem(amount, 8) == 0 -> 33
      true -> 0
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 9 and amount > 3790 -> div(amount * 1, 1000)
      rem(amount, 11) == 0 -> 34
      true -> 0
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 3 and amount > 5522 -> div(amount * 23, 1000)
      rem(amount, 10) == 0 -> 36
      true -> 5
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
      module: 46,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
