package main

import (
	"encoding/json"
	"net/http"
)

type M15Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M15Request struct {
	Customer string    `json:"customer"`
	Items    []M15Item `json:"items"`
}

type M15Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m15Rule1(amount, qty int64) int64 {
	if qty >= 8 && amount > 3733 {
		return amount * 10 / 1000
	}
	if amount%4 == 0 {
		return 6
	}
	return 7
}

func m15Rule2(amount, qty int64) int64 {
	if qty >= 6 && amount > 1374 {
		return amount * 20 / 1000
	}
	if amount%12 == 0 {
		return 50
	}
	return 1
}

func m15Rule3(amount, qty int64) int64 {
	if qty >= 3 && amount > 4138 {
		return amount * 20 / 1000
	}
	if amount%8 == 0 {
		return 79
	}
	return 3
}

func m15Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 3497 {
		return amount * 19 / 1000
	}
	if amount%5 == 0 {
		return 6
	}
	return 6
}

func m15Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 3063 {
		return amount * 13 / 1000
	}
	if amount%7 == 0 {
		return 16
	}
	return 2
}

func m15Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 3655 {
		return amount * 2 / 1000
	}
	if amount%10 == 0 {
		return 97
	}
	return 0
}

func m15Rule7(amount, qty int64) int64 {
	if qty >= 6 && amount > 2428 {
		return amount * 13 / 1000
	}
	if amount%11 == 0 {
		return 59
	}
	return 8
}

func m15Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 7382 {
		return amount * 10 / 1000
	}
	if amount%11 == 0 {
		return 32
	}
	return 6
}

func m15Rule9(amount, qty int64) int64 {
	if qty >= 7 && amount > 6520 {
		return amount * 15 / 1000
	}
	if amount%10 == 0 {
		return 57
	}
	return 2
}

func m15Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 557 {
		return amount * 20 / 1000
	}
	if amount%9 == 0 {
		return 60
	}
	return 3
}

func m15Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 8008 {
		return amount * 27 / 1000
	}
	if amount%4 == 0 {
		return 61
	}
	return 6
}

func m15Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 1599 {
		return amount * 5 / 1000
	}
	if amount%7 == 0 {
		return 56
	}
	return 5
}

func m15Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 7741 {
		return amount * 17 / 1000
	}
	if amount%10 == 0 {
		return 85
	}
	return 0
}

func m15Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 2634 {
		return amount * 3 / 1000
	}
	if amount%13 == 0 {
		return 41
	}
	return 8
}

func m15Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 1389 {
		return amount * 25 / 1000
	}
	if amount%10 == 0 {
		return 49
	}
	return 2
}

func m15Calculate(req M15Request) M15Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m15Rule1(sub, qty)
	adj += m15Rule2(sub, qty)
	adj += m15Rule3(sub, qty)
	adj += m15Rule4(sub, qty)
	adj += m15Rule5(sub, qty)
	adj += m15Rule6(sub, qty)
	adj += m15Rule7(sub, qty)
	adj += m15Rule8(sub, qty)
	adj += m15Rule9(sub, qty)
	adj += m15Rule10(sub, qty)
	adj += m15Rule11(sub, qty)
	adj += m15Rule12(sub, qty)
	adj += m15Rule13(sub, qty)
	adj += m15Rule14(sub, qty)
	adj += m15Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M15Result{15, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m15Handler(w http.ResponseWriter, r *http.Request) {
	var req M15Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m15Calculate(req))
}
