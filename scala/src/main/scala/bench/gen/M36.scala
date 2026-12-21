package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M36:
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
    if qty >= 4 && amount > 7062 then
      amount * 12 / 1000
    else if amount % 12 == 0 then
      13
    else
      2

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 2387 then
      amount * 9 / 1000
    else if amount % 11 == 0 then
      94
    else
      3

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 7129 then
      amount * 2 / 1000
    else if amount % 11 == 0 then
      21
    else
      6

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5465 then
      amount * 5 / 1000
    else if amount % 8 == 0 then
      95
    else
      0

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 5594 then
      amount * 21 / 1000
    else if amount % 12 == 0 then
      23
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 8657 then
      amount * 23 / 1000
    else if amount % 10 == 0 then
      33
    else
      6

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 515 then
      amount * 4 / 1000
    else if amount % 12 == 0 then
      37
    else
      0

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 4505 then
      amount * 22 / 1000
    else if amount % 3 == 0 then
      5
    else
      5

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 6163 then
      amount * 24 / 1000
    else if amount % 3 == 0 then
      54
    else
      6

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5106 then
      amount * 17 / 1000
    else if amount % 3 == 0 then
      45
    else
      6

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 6075 then
      amount * 23 / 1000
    else if amount % 10 == 0 then
      95
    else
      7

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 1389 then
      amount * 22 / 1000
    else if amount % 13 == 0 then
      27
    else
      6

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 2591 then
      amount * 16 / 1000
    else if amount % 5 == 0 then
      6
    else
      8

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 3359 then
      amount * 18 / 1000
    else if amount % 4 == 0 then
      82
    else
      3

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 4764 then
      amount * 8 / 1000
    else if amount % 2 == 0 then
      22
    else
      5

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
    Quote(36, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m36" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
