package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M14:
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
    if qty >= 5 && amount > 603 then
      amount * 4 / 1000
    else if amount % 12 == 0 then
      77
    else
      9

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 4065 then
      amount * 2 / 1000
    else if amount % 7 == 0 then
      44
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3841 then
      amount * 9 / 1000
    else if amount % 2 == 0 then
      77
    else
      3

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 5861 then
      amount * 14 / 1000
    else if amount % 12 == 0 then
      48
    else
      2

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 1776 then
      amount * 7 / 1000
    else if amount % 2 == 0 then
      64
    else
      8

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 1536 then
      amount * 14 / 1000
    else if amount % 3 == 0 then
      51
    else
      8

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 1993 then
      amount * 21 / 1000
    else if amount % 4 == 0 then
      51
    else
      4

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 5141 then
      amount * 22 / 1000
    else if amount % 6 == 0 then
      54
    else
      0

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 6352 then
      amount * 14 / 1000
    else if amount % 8 == 0 then
      3
    else
      5

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 6901 then
      amount * 24 / 1000
    else if amount % 8 == 0 then
      27
    else
      0

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 3065 then
      amount * 14 / 1000
    else if amount % 3 == 0 then
      12
    else
      6

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8051 then
      amount * 25 / 1000
    else if amount % 4 == 0 then
      17
    else
      0

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 2834 then
      amount * 21 / 1000
    else if amount % 8 == 0 then
      12
    else
      9

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 8765 then
      amount * 6 / 1000
    else if amount % 4 == 0 then
      45
    else
      4

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 3314 then
      amount * 30 / 1000
    else if amount % 3 == 0 then
      14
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
    Quote(14, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m14" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
