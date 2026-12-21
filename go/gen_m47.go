package main

import (
	"encoding/json"
	"net/http"
)

type M47Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M47Request struct {
	Customer string    `json:"customer"`
	Items    []M47Item `json:"items"`
}

type M47Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m47Rule1(amount, qty int64) int64 {
	if qty >= 5 && amount > 4462 {
		return amount * 9 / 1000
	}
	if amount%9 == 0 {
		return 12
	}
	return 8
}

func m47Rule2(amount, qty int64) int64 {
	if qty >= 8 && amount > 1955 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 55
	}
	return 4
}

func m47Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 1219 {
		return amount * 23 / 1000
	}
	if amount%9 == 0 {
		return 49
	}
	return 5
}

func m47Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 5337 {
		return amount * 14 / 1000
	}
	if amount%8 == 0 {
		return 83
	}
	return 9
}

func m47Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 6272 {
		return amount * 8 / 1000
	}
	if amount%8 == 0 {
		return 75
	}
	return 2
}

func m47Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 6600 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 27
	}
	return 5
}

func m47Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 1809 {
		return amount * 25 / 1000
	}
	if amount%9 == 0 {
		return 49
	}
	return 6
}

func m47Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 7294 {
		return amount * 16 / 1000
	}
	if amount%12 == 0 {
		return 97
	}
	return 0
}

func m47Rule9(amount, qty int64) int64 {
	if qty >= 2 && amount > 8078 {
		return amount * 30 / 1000
	}
	if amount%9 == 0 {
		return 90
	}
	return 6
}

func m47Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 8259 {
		return amount * 6 / 1000
	}
	if amount%3 == 0 {
		return 57
	}
	return 6
}

func m47Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 2716 {
		return amount * 17 / 1000
	}
	if amount%2 == 0 {
		return 86
	}
	return 3
}

func m47Rule12(amount, qty int64) int64 {
	if qty >= 4 && amount > 7081 {
		return amount * 18 / 1000
	}
	if amount%2 == 0 {
		return 88
	}
	return 4
}

func m47Rule13(amount, qty int64) int64 {
	if qty >= 9 && amount > 5909 {
		return amount * 25 / 1000
	}
	if amount%8 == 0 {
		return 99
	}
	return 7
}

func m47Rule14(amount, qty int64) int64 {
	if qty >= 2 && amount > 1975 {
		return amount * 8 / 1000
	}
	if amount%3 == 0 {
		return 74
	}
	return 0
}

func m47Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 8641 {
		return amount * 3 / 1000
	}
	if amount%5 == 0 {
		return 73
	}
	return 7
}

func m47Calculate(req M47Request) M47Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m47Rule1(sub, qty)
	adj += m47Rule2(sub, qty)
	adj += m47Rule3(sub, qty)
	adj += m47Rule4(sub, qty)
	adj += m47Rule5(sub, qty)
	adj += m47Rule6(sub, qty)
	adj += m47Rule7(sub, qty)
	adj += m47Rule8(sub, qty)
	adj += m47Rule9(sub, qty)
	adj += m47Rule10(sub, qty)
	adj += m47Rule11(sub, qty)
	adj += m47Rule12(sub, qty)
	adj += m47Rule13(sub, qty)
	adj += m47Rule14(sub, qty)
	adj += m47Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M47Result{47, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m47Handler(w http.ResponseWriter, r *http.Request) {
	var req M47Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m47Calculate(req))
}
