package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M38:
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
    if qty >= 1 && amount > 6976 then
      amount * 27 / 1000
    else if amount % 4 == 0 then
      38
    else
      5

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 3260 then
      amount * 4 / 1000
    else if amount % 13 == 0 then
      40
    else
      9

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 6715 then
      amount * 6 / 1000
    else if amount % 12 == 0 then
      46
    else
      5

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 6537 then
      amount * 5 / 1000
    else if amount % 10 == 0 then
      48
    else
      4

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 1445 then
      amount * 2 / 1000
    else if amount % 3 == 0 then
      73
    else
      6

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 4046 then
      amount * 16 / 1000
    else if amount % 8 == 0 then
      64
    else
      2

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 1814 then
      amount * 5 / 1000
    else if amount % 13 == 0 then
      30
    else
      2

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 7761 then
      amount * 21 / 1000
    else if amount % 8 == 0 then
      12
    else
      0

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 8354 then
      amount * 7 / 1000
    else if amount % 5 == 0 then
      93
    else
      5

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 1024 then
      amount * 27 / 1000
    else if amount % 11 == 0 then
      66
    else
      6

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 5140 then
      amount * 3 / 1000
    else if amount % 12 == 0 then
      8
    else
      8

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 6048 then
      amount * 3 / 1000
    else if amount % 9 == 0 then
      2
    else
      2

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 6706 then
      amount * 10 / 1000
    else if amount % 2 == 0 then
      57
    else
      9

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 3701 then
      amount * 16 / 1000
    else if amount % 3 == 0 then
      70
    else
      5

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 8044 then
      amount * 14 / 1000
    else if amount % 10 == 0 then
      81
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
    Quote(38, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m38" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
