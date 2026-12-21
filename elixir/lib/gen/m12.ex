defmodule Bench.Gen.M12.Item do
  defstruct [:sku, :qty, :price_cents]
end

defmodule Bench.Gen.M12.Quote do
  @derive JSON.Encoder
  defstruct [:module, :customer, :items, :subtotal_cents, :discount_cents, :tax_cents, :total_cents]
end

defmodule Bench.Gen.M12 do
  alias __MODULE__.Item
  alias __MODULE__.Quote

  defp rule1(amount, qty) do
    cond do
      qty >= 2 and amount > 1800 -> div(amount * 30, 1000)
      rem(amount, 4) == 0 -> 43
      true -> 3
    end
  end

  defp rule2(amount, qty) do
    cond do
      qty >= 3 and amount > 8161 -> div(amount * 2, 1000)
      rem(amount, 6) == 0 -> 86
      true -> 6
    end
  end

  defp rule3(amount, qty) do
    cond do
      qty >= 6 and amount > 5934 -> div(amount * 15, 1000)
      rem(amount, 4) == 0 -> 14
      true -> 0
    end
  end

  defp rule4(amount, qty) do
    cond do
      qty >= 2 and amount > 5084 -> div(amount * 3, 1000)
      rem(amount, 7) == 0 -> 54
      true -> 1
    end
  end

  defp rule5(amount, qty) do
    cond do
      qty >= 9 and amount > 3898 -> div(amount * 13, 1000)
      rem(amount, 7) == 0 -> 99
      true -> 4
    end
  end

  defp rule6(amount, qty) do
    cond do
      qty >= 7 and amount > 1937 -> div(amount * 2, 1000)
      rem(amount, 13) == 0 -> 61
      true -> 3
    end
  end

  defp rule7(amount, qty) do
    cond do
      qty >= 6 and amount > 7812 -> div(amount * 7, 1000)
      rem(amount, 7) == 0 -> 47
      true -> 7
    end
  end

  defp rule8(amount, qty) do
    cond do
      qty >= 1 and amount > 7230 -> div(amount * 8, 1000)
      rem(amount, 12) == 0 -> 99
      true -> 6
    end
  end

  defp rule9(amount, qty) do
    cond do
      qty >= 1 and amount > 6653 -> div(amount * 2, 1000)
      rem(amount, 9) == 0 -> 9
      true -> 0
    end
  end

  defp rule10(amount, qty) do
    cond do
      qty >= 5 and amount > 3693 -> div(amount * 24, 1000)
      rem(amount, 3) == 0 -> 78
      true -> 5
    end
  end

  defp rule11(amount, qty) do
    cond do
      qty >= 6 and amount > 4961 -> div(amount * 11, 1000)
      rem(amount, 11) == 0 -> 6
      true -> 4
    end
  end

  defp rule12(amount, qty) do
    cond do
      qty >= 6 and amount > 5015 -> div(amount * 10, 1000)
      rem(amount, 2) == 0 -> 93
      true -> 9
    end
  end

  defp rule13(amount, qty) do
    cond do
      qty >= 2 and amount > 897 -> div(amount * 27, 1000)
      rem(amount, 5) == 0 -> 14
      true -> 7
    end
  end

  defp rule14(amount, qty) do
    cond do
      qty >= 8 and amount > 6832 -> div(amount * 26, 1000)
      rem(amount, 6) == 0 -> 56
      true -> 7
    end
  end

  defp rule15(amount, qty) do
    cond do
      qty >= 3 and amount > 8635 -> div(amount * 6, 1000)
      rem(amount, 2) == 0 -> 95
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
      module: 12,
      customer: customer,
      items: length(items),
      subtotal_cents: sub,
      discount_cents: discount,
      tax_cents: tax,
      total_cents: sub - discount + tax
    }
  end
end
