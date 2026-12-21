package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M6:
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
    if qty >= 7 && amount > 5931 then
      amount * 17 / 1000
    else if amount % 11 == 0 then
      38
    else
      8

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 2348 then
      amount * 30 / 1000
    else if amount % 5 == 0 then
      14
    else
      1

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 4955 then
      amount * 2 / 1000
    else if amount % 4 == 0 then
      35
    else
      2

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 4737 then
      amount * 13 / 1000
    else if amount % 4 == 0 then
      69
    else
      8

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5858 then
      amount * 3 / 1000
    else if amount % 6 == 0 then
      8
    else
      2

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1686 then
      amount * 9 / 1000
    else if amount % 2 == 0 then
      82
    else
      1

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 1872 then
      amount * 20 / 1000
    else if amount % 5 == 0 then
      9
    else
      4

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 7934 then
      amount * 1 / 1000
    else if amount % 7 == 0 then
      71
    else
      6

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 2617 then
      amount * 2 / 1000
    else if amount % 10 == 0 then
      91
    else
      3

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 3145 then
      amount * 9 / 1000
    else if amount % 2 == 0 then
      24
    else
      3

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 5497 then
      amount * 17 / 1000
    else if amount % 5 == 0 then
      38
    else
      7

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 3414 then
      amount * 9 / 1000
    else if amount % 7 == 0 then
      3
    else
      4

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 751 then
      amount * 1 / 1000
    else if amount % 13 == 0 then
      65
    else
      8

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 8925 then
      amount * 16 / 1000
    else if amount % 5 == 0 then
      58
    else
      1

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 8610 then
      amount * 18 / 1000
    else if amount % 8 == 0 then
      65
    else
      4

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
    Quote(6, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m6" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
