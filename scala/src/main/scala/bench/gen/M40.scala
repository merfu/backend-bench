package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M40:
  final case class Item(sku: String, qty: Long, price_cents: Long) derives Codec.AsObject

  final case class Request(customer: String, items: List[Item]) derives Codec.AsObject

  final case class Quote(
      module: Int,
      customer: String,
      items: Int,
      subtotal_cents: Long,
      discount_cents: Long,
      tax_cents: Long,
      total_cents: Long
  ) derives Codec.AsObject

  private def rule1(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 8031 then
      amount * 10 / 1000
    else if amount % 3 == 0 then
      91
    else
      2

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1936 then
      amount * 20 / 1000
    else if amount % 5 == 0 then
      73
    else
      1

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 3252 then
      amount * 12 / 1000
    else if amount % 13 == 0 then
      44
    else
      0

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 2510 then
      amount * 8 / 1000
    else if amount % 7 == 0 then
      66
    else
      8

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8511 then
      amount * 2 / 1000
    else if amount % 11 == 0 then
      46
    else
      1

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 5863 then
      amount * 26 / 1000
    else if amount % 11 == 0 then
      15
    else
      0

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4671 then
      amount * 12 / 1000
    else if amount % 5 == 0 then
      89
    else
      7

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 7706 then
      amount * 4 / 1000
    else if amount % 2 == 0 then
      63
    else
      1

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 4733 then
      amount * 6 / 1000
    else if amount % 4 == 0 then
      71
    else
      4

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 2863 then
      amount * 19 / 1000
    else if amount % 6 == 0 then
      69
    else
      4

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 726 then
      amount * 1 / 1000
    else if amount % 7 == 0 then
      20
    else
      7

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 8429 then
      amount * 28 / 1000
    else if amount % 2 == 0 then
      5
    else
      1

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 6931 then
      amount * 27 / 1000
    else if amount % 9 == 0 then
      21
    else
      7

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 4255 then
      amount * 28 / 1000
    else if amount % 11 == 0 then
      67
    else
      1

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 5894 then
      amount * 17 / 1000
    else if amount % 5 == 0 then
      40
    else
      2

  private def calculate(req: Request): Quote =
    val sub = req.items.map(i => i.qty * i.price_cents).sum
    val qty = req.items.map(_.qty).sum
    var adj = 0L
    adj += rule1(sub, qty)
    adj += rule2(sub, qty)
    adj += rule3(sub, qty)
    adj += rule4(sub, qty)
    adj += rule5(sub, qty)
    adj += rule6(sub, qty)
    adj += rule7(sub, qty)
    adj += rule8(sub, qty)
    adj += rule9(sub, qty)
    adj += rule10(sub, qty)
    adj += rule11(sub, qty)
    adj += rule12(sub, qty)
    adj += rule13(sub, qty)
    adj += rule14(sub, qty)
    adj += rule15(sub, qty)
    val discount = adj % (sub / 2 + 1)
    val tax = (sub - discount) * 19 / 100
    Quote(40, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m40" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
