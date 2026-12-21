defmodule Bench.Application do
  use Application

  @impl true
  def start(_type, _args) do
    port = String.to_integer(System.get_env("PORT", "8080"))

    children = [
      {Finch, name: Bench.Finch, pools: %{default: [size: 100, count: 4]}},
      {Bandit, plug: Bench.Router, port: port}
    ]

    Supervisor.start_link(children, strategy: :one_for_one)
  end
end
