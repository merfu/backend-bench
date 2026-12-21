package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M23:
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
    if qty >= 9 && amount > 1788 then
      amount * 24 / 1000
    else if amount % 9 == 0 then
      86
    else
      1

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 2440 then
      amount * 9 / 1000
    else if amount % 8 == 0 then
      30
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 8578 then
      amount * 18 / 1000
    else if amount % 2 == 0 then
      62
    else
      7

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 8550 then
      amount * 8 / 1000
    else if amount % 9 == 0 then
      22
    else
      8

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3127 then
      amount * 27 / 1000
    else if amount % 7 == 0 then
      60
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5363 then
      amount * 27 / 1000
    else if amount % 9 == 0 then
      48
    else
      6

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1735 then
      amount * 6 / 1000
    else if amount % 12 == 0 then
      47
    else
      0

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 1251 then
      amount * 22 / 1000
    else if amount % 13 == 0 then
      43
    else
      1

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 8432 then
      amount * 16 / 1000
    else if amount % 4 == 0 then
      5
    else
      3

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 2579 then
      amount * 11 / 1000
    else if amount % 3 == 0 then
      85
    else
      5

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8274 then
      amount * 25 / 1000
    else if amount % 10 == 0 then
      71
    else
      3

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7630 then
      amount * 11 / 1000
    else if amount % 8 == 0 then
      33
    else
      8

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 5237 then
      amount * 10 / 1000
    else if amount % 7 == 0 then
      64
    else
      6

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8753 then
      amount * 9 / 1000
    else if amount % 10 == 0 then
      45
    else
      3

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 2432 then
      amount * 11 / 1000
    else if amount % 5 == 0 then
      41
    else
      4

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
    Quote(23, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m23" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
