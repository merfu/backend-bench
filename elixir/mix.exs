defmodule Bench.MixProject do
  use Mix.Project

  def project do
    [app: :bench, version: "1.0.0", elixir: "~> 1.20", deps: deps()]
  end

  def application do
    [extra_applications: [:logger], mod: {Bench.Application, []}]
  end

  defp deps do
    [{:bandit, "~> 1.0"}, {:plug, "~> 1.0"}, {:finch, "~> 0.20"}]
  end
end
