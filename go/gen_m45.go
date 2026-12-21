package main

import (
	"encoding/json"
	"net/http"
)

type M45Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M45Request struct {
	Customer string    `json:"customer"`
	Items    []M45Item `json:"items"`
}

type M45Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m45Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 8703 {
		return amount * 4 / 1000
	}
	if amount%10 == 0 {
		return 46
	}
	return 7
}

func m45Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 6225 {
		return amount * 7 / 1000
	}
	if amount%5 == 0 {
		return 94
	}
	return 1
}

func m45Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 3403 {
		return amount * 1 / 1000
	}
	if amount%6 == 0 {
		return 35
	}
	return 1
}

func m45Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 3718 {
		return amount * 17 / 1000
	}
	if amount%2 == 0 {
		return 53
	}
	return 8
}

func m45Rule5(amount, qty int64) int64 {
	if qty >= 6 && amount > 4877 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 89
	}
	return 0
}

func m45Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 5122 {
		return amount * 18 / 1000
	}
	if amount%7 == 0 {
		return 89
	}
	return 6
}

func m45Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 7041 {
		return amount * 14 / 1000
	}
	if amount%7 == 0 {
		return 70
	}
	return 6
}

func m45Rule8(amount, qty int64) int64 {
	if qty >= 7 && amount > 2977 {
		return amount * 13 / 1000
	}
	if amount%8 == 0 {
		return 53
	}
	return 2
}

func m45Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 4417 {
		return amount * 20 / 1000
	}
	if amount%10 == 0 {
		return 33
	}
	return 9
}

func m45Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 4444 {
		return amount * 27 / 1000
	}
	if amount%5 == 0 {
		return 85
	}
	return 1
}

func m45Rule11(amount, qty int64) int64 {
	if qty >= 2 && amount > 1051 {
		return amount * 30 / 1000
	}
	if amount%13 == 0 {
		return 7
	}
	return 6
}

func m45Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 5814 {
		return amount * 22 / 1000
	}
	if amount%12 == 0 {
		return 57
	}
	return 8
}

func m45Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 7962 {
		return amount * 19 / 1000
	}
	if amount%2 == 0 {
		return 61
	}
	return 7
}

func m45Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 6109 {
		return amount * 19 / 1000
	}
	if amount%10 == 0 {
		return 49
	}
	return 3
}

func m45Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 6319 {
		return amount * 23 / 1000
	}
	if amount%3 == 0 {
		return 51
	}
	return 8
}

func m45Calculate(req M45Request) M45Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m45Rule1(sub, qty)
	adj += m45Rule2(sub, qty)
	adj += m45Rule3(sub, qty)
	adj += m45Rule4(sub, qty)
	adj += m45Rule5(sub, qty)
	adj += m45Rule6(sub, qty)
	adj += m45Rule7(sub, qty)
	adj += m45Rule8(sub, qty)
	adj += m45Rule9(sub, qty)
	adj += m45Rule10(sub, qty)
	adj += m45Rule11(sub, qty)
	adj += m45Rule12(sub, qty)
	adj += m45Rule13(sub, qty)
	adj += m45Rule14(sub, qty)
	adj += m45Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M45Result{45, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m45Handler(w http.ResponseWriter, r *http.Request) {
	var req M45Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m45Calculate(req))
}
