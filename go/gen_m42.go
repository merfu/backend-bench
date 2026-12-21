package main

import (
	"encoding/json"
	"net/http"
)

type M42Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M42Request struct {
	Customer string    `json:"customer"`
	Items    []M42Item `json:"items"`
}

type M42Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m42Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 5484 {
		return amount * 19 / 1000
	}
	if amount%7 == 0 {
		return 60
	}
	return 5
}

func m42Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 1609 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 41
	}
	return 2
}

func m42Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 4719 {
		return amount * 18 / 1000
	}
	if amount%2 == 0 {
		return 98
	}
	return 2
}

func m42Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 4381 {
		return amount * 23 / 1000
	}
	if amount%2 == 0 {
		return 28
	}
	return 0
}

func m42Rule5(amount, qty int64) int64 {
	if qty >= 7 && amount > 7838 {
		return amount * 7 / 1000
	}
	if amount%11 == 0 {
		return 37
	}
	return 8
}

func m42Rule6(amount, qty int64) int64 {
	if qty >= 2 && amount > 3722 {
		return amount * 8 / 1000
	}
	if amount%13 == 0 {
		return 8
	}
	return 2
}

func m42Rule7(amount, qty int64) int64 {
	if qty >= 1 && amount > 1799 {
		return amount * 3 / 1000
	}
	if amount%11 == 0 {
		return 44
	}
	return 2
}

func m42Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 3583 {
		return amount * 9 / 1000
	}
	if amount%10 == 0 {
		return 83
	}
	return 0
}

func m42Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 951 {
		return amount * 7 / 1000
	}
	if amount%7 == 0 {
		return 42
	}
	return 0
}

func m42Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 7140 {
		return amount * 20 / 1000
	}
	if amount%12 == 0 {
		return 44
	}
	return 2
}

func m42Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 7287 {
		return amount * 26 / 1000
	}
	if amount%2 == 0 {
		return 12
	}
	return 9
}

func m42Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 8599 {
		return amount * 20 / 1000
	}
	if amount%8 == 0 {
		return 33
	}
	return 7
}

func m42Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 921 {
		return amount * 30 / 1000
	}
	if amount%7 == 0 {
		return 73
	}
	return 5
}

func m42Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 7301 {
		return amount * 20 / 1000
	}
	if amount%13 == 0 {
		return 93
	}
	return 5
}

func m42Rule15(amount, qty int64) int64 {
	if qty >= 3 && amount > 2031 {
		return amount * 1 / 1000
	}
	if amount%4 == 0 {
		return 27
	}
	return 2
}

func m42Calculate(req M42Request) M42Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m42Rule1(sub, qty)
	adj += m42Rule2(sub, qty)
	adj += m42Rule3(sub, qty)
	adj += m42Rule4(sub, qty)
	adj += m42Rule5(sub, qty)
	adj += m42Rule6(sub, qty)
	adj += m42Rule7(sub, qty)
	adj += m42Rule8(sub, qty)
	adj += m42Rule9(sub, qty)
	adj += m42Rule10(sub, qty)
	adj += m42Rule11(sub, qty)
	adj += m42Rule12(sub, qty)
	adj += m42Rule13(sub, qty)
	adj += m42Rule14(sub, qty)
	adj += m42Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M42Result{42, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m42Handler(w http.ResponseWriter, r *http.Request) {
	var req M42Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m42Calculate(req))
}
