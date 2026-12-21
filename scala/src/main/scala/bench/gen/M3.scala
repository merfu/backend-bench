package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M3:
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
    if qty >= 8 && amount > 3159 then
      amount * 4 / 1000
    else if amount % 7 == 0 then
      77
    else
      0

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 503 then
      amount * 19 / 1000
    else if amount % 4 == 0 then
      69
    else
      1

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 917 then
      amount * 3 / 1000
    else if amount % 5 == 0 then
      79
    else
      6

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 4632 then
      amount * 12 / 1000
    else if amount % 11 == 0 then
      47
    else
      7

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 2389 then
      amount * 28 / 1000
    else if amount % 9 == 0 then
      60
    else
      7

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5609 then
      amount * 3 / 1000
    else if amount % 4 == 0 then
      14
    else
      5

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 8341 then
      amount * 27 / 1000
    else if amount % 13 == 0 then
      21
    else
      8

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 3862 then
      amount * 17 / 1000
    else if amount % 7 == 0 then
      19
    else
      8

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 5383 then
      amount * 21 / 1000
    else if amount % 3 == 0 then
      90
    else
      4

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 6508 then
      amount * 30 / 1000
    else if amount % 4 == 0 then
      46
    else
      3

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 8736 then
      amount * 11 / 1000
    else if amount % 12 == 0 then
      29
    else
      9

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4422 then
      amount * 27 / 1000
    else if amount % 8 == 0 then
      95
    else
      3

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 8980 then
      amount * 16 / 1000
    else if amount % 7 == 0 then
      94
    else
      0

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 5077 then
      amount * 16 / 1000
    else if amount % 6 == 0 then
      25
    else
      9

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 7827 then
      amount * 26 / 1000
    else if amount % 13 == 0 then
      45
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
    Quote(3, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m3" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
