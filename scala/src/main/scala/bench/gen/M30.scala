package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M30:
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
    if qty >= 8 && amount > 8704 then
      amount * 25 / 1000
    else if amount % 6 == 0 then
      15
    else
      1

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 7146 then
      amount * 29 / 1000
    else if amount % 4 == 0 then
      70
    else
      9

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4219 then
      amount * 5 / 1000
    else if amount % 12 == 0 then
      74
    else
      7

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 3192 then
      amount * 27 / 1000
    else if amount % 2 == 0 then
      82
    else
      6

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1093 then
      amount * 13 / 1000
    else if amount % 2 == 0 then
      47
    else
      5

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 4438 then
      amount * 27 / 1000
    else if amount % 7 == 0 then
      92
    else
      6

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 7063 then
      amount * 28 / 1000
    else if amount % 10 == 0 then
      7
    else
      5

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 2902 then
      amount * 22 / 1000
    else if amount % 7 == 0 then
      32
    else
      6

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6470 then
      amount * 4 / 1000
    else if amount % 10 == 0 then
      24
    else
      1

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 7594 then
      amount * 7 / 1000
    else if amount % 10 == 0 then
      86
    else
      0

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 2784 then
      amount * 14 / 1000
    else if amount % 8 == 0 then
      59
    else
      0

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 1063 then
      amount * 28 / 1000
    else if amount % 12 == 0 then
      80
    else
      4

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 1086 then
      amount * 20 / 1000
    else if amount % 3 == 0 then
      33
    else
      1

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 723 then
      amount * 14 / 1000
    else if amount % 5 == 0 then
      6
    else
      4

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 5503 then
      amount * 12 / 1000
    else if amount % 12 == 0 then
      22
    else
      1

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
    Quote(30, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m30" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
