package main

import (
	"encoding/json"
	"net/http"
)

type M26Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M26Request struct {
	Customer string    `json:"customer"`
	Items    []M26Item `json:"items"`
}

type M26Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m26Rule1(amount, qty int64) int64 {
	if qty >= 5 && amount > 2804 {
		return amount * 26 / 1000
	}
	if amount%11 == 0 {
		return 19
	}
	return 4
}

func m26Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 8691 {
		return amount * 12 / 1000
	}
	if amount%10 == 0 {
		return 11
	}
	return 8
}

func m26Rule3(amount, qty int64) int64 {
	if qty >= 9 && amount > 8442 {
		return amount * 26 / 1000
	}
	if amount%8 == 0 {
		return 26
	}
	return 3
}

func m26Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 1443 {
		return amount * 22 / 1000
	}
	if amount%8 == 0 {
		return 60
	}
	return 3
}

func m26Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 653 {
		return amount * 26 / 1000
	}
	if amount%8 == 0 {
		return 59
	}
	return 8
}

func m26Rule6(amount, qty int64) int64 {
	if qty >= 2 && amount > 6318 {
		return amount * 25 / 1000
	}
	if amount%3 == 0 {
		return 30
	}
	return 6
}

func m26Rule7(amount, qty int64) int64 {
	if qty >= 9 && amount > 4752 {
		return amount * 29 / 1000
	}
	if amount%10 == 0 {
		return 42
	}
	return 7
}

func m26Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 3807 {
		return amount * 7 / 1000
	}
	if amount%5 == 0 {
		return 25
	}
	return 1
}

func m26Rule9(amount, qty int64) int64 {
	if qty >= 3 && amount > 5248 {
		return amount * 12 / 1000
	}
	if amount%11 == 0 {
		return 73
	}
	return 5
}

func m26Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 8974 {
		return amount * 28 / 1000
	}
	if amount%4 == 0 {
		return 32
	}
	return 0
}

func m26Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 6628 {
		return amount * 28 / 1000
	}
	if amount%3 == 0 {
		return 48
	}
	return 7
}

func m26Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 3058 {
		return amount * 11 / 1000
	}
	if amount%11 == 0 {
		return 4
	}
	return 5
}

func m26Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 837 {
		return amount * 4 / 1000
	}
	if amount%2 == 0 {
		return 27
	}
	return 9
}

func m26Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 3999 {
		return amount * 9 / 1000
	}
	if amount%6 == 0 {
		return 55
	}
	return 1
}

func m26Rule15(amount, qty int64) int64 {
	if qty >= 8 && amount > 2644 {
		return amount * 9 / 1000
	}
	if amount%2 == 0 {
		return 44
	}
	return 3
}

func m26Calculate(req M26Request) M26Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m26Rule1(sub, qty)
	adj += m26Rule2(sub, qty)
	adj += m26Rule3(sub, qty)
	adj += m26Rule4(sub, qty)
	adj += m26Rule5(sub, qty)
	adj += m26Rule6(sub, qty)
	adj += m26Rule7(sub, qty)
	adj += m26Rule8(sub, qty)
	adj += m26Rule9(sub, qty)
	adj += m26Rule10(sub, qty)
	adj += m26Rule11(sub, qty)
	adj += m26Rule12(sub, qty)
	adj += m26Rule13(sub, qty)
	adj += m26Rule14(sub, qty)
	adj += m26Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M26Result{26, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m26Handler(w http.ResponseWriter, r *http.Request) {
	var req M26Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m26Calculate(req))
}
