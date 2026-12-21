package main

import (
	"encoding/json"
	"net/http"
)

type M50Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M50Request struct {
	Customer string    `json:"customer"`
	Items    []M50Item `json:"items"`
}

type M50Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m50Rule1(amount, qty int64) int64 {
	if qty >= 8 && amount > 2023 {
		return amount * 7 / 1000
	}
	if amount%9 == 0 {
		return 36
	}
	return 4
}

func m50Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 1948 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 61
	}
	return 4
}

func m50Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 5412 {
		return amount * 2 / 1000
	}
	if amount%11 == 0 {
		return 77
	}
	return 1
}

func m50Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 6140 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 85
	}
	return 4
}

func m50Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 3317 {
		return amount * 11 / 1000
	}
	if amount%7 == 0 {
		return 58
	}
	return 7
}

func m50Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 5899 {
		return amount * 24 / 1000
	}
	if amount%7 == 0 {
		return 23
	}
	return 1
}

func m50Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 1637 {
		return amount * 24 / 1000
	}
	if amount%10 == 0 {
		return 59
	}
	return 1
}

func m50Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 2350 {
		return amount * 26 / 1000
	}
	if amount%4 == 0 {
		return 77
	}
	return 6
}

func m50Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 1088 {
		return amount * 2 / 1000
	}
	if amount%2 == 0 {
		return 66
	}
	return 9
}

func m50Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 7266 {
		return amount * 21 / 1000
	}
	if amount%13 == 0 {
		return 17
	}
	return 6
}

func m50Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 1749 {
		return amount * 12 / 1000
	}
	if amount%13 == 0 {
		return 85
	}
	return 2
}

func m50Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 3280 {
		return amount * 22 / 1000
	}
	if amount%3 == 0 {
		return 43
	}
	return 0
}

func m50Rule13(amount, qty int64) int64 {
	if qty >= 8 && amount > 5470 {
		return amount * 5 / 1000
	}
	if amount%6 == 0 {
		return 13
	}
	return 1
}

func m50Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 2418 {
		return amount * 5 / 1000
	}
	if amount%9 == 0 {
		return 35
	}
	return 8
}

func m50Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 2426 {
		return amount * 11 / 1000
	}
	if amount%9 == 0 {
		return 32
	}
	return 2
}

func m50Calculate(req M50Request) M50Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m50Rule1(sub, qty)
	adj += m50Rule2(sub, qty)
	adj += m50Rule3(sub, qty)
	adj += m50Rule4(sub, qty)
	adj += m50Rule5(sub, qty)
	adj += m50Rule6(sub, qty)
	adj += m50Rule7(sub, qty)
	adj += m50Rule8(sub, qty)
	adj += m50Rule9(sub, qty)
	adj += m50Rule10(sub, qty)
	adj += m50Rule11(sub, qty)
	adj += m50Rule12(sub, qty)
	adj += m50Rule13(sub, qty)
	adj += m50Rule14(sub, qty)
	adj += m50Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M50Result{50, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m50Handler(w http.ResponseWriter, r *http.Request) {
	var req M50Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m50Calculate(req))
}
