package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M16:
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
    if qty >= 1 && amount > 1587 then
      amount * 20 / 1000
    else if amount % 13 == 0 then
      89
    else
      1

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 2656 then
      amount * 29 / 1000
    else if amount % 9 == 0 then
      37
    else
      2

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 1573 then
      amount * 27 / 1000
    else if amount % 7 == 0 then
      79
    else
      4

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 5805 then
      amount * 29 / 1000
    else if amount % 11 == 0 then
      36
    else
      7

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 4664 then
      amount * 17 / 1000
    else if amount % 9 == 0 then
      27
    else
      9

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 8790 then
      amount * 8 / 1000
    else if amount % 7 == 0 then
      48
    else
      0

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 3483 then
      amount * 13 / 1000
    else if amount % 4 == 0 then
      82
    else
      4

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 6674 then
      amount * 6 / 1000
    else if amount % 6 == 0 then
      15
    else
      8

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 6394 then
      amount * 28 / 1000
    else if amount % 9 == 0 then
      72
    else
      8

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 4629 then
      amount * 18 / 1000
    else if amount % 12 == 0 then
      51
    else
      5

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 6656 then
      amount * 12 / 1000
    else if amount % 11 == 0 then
      19
    else
      5

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 1833 then
      amount * 15 / 1000
    else if amount % 5 == 0 then
      23
    else
      9

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 5355 then
      amount * 27 / 1000
    else if amount % 10 == 0 then
      33
    else
      4

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 6 && amount > 529 then
      amount * 24 / 1000
    else if amount % 2 == 0 then
      29
    else
      2

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7581 then
      amount * 14 / 1000
    else if amount % 10 == 0 then
      47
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
    Quote(16, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m16" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
