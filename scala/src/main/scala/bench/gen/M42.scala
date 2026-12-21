package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M42:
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
    if qty >= 3 && amount > 5484 then
      amount * 19 / 1000
    else if amount % 7 == 0 then
      60
    else
      5

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1609 then
      amount * 27 / 1000
    else if amount % 9 == 0 then
      41
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4719 then
      amount * 18 / 1000
    else if amount % 2 == 0 then
      98
    else
      2

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4381 then
      amount * 23 / 1000
    else if amount % 2 == 0 then
      28
    else
      0

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 7838 then
      amount * 7 / 1000
    else if amount % 11 == 0 then
      37
    else
      8

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 3722 then
      amount * 8 / 1000
    else if amount % 13 == 0 then
      8
    else
      2

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 1799 then
      amount * 3 / 1000
    else if amount % 11 == 0 then
      44
    else
      2

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3583 then
      amount * 9 / 1000
    else if amount % 10 == 0 then
      83
    else
      0

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 951 then
      amount * 7 / 1000
    else if amount % 7 == 0 then
      42
    else
      0

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 7140 then
      amount * 20 / 1000
    else if amount % 12 == 0 then
      44
    else
      2

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 7287 then
      amount * 26 / 1000
    else if amount % 2 == 0 then
      12
    else
      9

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8599 then
      amount * 20 / 1000
    else if amount % 8 == 0 then
      33
    else
      7

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 921 then
      amount * 30 / 1000
    else if amount % 7 == 0 then
      73
    else
      5

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 7301 then
      amount * 20 / 1000
    else if amount % 13 == 0 then
      93
    else
      5

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 2031 then
      amount * 1 / 1000
    else if amount % 4 == 0 then
      27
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
    Quote(42, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m42" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
