package main

import (
	"encoding/json"
	"net/http"
)

type M31Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M31Request struct {
	Customer string    `json:"customer"`
	Items    []M31Item `json:"items"`
}

type M31Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m31Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 8917 {
		return amount * 29 / 1000
	}
	if amount%6 == 0 {
		return 11
	}
	return 7
}

func m31Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 2931 {
		return amount * 15 / 1000
	}
	if amount%3 == 0 {
		return 66
	}
	return 2
}

func m31Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 7160 {
		return amount * 19 / 1000
	}
	if amount%6 == 0 {
		return 36
	}
	return 3
}

func m31Rule4(amount, qty int64) int64 {
	if qty >= 2 && amount > 5204 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 79
	}
	return 9
}

func m31Rule5(amount, qty int64) int64 {
	if qty >= 4 && amount > 6834 {
		return amount * 7 / 1000
	}
	if amount%10 == 0 {
		return 91
	}
	return 5
}

func m31Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 5475 {
		return amount * 20 / 1000
	}
	if amount%9 == 0 {
		return 61
	}
	return 4
}

func m31Rule7(amount, qty int64) int64 {
	if qty >= 1 && amount > 4469 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 25
	}
	return 8
}

func m31Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 6777 {
		return amount * 19 / 1000
	}
	if amount%8 == 0 {
		return 2
	}
	return 5
}

func m31Rule9(amount, qty int64) int64 {
	if qty >= 3 && amount > 4408 {
		return amount * 11 / 1000
	}
	if amount%10 == 0 {
		return 42
	}
	return 7
}

func m31Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 5166 {
		return amount * 29 / 1000
	}
	if amount%5 == 0 {
		return 38
	}
	return 0
}

func m31Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 3097 {
		return amount * 18 / 1000
	}
	if amount%3 == 0 {
		return 78
	}
	return 5
}

func m31Rule12(amount, qty int64) int64 {
	if qty >= 8 && amount > 1516 {
		return amount * 17 / 1000
	}
	if amount%8 == 0 {
		return 57
	}
	return 5
}

func m31Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 4189 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 20
	}
	return 6
}

func m31Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 6274 {
		return amount * 5 / 1000
	}
	if amount%12 == 0 {
		return 26
	}
	return 9
}

func m31Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 8983 {
		return amount * 4 / 1000
	}
	if amount%13 == 0 {
		return 96
	}
	return 7
}

func m31Calculate(req M31Request) M31Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m31Rule1(sub, qty)
	adj += m31Rule2(sub, qty)
	adj += m31Rule3(sub, qty)
	adj += m31Rule4(sub, qty)
	adj += m31Rule5(sub, qty)
	adj += m31Rule6(sub, qty)
	adj += m31Rule7(sub, qty)
	adj += m31Rule8(sub, qty)
	adj += m31Rule9(sub, qty)
	adj += m31Rule10(sub, qty)
	adj += m31Rule11(sub, qty)
	adj += m31Rule12(sub, qty)
	adj += m31Rule13(sub, qty)
	adj += m31Rule14(sub, qty)
	adj += m31Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M31Result{31, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m31Handler(w http.ResponseWriter, r *http.Request) {
	var req M31Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m31Calculate(req))
}
