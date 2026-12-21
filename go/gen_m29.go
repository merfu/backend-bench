package main

import (
	"encoding/json"
	"net/http"
)

type M29Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M29Request struct {
	Customer string    `json:"customer"`
	Items    []M29Item `json:"items"`
}

type M29Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m29Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 5546 {
		return amount * 7 / 1000
	}
	if amount%2 == 0 {
		return 9
	}
	return 8
}

func m29Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 1407 {
		return amount * 17 / 1000
	}
	if amount%7 == 0 {
		return 43
	}
	return 4
}

func m29Rule3(amount, qty int64) int64 {
	if qty >= 8 && amount > 1979 {
		return amount * 1 / 1000
	}
	if amount%8 == 0 {
		return 98
	}
	return 7
}

func m29Rule4(amount, qty int64) int64 {
	if qty >= 3 && amount > 4862 {
		return amount * 8 / 1000
	}
	if amount%4 == 0 {
		return 73
	}
	return 5
}

func m29Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 3178 {
		return amount * 23 / 1000
	}
	if amount%7 == 0 {
		return 74
	}
	return 9
}

func m29Rule6(amount, qty int64) int64 {
	if qty >= 1 && amount > 6335 {
		return amount * 17 / 1000
	}
	if amount%9 == 0 {
		return 67
	}
	return 1
}

func m29Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 6344 {
		return amount * 23 / 1000
	}
	if amount%5 == 0 {
		return 42
	}
	return 6
}

func m29Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 5276 {
		return amount * 28 / 1000
	}
	if amount%3 == 0 {
		return 94
	}
	return 7
}

func m29Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 8910 {
		return amount * 1 / 1000
	}
	if amount%10 == 0 {
		return 69
	}
	return 2
}

func m29Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 4490 {
		return amount * 3 / 1000
	}
	if amount%5 == 0 {
		return 80
	}
	return 2
}

func m29Rule11(amount, qty int64) int64 {
	if qty >= 3 && amount > 2182 {
		return amount * 10 / 1000
	}
	if amount%6 == 0 {
		return 72
	}
	return 0
}

func m29Rule12(amount, qty int64) int64 {
	if qty >= 1 && amount > 2080 {
		return amount * 30 / 1000
	}
	if amount%13 == 0 {
		return 95
	}
	return 3
}

func m29Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 789 {
		return amount * 27 / 1000
	}
	if amount%11 == 0 {
		return 82
	}
	return 9
}

func m29Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 4405 {
		return amount * 23 / 1000
	}
	if amount%9 == 0 {
		return 14
	}
	return 5
}

func m29Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 3432 {
		return amount * 2 / 1000
	}
	if amount%6 == 0 {
		return 16
	}
	return 7
}

func m29Calculate(req M29Request) M29Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m29Rule1(sub, qty)
	adj += m29Rule2(sub, qty)
	adj += m29Rule3(sub, qty)
	adj += m29Rule4(sub, qty)
	adj += m29Rule5(sub, qty)
	adj += m29Rule6(sub, qty)
	adj += m29Rule7(sub, qty)
	adj += m29Rule8(sub, qty)
	adj += m29Rule9(sub, qty)
	adj += m29Rule10(sub, qty)
	adj += m29Rule11(sub, qty)
	adj += m29Rule12(sub, qty)
	adj += m29Rule13(sub, qty)
	adj += m29Rule14(sub, qty)
	adj += m29Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M29Result{29, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m29Handler(w http.ResponseWriter, r *http.Request) {
	var req M29Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m29Calculate(req))
}
