package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M37:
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
    if qty >= 6 && amount > 7244 then
      amount * 3 / 1000
    else if amount % 5 == 0 then
      82
    else
      4

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 2737 then
      amount * 22 / 1000
    else if amount % 13 == 0 then
      63
    else
      7

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4460 then
      amount * 1 / 1000
    else if amount % 10 == 0 then
      89
    else
      7

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 6258 then
      amount * 23 / 1000
    else if amount % 6 == 0 then
      18
    else
      2

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5965 then
      amount * 21 / 1000
    else if amount % 3 == 0 then
      71
    else
      6

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 3036 then
      amount * 20 / 1000
    else if amount % 9 == 0 then
      99
    else
      6

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 2375 then
      amount * 23 / 1000
    else if amount % 6 == 0 then
      2
    else
      5

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 3882 then
      amount * 2 / 1000
    else if amount % 2 == 0 then
      36
    else
      4

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 2311 then
      amount * 23 / 1000
    else if amount % 6 == 0 then
      58
    else
      1

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 5816 then
      amount * 15 / 1000
    else if amount % 9 == 0 then
      73
    else
      5

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 3254 then
      amount * 18 / 1000
    else if amount % 3 == 0 then
      6
    else
      0

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 8454 then
      amount * 3 / 1000
    else if amount % 13 == 0 then
      92
    else
      5

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 2282 then
      amount * 21 / 1000
    else if amount % 9 == 0 then
      56
    else
      7

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5772 then
      amount * 1 / 1000
    else if amount % 7 == 0 then
      12
    else
      4

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4530 then
      amount * 3 / 1000
    else if amount % 4 == 0 then
      96
    else
      0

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
    Quote(37, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m37" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
