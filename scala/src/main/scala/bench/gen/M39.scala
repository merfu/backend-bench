package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M39:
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
    if qty >= 7 && amount > 1834 then
      amount * 26 / 1000
    else if amount % 2 == 0 then
      93
    else
      5

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7399 then
      amount * 12 / 1000
    else if amount % 9 == 0 then
      85
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 6126 then
      amount * 17 / 1000
    else if amount % 12 == 0 then
      4
    else
      3

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 7829 then
      amount * 23 / 1000
    else if amount % 3 == 0 then
      19
    else
      9

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 7321 then
      amount * 12 / 1000
    else if amount % 10 == 0 then
      31
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 6993 then
      amount * 9 / 1000
    else if amount % 3 == 0 then
      30
    else
      2

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 2339 then
      amount * 8 / 1000
    else if amount % 6 == 0 then
      84
    else
      1

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4621 then
      amount * 23 / 1000
    else if amount % 9 == 0 then
      30
    else
      8

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 4211 then
      amount * 18 / 1000
    else if amount % 11 == 0 then
      90
    else
      1

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 1814 then
      amount * 28 / 1000
    else if amount % 8 == 0 then
      87
    else
      1

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 2700 then
      amount * 28 / 1000
    else if amount % 10 == 0 then
      71
    else
      8

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 8940 then
      amount * 4 / 1000
    else if amount % 9 == 0 then
      88
    else
      6

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 3305 then
      amount * 7 / 1000
    else if amount % 11 == 0 then
      61
    else
      1

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 6617 then
      amount * 25 / 1000
    else if amount % 11 == 0 then
      8
    else
      6

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 1273 then
      amount * 12 / 1000
    else if amount % 2 == 0 then
      2
    else
      9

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
    Quote(39, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m39" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
