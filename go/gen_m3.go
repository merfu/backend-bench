package main

import (
	"encoding/json"
	"net/http"
)

type M3Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M3Request struct {
	Customer string    `json:"customer"`
	Items    []M3Item `json:"items"`
}

type M3Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m3Rule1(amount, qty int64) int64 {
	if qty >= 8 && amount > 3159 {
		return amount * 4 / 1000
	}
	if amount%7 == 0 {
		return 77
	}
	return 0
}

func m3Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 503 {
		return amount * 19 / 1000
	}
	if amount%4 == 0 {
		return 69
	}
	return 1
}

func m3Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 917 {
		return amount * 3 / 1000
	}
	if amount%5 == 0 {
		return 79
	}
	return 6
}

func m3Rule4(amount, qty int64) int64 {
	if qty >= 3 && amount > 4632 {
		return amount * 12 / 1000
	}
	if amount%11 == 0 {
		return 47
	}
	return 7
}

func m3Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 2389 {
		return amount * 28 / 1000
	}
	if amount%9 == 0 {
		return 60
	}
	return 7
}

func m3Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 5609 {
		return amount * 3 / 1000
	}
	if amount%4 == 0 {
		return 14
	}
	return 5
}

func m3Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 8341 {
		return amount * 27 / 1000
	}
	if amount%13 == 0 {
		return 21
	}
	return 8
}

func m3Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 3862 {
		return amount * 17 / 1000
	}
	if amount%7 == 0 {
		return 19
	}
	return 8
}

func m3Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 5383 {
		return amount * 21 / 1000
	}
	if amount%3 == 0 {
		return 90
	}
	return 4
}

func m3Rule10(amount, qty int64) int64 {
	if qty >= 9 && amount > 6508 {
		return amount * 30 / 1000
	}
	if amount%4 == 0 {
		return 46
	}
	return 3
}

func m3Rule11(amount, qty int64) int64 {
	if qty >= 9 && amount > 8736 {
		return amount * 11 / 1000
	}
	if amount%12 == 0 {
		return 29
	}
	return 9
}

func m3Rule12(amount, qty int64) int64 {
	if qty >= 4 && amount > 4422 {
		return amount * 27 / 1000
	}
	if amount%8 == 0 {
		return 95
	}
	return 3
}

func m3Rule13(amount, qty int64) int64 {
	if qty >= 4 && amount > 8980 {
		return amount * 16 / 1000
	}
	if amount%7 == 0 {
		return 94
	}
	return 0
}

func m3Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 5077 {
		return amount * 16 / 1000
	}
	if amount%6 == 0 {
		return 25
	}
	return 9
}

func m3Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 7827 {
		return amount * 26 / 1000
	}
	if amount%13 == 0 {
		return 45
	}
	return 5
}

func m3Calculate(req M3Request) M3Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m3Rule1(sub, qty)
	adj += m3Rule2(sub, qty)
	adj += m3Rule3(sub, qty)
	adj += m3Rule4(sub, qty)
	adj += m3Rule5(sub, qty)
	adj += m3Rule6(sub, qty)
	adj += m3Rule7(sub, qty)
	adj += m3Rule8(sub, qty)
	adj += m3Rule9(sub, qty)
	adj += m3Rule10(sub, qty)
	adj += m3Rule11(sub, qty)
	adj += m3Rule12(sub, qty)
	adj += m3Rule13(sub, qty)
	adj += m3Rule14(sub, qty)
	adj += m3Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M3Result{3, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m3Handler(w http.ResponseWriter, r *http.Request) {
	var req M3Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m3Calculate(req))
}
