package main

import (
	"encoding/json"
	"net/http"
)

type M44Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M44Request struct {
	Customer string    `json:"customer"`
	Items    []M44Item `json:"items"`
}

type M44Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m44Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 4290 {
		return amount * 12 / 1000
	}
	if amount%5 == 0 {
		return 42
	}
	return 6
}

func m44Rule2(amount, qty int64) int64 {
	if qty >= 5 && amount > 5389 {
		return amount * 29 / 1000
	}
	if amount%9 == 0 {
		return 28
	}
	return 9
}

func m44Rule3(amount, qty int64) int64 {
	if qty >= 3 && amount > 8321 {
		return amount * 28 / 1000
	}
	if amount%6 == 0 {
		return 97
	}
	return 2
}

func m44Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 5129 {
		return amount * 3 / 1000
	}
	if amount%7 == 0 {
		return 1
	}
	return 7
}

func m44Rule5(amount, qty int64) int64 {
	if qty >= 4 && amount > 3147 {
		return amount * 11 / 1000
	}
	if amount%12 == 0 {
		return 79
	}
	return 9
}

func m44Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 3974 {
		return amount * 19 / 1000
	}
	if amount%2 == 0 {
		return 27
	}
	return 5
}

func m44Rule7(amount, qty int64) int64 {
	if qty >= 1 && amount > 7693 {
		return amount * 6 / 1000
	}
	if amount%8 == 0 {
		return 18
	}
	return 4
}

func m44Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 2327 {
		return amount * 5 / 1000
	}
	if amount%2 == 0 {
		return 18
	}
	return 4
}

func m44Rule9(amount, qty int64) int64 {
	if qty >= 3 && amount > 8735 {
		return amount * 24 / 1000
	}
	if amount%7 == 0 {
		return 13
	}
	return 2
}

func m44Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 7007 {
		return amount * 3 / 1000
	}
	if amount%8 == 0 {
		return 44
	}
	return 6
}

func m44Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 1039 {
		return amount * 19 / 1000
	}
	if amount%5 == 0 {
		return 26
	}
	return 0
}

func m44Rule12(amount, qty int64) int64 {
	if qty >= 1 && amount > 2709 {
		return amount * 17 / 1000
	}
	if amount%11 == 0 {
		return 30
	}
	return 9
}

func m44Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 2218 {
		return amount * 24 / 1000
	}
	if amount%2 == 0 {
		return 7
	}
	return 5
}

func m44Rule14(amount, qty int64) int64 {
	if qty >= 2 && amount > 2307 {
		return amount * 4 / 1000
	}
	if amount%9 == 0 {
		return 18
	}
	return 8
}

func m44Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 542 {
		return amount * 6 / 1000
	}
	if amount%5 == 0 {
		return 88
	}
	return 8
}

func m44Calculate(req M44Request) M44Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m44Rule1(sub, qty)
	adj += m44Rule2(sub, qty)
	adj += m44Rule3(sub, qty)
	adj += m44Rule4(sub, qty)
	adj += m44Rule5(sub, qty)
	adj += m44Rule6(sub, qty)
	adj += m44Rule7(sub, qty)
	adj += m44Rule8(sub, qty)
	adj += m44Rule9(sub, qty)
	adj += m44Rule10(sub, qty)
	adj += m44Rule11(sub, qty)
	adj += m44Rule12(sub, qty)
	adj += m44Rule13(sub, qty)
	adj += m44Rule14(sub, qty)
	adj += m44Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M44Result{44, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m44Handler(w http.ResponseWriter, r *http.Request) {
	var req M44Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m44Calculate(req))
}
