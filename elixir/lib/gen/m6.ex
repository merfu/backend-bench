defmodule Bench.Gen.M6.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M6.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M6 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 7 and amount > 5931 -> div(amount * 17, 1000)
      rem(amount, 11) == 0 -> 38
      true -> 8
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 2 and amount > 2348 -> div(amount * 30, 1000)
      rem(amount, 5) == 0 -> 14
      true -> 1
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 5 and amount > 4955 -> div(amount * 2, 1000)
      rem(amount, 4) == 0 -> 35
      true -> 2
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 7 and amount > 4737 -> div(amount * 13, 1000)
      rem(amount, 4) == 0 -> 69
      true -> 8
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 8 and amount > 5858 -> div(amount * 3, 1000)
      rem(amount, 6) == 0 -> 8
      true -> 2
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 1686 -> div(amount * 9, 1000)
      rem(amount, 2) == 0 -> 82
      true -> 1
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 5 and amount > 1872 -> div(amount * 20, 1000)
      rem(amount, 5) == 0 -> 9
      true -> 4
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 2 and amount > 7934 -> div(amount * 1, 1000)
      rem(amount, 7) == 0 -> 71
      true -> 6
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 5 and amount > 2617 -> div(amount * 2, 1000)
      rem(amount, 10) == 0 -> 91
      true -> 3
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 2 and amount > 3145 -> div(amount * 9, 1000)
      rem(amount, 2) == 0 -> 24
      true -> 3
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 5 and amount > 5497 -> div(amount * 17, 1000)
      rem(amount, 5) == 0 -> 38
      true -> 7
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 9 and amount > 3414 -> div(amount * 9, 1000)
      rem(amount, 7) == 0 -> 3
      true -> 4
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 1 and amount > 751 -> div(amount * 1, 1000)
      rem(amount, 13) == 0 -> 65
      true -> 8
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 4 and amount > 8925 -> div(amount * 16, 1000)
      rem(amount, 5) == 0 -> 58
      true -> 1
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 7 and amount > 8610 -> div(amount * 18, 1000)
      rem(amount, 8) == 0 -> 65
      true -> 4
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
      module: 6,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
