package main

import (
	"encoding/json"
	"net/http"
)

type M22Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M22Request struct {
	Customer string    `json:"customer"`
	Items    []M22Item `json:"items"`
}

type M22Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m22Rule1(amount, qty int64) int64 {
	if qty >= 9 && amount > 4086 {
		return amount * 26 / 1000
	}
	if amount%8 == 0 {
		return 60
	}
	return 3
}

func m22Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 2618 {
		return amount * 30 / 1000
	}
	if amount%3 == 0 {
		return 82
	}
	return 3
}

func m22Rule3(amount, qty int64) int64 {
	if qty >= 8 && amount > 4202 {
		return amount * 27 / 1000
	}
	if amount%4 == 0 {
		return 46
	}
	return 6
}

func m22Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 5322 {
		return amount * 25 / 1000
	}
	if amount%10 == 0 {
		return 84
	}
	return 2
}

func m22Rule5(amount, qty int64) int64 {
	if qty >= 8 && amount > 6312 {
		return amount * 26 / 1000
	}
	if amount%5 == 0 {
		return 35
	}
	return 6
}

func m22Rule6(amount, qty int64) int64 {
	if qty >= 5 && amount > 7481 {
		return amount * 22 / 1000
	}
	if amount%4 == 0 {
		return 62
	}
	return 0
}

func m22Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 6365 {
		return amount * 8 / 1000
	}
	if amount%12 == 0 {
		return 39
	}
	return 5
}

func m22Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 8444 {
		return amount * 14 / 1000
	}
	if amount%11 == 0 {
		return 82
	}
	return 1
}

func m22Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 3002 {
		return amount * 30 / 1000
	}
	if amount%6 == 0 {
		return 50
	}
	return 0
}

func m22Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 5819 {
		return amount * 26 / 1000
	}
	if amount%4 == 0 {
		return 68
	}
	return 5
}

func m22Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 688 {
		return amount * 7 / 1000
	}
	if amount%3 == 0 {
		return 84
	}
	return 4
}

func m22Rule12(amount, qty int64) int64 {
	if qty >= 5 && amount > 2163 {
		return amount * 19 / 1000
	}
	if amount%4 == 0 {
		return 30
	}
	return 2
}

func m22Rule13(amount, qty int64) int64 {
	if qty >= 8 && amount > 6176 {
		return amount * 26 / 1000
	}
	if amount%4 == 0 {
		return 27
	}
	return 6
}

func m22Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 3251 {
		return amount * 20 / 1000
	}
	if amount%13 == 0 {
		return 78
	}
	return 1
}

func m22Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 5366 {
		return amount * 7 / 1000
	}
	if amount%9 == 0 {
		return 89
	}
	return 3
}

func m22Calculate(req M22Request) M22Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m22Rule1(sub, qty)
	adj += m22Rule2(sub, qty)
	adj += m22Rule3(sub, qty)
	adj += m22Rule4(sub, qty)
	adj += m22Rule5(sub, qty)
	adj += m22Rule6(sub, qty)
	adj += m22Rule7(sub, qty)
	adj += m22Rule8(sub, qty)
	adj += m22Rule9(sub, qty)
	adj += m22Rule10(sub, qty)
	adj += m22Rule11(sub, qty)
	adj += m22Rule12(sub, qty)
	adj += m22Rule13(sub, qty)
	adj += m22Rule14(sub, qty)
	adj += m22Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M22Result{22, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m22Handler(w http.ResponseWriter, r *http.Request) {
	var req M22Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m22Calculate(req))
}
