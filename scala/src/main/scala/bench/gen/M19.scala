package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M19:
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
    if qty >= 4 && amount > 3870 then
      amount * 7 / 1000
    else if amount % 3 == 0 then
      5
    else
      0

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 5208 then
      amount * 16 / 1000
    else if amount % 3 == 0 then
      17
    else
      1

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5324 then
      amount * 11 / 1000
    else if amount % 7 == 0 then
      55
    else
      4

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6249 then
      amount * 9 / 1000
    else if amount % 6 == 0 then
      7
    else
      5

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8753 then
      amount * 16 / 1000
    else if amount % 6 == 0 then
      80
    else
      0

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1011 then
      amount * 14 / 1000
    else if amount % 10 == 0 then
      99
    else
      1

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8183 then
      amount * 23 / 1000
    else if amount % 2 == 0 then
      69
    else
      9

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 1989 then
      amount * 19 / 1000
    else if amount % 6 == 0 then
      22
    else
      6

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3810 then
      amount * 10 / 1000
    else if amount % 2 == 0 then
      1
    else
      5

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 2067 then
      amount * 16 / 1000
    else if amount % 13 == 0 then
      24
    else
      7

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8940 then
      amount * 9 / 1000
    else if amount % 11 == 0 then
      21
    else
      4

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4293 then
      amount * 16 / 1000
    else if amount % 4 == 0 then
      15
    else
      1

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 2213 then
      amount * 21 / 1000
    else if amount % 7 == 0 then
      46
    else
      1

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 6965 then
      amount * 29 / 1000
    else if amount % 13 == 0 then
      12
    else
      6

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6594 then
      amount * 7 / 1000
    else if amount % 6 == 0 then
      34
    else
      6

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
    Quote(19, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m19" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
