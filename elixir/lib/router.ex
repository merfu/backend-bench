defmodule Bench.Router do
  use Plug.Router

  plug :match
  plug :dispatch

  @modules Bench.Gen.Routes.modules()

  get "/health" do
    send_resp(conn, 200, "ok")
  end

  get "/report" do
    upstream = System.get_env("UPSTREAM_URL", "http://localhost:9000")

    pages =
      1..10
      |> Task.async_stream(&fetch(upstream, &1), max_concurrency: 10, timeout: 30_000)
      |> Enum.map(fn {:ok, orders} -> orders end)

    json(conn, Bench.Report.analyze(pages))
  end

  post "/:module/quote" do
    case Map.fetch(@modules, module) do
      {:ok, mod} ->
        {:ok, body, conn} = read_body(conn)
        json(conn, mod.calculate(JSON.decode!(body)))

      :error ->
        send_resp(conn, 404, "not found")
    end
  end

  match _ do
    send_resp(conn, 404, "not found")
  end

  defp fetch(upstream, page) do
    {:ok, %{status: 200, body: body}} =
      Finch.build(:get, "#{upstream}/orders?page=#{page}") |> Finch.request(Bench.Finch)

    JSON.decode!(body)["orders"]
  end

  defp json(conn, data) do
    conn
    |> put_resp_content_type("application/json")
    |> send_resp(200, JSON.encode_to_iodata!(data))
  end
end
