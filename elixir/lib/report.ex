defmodule Bench.Report do
  def analyze(pages) do
    orders = Enum.concat(pages)
    amounts = orders |> Enum.map(& &1["amount_cents"]) |> Enum.sort()
    n = length(amounts)

    top =
      orders
      |> sum_by("customer")
      |> Enum.sort_by(fn {customer, total} -> {-total, customer} end)
      |> Enum.take(5)
      |> Enum.map(fn {customer, total} -> %{customer: customer, total_cents: total} end)

    %{
      orders: n,
      total_cents: Enum.sum(amounts),
      by_category: sum_by(orders, "category"),
      by_status: Enum.frequencies_by(orders, & &1["status"]),
      top_customers: top,
      p95_amount_cents: if(n > 0, do: Enum.at(amounts, div(n * 95 + 99, 100) - 1), else: 0)
    }
  end

  defp sum_by(orders, key) do
    Enum.reduce(orders, %{}, fn o, acc ->
      Map.update(acc, o[key], o["amount_cents"], &(&1 + o["amount_cents"]))
    end)
  end
end
