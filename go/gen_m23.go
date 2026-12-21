package main

import (
	"encoding/json"
	"net/http"
)

type M23Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M23Request struct {
	Customer string    `json:"customer"`
	Items    []M23Item `json:"items"`
}

type M23Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m23Rule1(amount, qty int64) int64 {
	if qty >= 9 && amount > 1788 {
		return amount * 24 / 1000
	}
	if amount%9 == 0 {
		return 86
	}
	return 1
}

func m23Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 2440 {
		return amount * 9 / 1000
	}
	if amount%8 == 0 {
		return 30
	}
	return 2
}

func m23Rule3(amount, qty int64) int64 {
	if qty >= 8 && amount > 8578 {
		return amount * 18 / 1000
	}
	if amount%2 == 0 {
		return 62
	}
	return 7
}

func m23Rule4(amount, qty int64) int64 {
	if qty >= 3 && amount > 8550 {
		return amount * 8 / 1000
	}
	if amount%9 == 0 {
		return 22
	}
	return 8
}

func m23Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 3127 {
		return amount * 27 / 1000
	}
	if amount%7 == 0 {
		return 60
	}
	return 9
}

func m23Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 5363 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 48
	}
	return 6
}

func m23Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 1735 {
		return amount * 6 / 1000
	}
	if amount%12 == 0 {
		return 47
	}
	return 0
}

func m23Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 1251 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 43
	}
	return 1
}

func m23Rule9(amount, qty int64) int64 {
	if qty >= 9 && amount > 8432 {
		return amount * 16 / 1000
	}
	if amount%4 == 0 {
		return 5
	}
	return 3
}

func m23Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 2579 {
		return amount * 11 / 1000
	}
	if amount%3 == 0 {
		return 85
	}
	return 5
}

func m23Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 8274 {
		return amount * 25 / 1000
	}
	if amount%10 == 0 {
		return 71
	}
	return 3
}

func m23Rule12(amount, qty int64) int64 {
	if qty >= 5 && amount > 7630 {
		return amount * 11 / 1000
	}
	if amount%8 == 0 {
		return 33
	}
	return 8
}

func m23Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 5237 {
		return amount * 10 / 1000
	}
	if amount%7 == 0 {
		return 64
	}
	return 6
}

func m23Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 8753 {
		return amount * 9 / 1000
	}
	if amount%10 == 0 {
		return 45
	}
	return 3
}

func m23Rule15(amount, qty int64) int64 {
	if qty >= 8 && amount > 2432 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 41
	}
	return 4
}

func m23Calculate(req M23Request) M23Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m23Rule1(sub, qty)
	adj += m23Rule2(sub, qty)
	adj += m23Rule3(sub, qty)
	adj += m23Rule4(sub, qty)
	adj += m23Rule5(sub, qty)
	adj += m23Rule6(sub, qty)
	adj += m23Rule7(sub, qty)
	adj += m23Rule8(sub, qty)
	adj += m23Rule9(sub, qty)
	adj += m23Rule10(sub, qty)
	adj += m23Rule11(sub, qty)
	adj += m23Rule12(sub, qty)
	adj += m23Rule13(sub, qty)
	adj += m23Rule14(sub, qty)
	adj += m23Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M23Result{23, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m23Handler(w http.ResponseWriter, r *http.Request) {
	var req M23Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m23Calculate(req))
}
