package main

import (
	"encoding/json"
	"net/http"
)

type M8Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M8Request struct {
	Customer string    `json:"customer"`
	Items    []M8Item `json:"items"`
}

type M8Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m8Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 4267 {
		return amount * 3 / 1000
	}
	if amount%2 == 0 {
		return 6
	}
	return 2
}

func m8Rule2(amount, qty int64) int64 {
	if qty >= 6 && amount > 2218 {
		return amount * 13 / 1000
	}
	if amount%9 == 0 {
		return 72
	}
	return 0
}

func m8Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 4506 {
		return amount * 16 / 1000
	}
	if amount%6 == 0 {
		return 1
	}
	return 7
}

func m8Rule4(amount, qty int64) int64 {
	if qty >= 2 && amount > 8740 {
		return amount * 29 / 1000
	}
	if amount%10 == 0 {
		return 12
	}
	return 8
}

func m8Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 8263 {
		return amount * 9 / 1000
	}
	if amount%3 == 0 {
		return 34
	}
	return 3
}

func m8Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 4280 {
		return amount * 24 / 1000
	}
	if amount%12 == 0 {
		return 59
	}
	return 7
}

func m8Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 1757 {
		return amount * 16 / 1000
	}
	if amount%12 == 0 {
		return 37
	}
	return 0
}

func m8Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 1769 {
		return amount * 20 / 1000
	}
	if amount%4 == 0 {
		return 43
	}
	return 4
}

func m8Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 2686 {
		return amount * 1 / 1000
	}
	if amount%9 == 0 {
		return 8
	}
	return 7
}

func m8Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 2130 {
		return amount * 23 / 1000
	}
	if amount%5 == 0 {
		return 87
	}
	return 7
}

func m8Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 8962 {
		return amount * 10 / 1000
	}
	if amount%9 == 0 {
		return 60
	}
	return 7
}

func m8Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 3764 {
		return amount * 10 / 1000
	}
	if amount%3 == 0 {
		return 61
	}
	return 0
}

func m8Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 8019 {
		return amount * 3 / 1000
	}
	if amount%10 == 0 {
		return 58
	}
	return 4
}

func m8Rule14(amount, qty int64) int64 {
	if qty >= 7 && amount > 3937 {
		return amount * 30 / 1000
	}
	if amount%5 == 0 {
		return 10
	}
	return 9
}

func m8Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 2822 {
		return amount * 24 / 1000
	}
	if amount%10 == 0 {
		return 34
	}
	return 5
}

func m8Calculate(req M8Request) M8Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m8Rule1(sub, qty)
	adj += m8Rule2(sub, qty)
	adj += m8Rule3(sub, qty)
	adj += m8Rule4(sub, qty)
	adj += m8Rule5(sub, qty)
	adj += m8Rule6(sub, qty)
	adj += m8Rule7(sub, qty)
	adj += m8Rule8(sub, qty)
	adj += m8Rule9(sub, qty)
	adj += m8Rule10(sub, qty)
	adj += m8Rule11(sub, qty)
	adj += m8Rule12(sub, qty)
	adj += m8Rule13(sub, qty)
	adj += m8Rule14(sub, qty)
	adj += m8Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M8Result{8, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m8Handler(w http.ResponseWriter, r *http.Request) {
	var req M8Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m8Calculate(req))
}
