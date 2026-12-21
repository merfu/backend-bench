package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M25:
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
    if qty >= 1 && amount > 5012 then
      amount * 24 / 1000
    else if amount % 11 == 0 then
      32
    else
      7

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 1321 then
      amount * 12 / 1000
    else if amount % 13 == 0 then
      92
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 5302 then
      amount * 21 / 1000
    else if amount % 10 == 0 then
      91
    else
      7

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 4662 then
      amount * 30 / 1000
    else if amount % 2 == 0 then
      92
    else
      0

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 1492 then
      amount * 1 / 1000
    else if amount % 12 == 0 then
      88
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 6872 then
      amount * 10 / 1000
    else if amount % 6 == 0 then
      94
    else
      9

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 8468 then
      amount * 20 / 1000
    else if amount % 2 == 0 then
      41
    else
      5

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 8197 then
      amount * 22 / 1000
    else if amount % 4 == 0 then
      19
    else
      1

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 3187 then
      amount * 21 / 1000
    else if amount % 8 == 0 then
      62
    else
      6

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 4956 then
      amount * 26 / 1000
    else if amount % 11 == 0 then
      43
    else
      4

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 1493 then
      amount * 20 / 1000
    else if amount % 12 == 0 then
      91
    else
      9

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 753 then
      amount * 27 / 1000
    else if amount % 4 == 0 then
      77
    else
      4

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 4532 then
      amount * 13 / 1000
    else if amount % 8 == 0 then
      88
    else
      6

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 7893 then
      amount * 10 / 1000
    else if amount % 13 == 0 then
      1
    else
      5

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4891 then
      amount * 14 / 1000
    else if amount % 4 == 0 then
      76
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
    Quote(25, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m25" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
