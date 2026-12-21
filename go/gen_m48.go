package main

import (
	"encoding/json"
	"net/http"
)

type M48Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M48Request struct {
	Customer string    `json:"customer"`
	Items    []M48Item `json:"items"`
}

type M48Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m48Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 3774 {
		return amount * 23 / 1000
	}
	if amount%7 == 0 {
		return 62
	}
	return 0
}

func m48Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 7347 {
		return amount * 27 / 1000
	}
	if amount%11 == 0 {
		return 18
	}
	return 6
}

func m48Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 2884 {
		return amount * 11 / 1000
	}
	if amount%7 == 0 {
		return 25
	}
	return 8
}

func m48Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 3549 {
		return amount * 18 / 1000
	}
	if amount%6 == 0 {
		return 67
	}
	return 4
}

func m48Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 5628 {
		return amount * 13 / 1000
	}
	if amount%6 == 0 {
		return 85
	}
	return 4
}

func m48Rule6(amount, qty int64) int64 {
	if qty >= 9 && amount > 6968 {
		return amount * 17 / 1000
	}
	if amount%8 == 0 {
		return 88
	}
	return 0
}

func m48Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 5488 {
		return amount * 8 / 1000
	}
	if amount%8 == 0 {
		return 56
	}
	return 8
}

func m48Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 5496 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 7
	}
	return 3
}

func m48Rule9(amount, qty int64) int64 {
	if qty >= 9 && amount > 6624 {
		return amount * 30 / 1000
	}
	if amount%9 == 0 {
		return 85
	}
	return 7
}

func m48Rule10(amount, qty int64) int64 {
	if qty >= 3 && amount > 6492 {
		return amount * 30 / 1000
	}
	if amount%7 == 0 {
		return 26
	}
	return 7
}

func m48Rule11(amount, qty int64) int64 {
	if qty >= 9 && amount > 1338 {
		return amount * 24 / 1000
	}
	if amount%7 == 0 {
		return 2
	}
	return 8
}

func m48Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 7199 {
		return amount * 19 / 1000
	}
	if amount%7 == 0 {
		return 5
	}
	return 4
}

func m48Rule13(amount, qty int64) int64 {
	if qty >= 4 && amount > 7694 {
		return amount * 10 / 1000
	}
	if amount%5 == 0 {
		return 91
	}
	return 3
}

func m48Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 7151 {
		return amount * 30 / 1000
	}
	if amount%13 == 0 {
		return 57
	}
	return 3
}

func m48Rule15(amount, qty int64) int64 {
	if qty >= 4 && amount > 1445 {
		return amount * 6 / 1000
	}
	if amount%8 == 0 {
		return 82
	}
	return 1
}

func m48Calculate(req M48Request) M48Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m48Rule1(sub, qty)
	adj += m48Rule2(sub, qty)
	adj += m48Rule3(sub, qty)
	adj += m48Rule4(sub, qty)
	adj += m48Rule5(sub, qty)
	adj += m48Rule6(sub, qty)
	adj += m48Rule7(sub, qty)
	adj += m48Rule8(sub, qty)
	adj += m48Rule9(sub, qty)
	adj += m48Rule10(sub, qty)
	adj += m48Rule11(sub, qty)
	adj += m48Rule12(sub, qty)
	adj += m48Rule13(sub, qty)
	adj += m48Rule14(sub, qty)
	adj += m48Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M48Result{48, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m48Handler(w http.ResponseWriter, r *http.Request) {
	var req M48Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m48Calculate(req))
}
