package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M21:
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
    if qty >= 7 && amount > 4244 then
      amount * 22 / 1000
    else if amount % 13 == 0 then
      84
    else
      9

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 3473 then
      amount * 21 / 1000
    else if amount % 3 == 0 then
      59
    else
      6

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 4756 then
      amount * 21 / 1000
    else if amount % 13 == 0 then
      13
    else
      6

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 7055 then
      amount * 23 / 1000
    else if amount % 13 == 0 then
      81
    else
      2

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7439 then
      amount * 16 / 1000
    else if amount % 9 == 0 then
      3
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 8991 then
      amount * 22 / 1000
    else if amount % 12 == 0 then
      24
    else
      5

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6868 then
      amount * 27 / 1000
    else if amount % 9 == 0 then
      14
    else
      0

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4069 then
      amount * 6 / 1000
    else if amount % 13 == 0 then
      26
    else
      8

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 2156 then
      amount * 28 / 1000
    else if amount % 11 == 0 then
      59
    else
      8

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 8294 then
      amount * 17 / 1000
    else if amount % 2 == 0 then
      82
    else
      5

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 6117 then
      amount * 14 / 1000
    else if amount % 13 == 0 then
      59
    else
      3

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 6930 then
      amount * 17 / 1000
    else if amount % 3 == 0 then
      94
    else
      9

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 1427 then
      amount * 9 / 1000
    else if amount % 6 == 0 then
      49
    else
      6

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 718 then
      amount * 3 / 1000
    else if amount % 8 == 0 then
      54
    else
      5

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 2290 then
      amount * 8 / 1000
    else if amount % 6 == 0 then
      95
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
    Quote(21, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m21" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
