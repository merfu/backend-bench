package bench

import bench.gen.moduleRoutes
import cats.effect.{IO, IOApp}
import cats.syntax.all.*
import com.comcast.ip4s.{Port, host, port}
import io.circe.Codec
import org.http4s.{HttpRoutes, Uri}
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.client.Client
import org.http4s.dsl.io.*
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.ember.server.EmberServerBuilder

final case class Order(customer: String, category: String, status: String, amount_cents: Long) derives Codec.AsObject
final case class Page(orders: List[Order]) derives Codec.AsObject
final case class Customer(customer: String, total_cents: Long) derives Codec.AsObject
final case class Report(
    orders: Int,
    total_cents: Long,
    by_category: Map[String, Long],
    by_status: Map[String, Int],
    top_customers: List[Customer],
    p95_amount_cents: Long
) derives Codec.AsObject

def analyze(pages: List[Page]): Report =
  val orders = pages.flatMap(_.orders)
  val amounts = orders.map(_.amount_cents).toArray
  java.util.Arrays.sort(amounts)
  val n = amounts.length
  val byCategory = orders.groupMapReduce(_.category)(_.amount_cents)(_ + _)
  val byStatus = orders.groupMapReduce(_.status)(_ => 1)(_ + _)
  val top = orders
    .groupMapReduce(_.customer)(_.amount_cents)(_ + _)
    .toList
    .map((c, t) => Customer(c, t))
    .sortBy(c => (-c.total_cents, c.customer))
    .take(5)
  Report(n, amounts.sum, byCategory, byStatus, top, if n > 0 then amounts((n * 95 + 99) / 100 - 1) else 0)

object Main extends IOApp.Simple:
  private val upstream = sys.env.getOrElse("UPSTREAM_URL", "http://localhost:9000")

  private def routes(client: Client[IO]): HttpRoutes[IO] = HttpRoutes.of[IO] {
    case GET -> Root / "health" => Ok("ok")
    case GET -> Root / "report" =>
      (1 to 10).toList
        .parTraverse(p => client.expect[Page](Uri.unsafeFromString(s"$upstream/orders?page=$p")))
        .flatMap(pages => Ok(analyze(pages)))
  }

  def run: IO[Unit] =
    EmberClientBuilder.default[IO].withMaxTotal(400).withMaxPerKey(_ => 400).build.use { client =>
      EmberServerBuilder
        .default[IO]
        .withHost(host"0.0.0.0")
        .withPort(sys.env.get("PORT").flatMap(Port.fromString).getOrElse(port"8080"))
        .withHttpApp((routes(client) <+> moduleRoutes).orNotFound)
        .build
        .useForever
    }
