package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M5:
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
    if qty >= 9 && amount > 1511 then
      amount * 11 / 1000
    else if amount % 12 == 0 then
      67
    else
      8

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 8405 then
      amount * 26 / 1000
    else if amount % 3 == 0 then
      72
    else
      0

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 3634 then
      amount * 9 / 1000
    else if amount % 2 == 0 then
      99
    else
      1

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 7908 then
      amount * 18 / 1000
    else if amount % 2 == 0 then
      98
    else
      1

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5834 then
      amount * 20 / 1000
    else if amount % 10 == 0 then
      78
    else
      8

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 5041 then
      amount * 15 / 1000
    else if amount % 10 == 0 then
      69
    else
      7

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 4557 then
      amount * 23 / 1000
    else if amount % 10 == 0 then
      34
    else
      8

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 7832 then
      amount * 5 / 1000
    else if amount % 8 == 0 then
      16
    else
      6

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 5677 then
      amount * 3 / 1000
    else if amount % 12 == 0 then
      31
    else
      6

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 3984 then
      amount * 22 / 1000
    else if amount % 6 == 0 then
      16
    else
      2

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 2842 then
      amount * 9 / 1000
    else if amount % 4 == 0 then
      60
    else
      3

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 7025 then
      amount * 29 / 1000
    else if amount % 9 == 0 then
      21
    else
      3

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 7570 then
      amount * 17 / 1000
    else if amount % 8 == 0 then
      44
    else
      6

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 6342 then
      amount * 11 / 1000
    else if amount % 3 == 0 then
      93
    else
      5

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6037 then
      amount * 18 / 1000
    else if amount % 9 == 0 then
      57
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
    Quote(5, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m5" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
