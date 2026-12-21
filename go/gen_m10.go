package main

import (
	"encoding/json"
	"net/http"
)

type M10Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M10Request struct {
	Customer string    `json:"customer"`
	Items    []M10Item `json:"items"`
}

type M10Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m10Rule1(amount, qty int64) int64 {
	if qty >= 7 && amount > 4410 {
		return amount * 10 / 1000
	}
	if amount%9 == 0 {
		return 72
	}
	return 6
}

func m10Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 3241 {
		return amount * 21 / 1000
	}
	if amount%4 == 0 {
		return 10
	}
	return 3
}

func m10Rule3(amount, qty int64) int64 {
	if qty >= 9 && amount > 8644 {
		return amount * 18 / 1000
	}
	if amount%5 == 0 {
		return 58
	}
	return 5
}

func m10Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 7502 {
		return amount * 5 / 1000
	}
	if amount%10 == 0 {
		return 25
	}
	return 3
}

func m10Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 3362 {
		return amount * 11 / 1000
	}
	if amount%10 == 0 {
		return 12
	}
	return 5
}

func m10Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 6534 {
		return amount * 9 / 1000
	}
	if amount%11 == 0 {
		return 26
	}
	return 0
}

func m10Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 6772 {
		return amount * 14 / 1000
	}
	if amount%13 == 0 {
		return 68
	}
	return 3
}

func m10Rule8(amount, qty int64) int64 {
	if qty >= 7 && amount > 4927 {
		return amount * 11 / 1000
	}
	if amount%2 == 0 {
		return 64
	}
	return 4
}

func m10Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 2562 {
		return amount * 22 / 1000
	}
	if amount%10 == 0 {
		return 68
	}
	return 3
}

func m10Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 4940 {
		return amount * 29 / 1000
	}
	if amount%5 == 0 {
		return 50
	}
	return 6
}

func m10Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 7575 {
		return amount * 10 / 1000
	}
	if amount%2 == 0 {
		return 17
	}
	return 0
}

func m10Rule12(amount, qty int64) int64 {
	if qty >= 7 && amount > 8254 {
		return amount * 19 / 1000
	}
	if amount%9 == 0 {
		return 1
	}
	return 1
}

func m10Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 8170 {
		return amount * 15 / 1000
	}
	if amount%5 == 0 {
		return 14
	}
	return 3
}

func m10Rule14(amount, qty int64) int64 {
	if qty >= 3 && amount > 2991 {
		return amount * 17 / 1000
	}
	if amount%12 == 0 {
		return 14
	}
	return 7
}

func m10Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 1147 {
		return amount * 1 / 1000
	}
	if amount%4 == 0 {
		return 30
	}
	return 9
}

func m10Calculate(req M10Request) M10Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m10Rule1(sub, qty)
	adj += m10Rule2(sub, qty)
	adj += m10Rule3(sub, qty)
	adj += m10Rule4(sub, qty)
	adj += m10Rule5(sub, qty)
	adj += m10Rule6(sub, qty)
	adj += m10Rule7(sub, qty)
	adj += m10Rule8(sub, qty)
	adj += m10Rule9(sub, qty)
	adj += m10Rule10(sub, qty)
	adj += m10Rule11(sub, qty)
	adj += m10Rule12(sub, qty)
	adj += m10Rule13(sub, qty)
	adj += m10Rule14(sub, qty)
	adj += m10Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M10Result{10, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m10Handler(w http.ResponseWriter, r *http.Request) {
	var req M10Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m10Calculate(req))
}
