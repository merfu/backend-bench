package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M31:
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
    if qty >= 1 && amount > 8917 then
      amount * 29 / 1000
    else if amount % 6 == 0 then
      11
    else
      7

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 2931 then
      amount * 15 / 1000
    else if amount % 3 == 0 then
      66
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7160 then
      amount * 19 / 1000
    else if amount % 6 == 0 then
      36
    else
      3

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 5204 then
      amount * 27 / 1000
    else if amount % 9 == 0 then
      79
    else
      9

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 6834 then
      amount * 7 / 1000
    else if amount % 10 == 0 then
      91
    else
      5

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5475 then
      amount * 20 / 1000
    else if amount % 9 == 0 then
      61
    else
      4

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 4469 then
      amount * 11 / 1000
    else if amount % 5 == 0 then
      25
    else
      8

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 6777 then
      amount * 19 / 1000
    else if amount % 8 == 0 then
      2
    else
      5

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 4408 then
      amount * 11 / 1000
    else if amount % 10 == 0 then
      42
    else
      7

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 5166 then
      amount * 29 / 1000
    else if amount % 5 == 0 then
      38
    else
      0

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3097 then
      amount * 18 / 1000
    else if amount % 3 == 0 then
      78
    else
      5

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 1516 then
      amount * 17 / 1000
    else if amount % 8 == 0 then
      57
    else
      5

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 4189 then
      amount * 22 / 1000
    else if amount % 13 == 0 then
      20
    else
      6

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 6274 then
      amount * 5 / 1000
    else if amount % 12 == 0 then
      26
    else
      9

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 8983 then
      amount * 4 / 1000
    else if amount % 13 == 0 then
      96
    else
      7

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
    Quote(31, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m31" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
