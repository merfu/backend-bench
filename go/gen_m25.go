package main

import (
	"encoding/json"
	"net/http"
)

type M25Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M25Request struct {
	Customer string    `json:"customer"`
	Items    []M25Item `json:"items"`
}

type M25Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m25Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 5012 {
		return amount * 24 / 1000
	}
	if amount%11 == 0 {
		return 32
	}
	return 7
}

func m25Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 1321 {
		return amount * 12 / 1000
	}
	if amount%13 == 0 {
		return 92
	}
	return 2
}

func m25Rule3(amount, qty int64) int64 {
	if qty >= 2 && amount > 5302 {
		return amount * 21 / 1000
	}
	if amount%10 == 0 {
		return 91
	}
	return 7
}

func m25Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 4662 {
		return amount * 30 / 1000
	}
	if amount%2 == 0 {
		return 92
	}
	return 0
}

func m25Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 1492 {
		return amount * 1 / 1000
	}
	if amount%12 == 0 {
		return 88
	}
	return 9
}

func m25Rule6(amount, qty int64) int64 {
	if qty >= 2 && amount > 6872 {
		return amount * 10 / 1000
	}
	if amount%6 == 0 {
		return 94
	}
	return 9
}

func m25Rule7(amount, qty int64) int64 {
	if qty >= 3 && amount > 8468 {
		return amount * 20 / 1000
	}
	if amount%2 == 0 {
		return 41
	}
	return 5
}

func m25Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 8197 {
		return amount * 22 / 1000
	}
	if amount%4 == 0 {
		return 19
	}
	return 1
}

func m25Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 3187 {
		return amount * 21 / 1000
	}
	if amount%8 == 0 {
		return 62
	}
	return 6
}

func m25Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 4956 {
		return amount * 26 / 1000
	}
	if amount%11 == 0 {
		return 43
	}
	return 4
}

func m25Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 1493 {
		return amount * 20 / 1000
	}
	if amount%12 == 0 {
		return 91
	}
	return 9
}

func m25Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 753 {
		return amount * 27 / 1000
	}
	if amount%4 == 0 {
		return 77
	}
	return 4
}

func m25Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 4532 {
		return amount * 13 / 1000
	}
	if amount%8 == 0 {
		return 88
	}
	return 6
}

func m25Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 7893 {
		return amount * 10 / 1000
	}
	if amount%13 == 0 {
		return 1
	}
	return 5
}

func m25Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 4891 {
		return amount * 14 / 1000
	}
	if amount%4 == 0 {
		return 76
	}
	return 0
}

func m25Calculate(req M25Request) M25Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m25Rule1(sub, qty)
	adj += m25Rule2(sub, qty)
	adj += m25Rule3(sub, qty)
	adj += m25Rule4(sub, qty)
	adj += m25Rule5(sub, qty)
	adj += m25Rule6(sub, qty)
	adj += m25Rule7(sub, qty)
	adj += m25Rule8(sub, qty)
	adj += m25Rule9(sub, qty)
	adj += m25Rule10(sub, qty)
	adj += m25Rule11(sub, qty)
	adj += m25Rule12(sub, qty)
	adj += m25Rule13(sub, qty)
	adj += m25Rule14(sub, qty)
	adj += m25Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M25Result{25, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m25Handler(w http.ResponseWriter, r *http.Request) {
	var req M25Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m25Calculate(req))
}
