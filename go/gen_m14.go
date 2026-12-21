package main

import (
	"encoding/json"
	"net/http"
)

type M14Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M14Request struct {
	Customer string    `json:"customer"`
	Items    []M14Item `json:"items"`
}

type M14Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m14Rule1(amount, qty int64) int64 {
	if qty >= 5 && amount > 603 {
		return amount * 4 / 1000
	}
	if amount%12 == 0 {
		return 77
	}
	return 9
}

func m14Rule2(amount, qty int64) int64 {
	if qty >= 6 && amount > 4065 {
		return amount * 2 / 1000
	}
	if amount%7 == 0 {
		return 44
	}
	return 2
}

func m14Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 3841 {
		return amount * 9 / 1000
	}
	if amount%2 == 0 {
		return 77
	}
	return 3
}

func m14Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 5861 {
		return amount * 14 / 1000
	}
	if amount%12 == 0 {
		return 48
	}
	return 2
}

func m14Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 1776 {
		return amount * 7 / 1000
	}
	if amount%2 == 0 {
		return 64
	}
	return 8
}

func m14Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 1536 {
		return amount * 14 / 1000
	}
	if amount%3 == 0 {
		return 51
	}
	return 8
}

func m14Rule7(amount, qty int64) int64 {
	if qty >= 3 && amount > 1993 {
		return amount * 21 / 1000
	}
	if amount%4 == 0 {
		return 51
	}
	return 4
}

func m14Rule8(amount, qty int64) int64 {
	if qty >= 7 && amount > 5141 {
		return amount * 22 / 1000
	}
	if amount%6 == 0 {
		return 54
	}
	return 0
}

func m14Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 6352 {
		return amount * 14 / 1000
	}
	if amount%8 == 0 {
		return 3
	}
	return 5
}

func m14Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 6901 {
		return amount * 24 / 1000
	}
	if amount%8 == 0 {
		return 27
	}
	return 0
}

func m14Rule11(amount, qty int64) int64 {
	if qty >= 7 && amount > 3065 {
		return amount * 14 / 1000
	}
	if amount%3 == 0 {
		return 12
	}
	return 6
}

func m14Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 8051 {
		return amount * 25 / 1000
	}
	if amount%4 == 0 {
		return 17
	}
	return 0
}

func m14Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 2834 {
		return amount * 21 / 1000
	}
	if amount%8 == 0 {
		return 12
	}
	return 9
}

func m14Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 8765 {
		return amount * 6 / 1000
	}
	if amount%4 == 0 {
		return 45
	}
	return 4
}

func m14Rule15(amount, qty int64) int64 {
	if qty >= 3 && amount > 3314 {
		return amount * 30 / 1000
	}
	if amount%3 == 0 {
		return 14
	}
	return 6
}

func m14Calculate(req M14Request) M14Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m14Rule1(sub, qty)
	adj += m14Rule2(sub, qty)
	adj += m14Rule3(sub, qty)
	adj += m14Rule4(sub, qty)
	adj += m14Rule5(sub, qty)
	adj += m14Rule6(sub, qty)
	adj += m14Rule7(sub, qty)
	adj += m14Rule8(sub, qty)
	adj += m14Rule9(sub, qty)
	adj += m14Rule10(sub, qty)
	adj += m14Rule11(sub, qty)
	adj += m14Rule12(sub, qty)
	adj += m14Rule13(sub, qty)
	adj += m14Rule14(sub, qty)
	adj += m14Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M14Result{14, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m14Handler(w http.ResponseWriter, r *http.Request) {
	var req M14Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m14Calculate(req))
}
