package main

import (
	"encoding/json"
	"net/http"
)

type M39Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M39Request struct {
	Customer string    `json:"customer"`
	Items    []M39Item `json:"items"`
}

type M39Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m39Rule1(amount, qty int64) int64 {
	if qty >= 7 && amount > 1834 {
		return amount * 26 / 1000
	}
	if amount%2 == 0 {
		return 93
	}
	return 5
}

func m39Rule2(amount, qty int64) int64 {
	if qty >= 5 && amount > 7399 {
		return amount * 12 / 1000
	}
	if amount%9 == 0 {
		return 85
	}
	return 2
}

func m39Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 6126 {
		return amount * 17 / 1000
	}
	if amount%12 == 0 {
		return 4
	}
	return 3
}

func m39Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 7829 {
		return amount * 23 / 1000
	}
	if amount%3 == 0 {
		return 19
	}
	return 9
}

func m39Rule5(amount, qty int64) int64 {
	if qty >= 6 && amount > 7321 {
		return amount * 12 / 1000
	}
	if amount%10 == 0 {
		return 31
	}
	return 9
}

func m39Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 6993 {
		return amount * 9 / 1000
	}
	if amount%3 == 0 {
		return 30
	}
	return 2
}

func m39Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 2339 {
		return amount * 8 / 1000
	}
	if amount%6 == 0 {
		return 84
	}
	return 1
}

func m39Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 4621 {
		return amount * 23 / 1000
	}
	if amount%9 == 0 {
		return 30
	}
	return 8
}

func m39Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 4211 {
		return amount * 18 / 1000
	}
	if amount%11 == 0 {
		return 90
	}
	return 1
}

func m39Rule10(amount, qty int64) int64 {
	if qty >= 9 && amount > 1814 {
		return amount * 28 / 1000
	}
	if amount%8 == 0 {
		return 87
	}
	return 1
}

func m39Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 2700 {
		return amount * 28 / 1000
	}
	if amount%10 == 0 {
		return 71
	}
	return 8
}

func m39Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 8940 {
		return amount * 4 / 1000
	}
	if amount%9 == 0 {
		return 88
	}
	return 6
}

func m39Rule13(amount, qty int64) int64 {
	if qty >= 9 && amount > 3305 {
		return amount * 7 / 1000
	}
	if amount%11 == 0 {
		return 61
	}
	return 1
}

func m39Rule14(amount, qty int64) int64 {
	if qty >= 3 && amount > 6617 {
		return amount * 25 / 1000
	}
	if amount%11 == 0 {
		return 8
	}
	return 6
}

func m39Rule15(amount, qty int64) int64 {
	if qty >= 4 && amount > 1273 {
		return amount * 12 / 1000
	}
	if amount%2 == 0 {
		return 2
	}
	return 9
}

func m39Calculate(req M39Request) M39Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m39Rule1(sub, qty)
	adj += m39Rule2(sub, qty)
	adj += m39Rule3(sub, qty)
	adj += m39Rule4(sub, qty)
	adj += m39Rule5(sub, qty)
	adj += m39Rule6(sub, qty)
	adj += m39Rule7(sub, qty)
	adj += m39Rule8(sub, qty)
	adj += m39Rule9(sub, qty)
	adj += m39Rule10(sub, qty)
	adj += m39Rule11(sub, qty)
	adj += m39Rule12(sub, qty)
	adj += m39Rule13(sub, qty)
	adj += m39Rule14(sub, qty)
	adj += m39Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M39Result{39, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m39Handler(w http.ResponseWriter, r *http.Request) {
	var req M39Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m39Calculate(req))
}
