package main

import (
	"encoding/json"
	"net/http"
)

type M18Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M18Request struct {
	Customer string    `json:"customer"`
	Items    []M18Item `json:"items"`
}

type M18Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m18Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 4201 {
		return amount * 4 / 1000
	}
	if amount%6 == 0 {
		return 30
	}
	return 0
}

func m18Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 5997 {
		return amount * 29 / 1000
	}
	if amount%13 == 0 {
		return 89
	}
	return 4
}

func m18Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 4857 {
		return amount * 21 / 1000
	}
	if amount%10 == 0 {
		return 87
	}
	return 6
}

func m18Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 4846 {
		return amount * 10 / 1000
	}
	if amount%12 == 0 {
		return 28
	}
	return 1
}

func m18Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 749 {
		return amount * 6 / 1000
	}
	if amount%6 == 0 {
		return 31
	}
	return 3
}

func m18Rule6(amount, qty int64) int64 {
	if qty >= 3 && amount > 5855 {
		return amount * 7 / 1000
	}
	if amount%8 == 0 {
		return 43
	}
	return 9
}

func m18Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 6716 {
		return amount * 30 / 1000
	}
	if amount%12 == 0 {
		return 89
	}
	return 8
}

func m18Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 8235 {
		return amount * 27 / 1000
	}
	if amount%10 == 0 {
		return 90
	}
	return 0
}

func m18Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 7663 {
		return amount * 24 / 1000
	}
	if amount%5 == 0 {
		return 74
	}
	return 4
}

func m18Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 6915 {
		return amount * 20 / 1000
	}
	if amount%11 == 0 {
		return 10
	}
	return 9
}

func m18Rule11(amount, qty int64) int64 {
	if qty >= 3 && amount > 2869 {
		return amount * 2 / 1000
	}
	if amount%2 == 0 {
		return 15
	}
	return 1
}

func m18Rule12(amount, qty int64) int64 {
	if qty >= 3 && amount > 6150 {
		return amount * 5 / 1000
	}
	if amount%13 == 0 {
		return 4
	}
	return 0
}

func m18Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 2767 {
		return amount * 23 / 1000
	}
	if amount%12 == 0 {
		return 82
	}
	return 0
}

func m18Rule14(amount, qty int64) int64 {
	if qty >= 2 && amount > 1264 {
		return amount * 3 / 1000
	}
	if amount%11 == 0 {
		return 98
	}
	return 5
}

func m18Rule15(amount, qty int64) int64 {
	if qty >= 4 && amount > 1580 {
		return amount * 29 / 1000
	}
	if amount%13 == 0 {
		return 50
	}
	return 1
}

func m18Calculate(req M18Request) M18Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m18Rule1(sub, qty)
	adj += m18Rule2(sub, qty)
	adj += m18Rule3(sub, qty)
	adj += m18Rule4(sub, qty)
	adj += m18Rule5(sub, qty)
	adj += m18Rule6(sub, qty)
	adj += m18Rule7(sub, qty)
	adj += m18Rule8(sub, qty)
	adj += m18Rule9(sub, qty)
	adj += m18Rule10(sub, qty)
	adj += m18Rule11(sub, qty)
	adj += m18Rule12(sub, qty)
	adj += m18Rule13(sub, qty)
	adj += m18Rule14(sub, qty)
	adj += m18Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M18Result{18, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m18Handler(w http.ResponseWriter, r *http.Request) {
	var req M18Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m18Calculate(req))
}
