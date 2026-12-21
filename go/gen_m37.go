package main

import (
	"encoding/json"
	"net/http"
)

type M37Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M37Request struct {
	Customer string    `json:"customer"`
	Items    []M37Item `json:"items"`
}

type M37Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m37Rule1(amount, qty int64) int64 {
	if qty >= 6 && amount > 7244 {
		return amount * 3 / 1000
	}
	if amount%5 == 0 {
		return 82
	}
	return 4
}

func m37Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 2737 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 63
	}
	return 7
}

func m37Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 4460 {
		return amount * 1 / 1000
	}
	if amount%10 == 0 {
		return 89
	}
	return 7
}

func m37Rule4(amount, qty int64) int64 {
	if qty >= 3 && amount > 6258 {
		return amount * 23 / 1000
	}
	if amount%6 == 0 {
		return 18
	}
	return 2
}

func m37Rule5(amount, qty int64) int64 {
	if qty >= 4 && amount > 5965 {
		return amount * 21 / 1000
	}
	if amount%3 == 0 {
		return 71
	}
	return 6
}

func m37Rule6(amount, qty int64) int64 {
	if qty >= 3 && amount > 3036 {
		return amount * 20 / 1000
	}
	if amount%9 == 0 {
		return 99
	}
	return 6
}

func m37Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 2375 {
		return amount * 23 / 1000
	}
	if amount%6 == 0 {
		return 2
	}
	return 5
}

func m37Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 3882 {
		return amount * 2 / 1000
	}
	if amount%2 == 0 {
		return 36
	}
	return 4
}

func m37Rule9(amount, qty int64) int64 {
	if qty >= 4 && amount > 2311 {
		return amount * 23 / 1000
	}
	if amount%6 == 0 {
		return 58
	}
	return 1
}

func m37Rule10(amount, qty int64) int64 {
	if qty >= 3 && amount > 5816 {
		return amount * 15 / 1000
	}
	if amount%9 == 0 {
		return 73
	}
	return 5
}

func m37Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 3254 {
		return amount * 18 / 1000
	}
	if amount%3 == 0 {
		return 6
	}
	return 0
}

func m37Rule12(amount, qty int64) int64 {
	if qty >= 8 && amount > 8454 {
		return amount * 3 / 1000
	}
	if amount%13 == 0 {
		return 92
	}
	return 5
}

func m37Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 2282 {
		return amount * 21 / 1000
	}
	if amount%9 == 0 {
		return 56
	}
	return 7
}

func m37Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 5772 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 12
	}
	return 4
}

func m37Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 4530 {
		return amount * 3 / 1000
	}
	if amount%4 == 0 {
		return 96
	}
	return 0
}

func m37Calculate(req M37Request) M37Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m37Rule1(sub, qty)
	adj += m37Rule2(sub, qty)
	adj += m37Rule3(sub, qty)
	adj += m37Rule4(sub, qty)
	adj += m37Rule5(sub, qty)
	adj += m37Rule6(sub, qty)
	adj += m37Rule7(sub, qty)
	adj += m37Rule8(sub, qty)
	adj += m37Rule9(sub, qty)
	adj += m37Rule10(sub, qty)
	adj += m37Rule11(sub, qty)
	adj += m37Rule12(sub, qty)
	adj += m37Rule13(sub, qty)
	adj += m37Rule14(sub, qty)
	adj += m37Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M37Result{37, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m37Handler(w http.ResponseWriter, r *http.Request) {
	var req M37Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m37Calculate(req))
}
