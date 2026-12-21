package bench.gen

import cats.effect.IO
import io.circe.Codec
import org.http4s.HttpRoutes
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*

object M43:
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
    if qty >= 9 && amount > 1972 then
      amount * 12 / 1000
    else if amount % 7 == 0 then
      55
    else
      5

  private def rule2(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 3013 then
      amount * 22 / 1000
    else if amount % 11 == 0 then
      74
    else
      5

  private def rule3(amount: Long, qty: Long): Long =
    if qty >= 4 && amount > 4724 then
      amount * 27 / 1000
    else if amount % 13 == 0 then
      62
    else
      0

  private def rule4(amount: Long, qty: Long): Long =
    if qty >= 5 && amount > 7924 then
      amount * 18 / 1000
    else if amount % 6 == 0 then
      47
    else
      8

  private def rule5(amount: Long, qty: Long): Long =
    if qty >= 9 && amount > 4988 then
      amount * 5 / 1000
    else if amount % 6 == 0 then
      2
    else
      8

  private def rule6(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 2134 then
      amount * 21 / 1000
    else if amount % 7 == 0 then
      20
    else
      3

  private def rule7(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 1973 then
      amount * 30 / 1000
    else if amount % 2 == 0 then
      80
    else
      2

  private def rule8(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 1485 then
      amount * 18 / 1000
    else if amount % 10 == 0 then
      27
    else
      8

  private def rule9(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 4745 then
      amount * 20 / 1000
    else if amount % 7 == 0 then
      95
    else
      2

  private def rule10(amount: Long, qty: Long): Long =
    if qty >= 3 && amount > 3155 then
      amount * 17 / 1000
    else if amount % 2 == 0 then
      45
    else
      3

  private def rule11(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 8674 then
      amount * 7 / 1000
    else if amount % 12 == 0 then
      45
    else
      6

  private def rule12(amount: Long, qty: Long): Long =
    if qty >= 8 && amount > 3974 then
      amount * 11 / 1000
    else if amount % 2 == 0 then
      14
    else
      0

  private def rule13(amount: Long, qty: Long): Long =
    if qty >= 2 && amount > 7083 then
      amount * 22 / 1000
    else if amount % 7 == 0 then
      8
    else
      3

  private def rule14(amount: Long, qty: Long): Long =
    if qty >= 7 && amount > 7216 then
      amount * 30 / 1000
    else if amount % 8 == 0 then
      85
    else
      3

  private def rule15(amount: Long, qty: Long): Long =
    if qty >= 1 && amount > 4627 then
      amount * 1 / 1000
    else if amount % 6 == 0 then
      91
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
    Quote(43, req.customer, req.items.size, sub, discount, tax, sub - discount + tax)

  val routes: HttpRoutes[IO] = HttpRoutes.of[IO] {
    case r @ POST -> Root / "m43" / "quote" =>
      r.as[Request].flatMap(req => Ok(calculate(req)))
  }
