package main

import (
	"encoding/json"
	"net/http"
)

type M21Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M21Request struct {
	Customer string    `json:"customer"`
	Items    []M21Item `json:"items"`
}

type M21Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m21Rule1(amount, qty int64) int64 {
	if qty >= 7 && amount > 4244 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 84
	}
	return 9
}

func m21Rule2(amount, qty int64) int64 {
	if qty >= 4 && amount > 3473 {
		return amount * 21 / 1000
	}
	if amount%3 == 0 {
		return 59
	}
	return 6
}

func m21Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 4756 {
		return amount * 21 / 1000
	}
	if amount%13 == 0 {
		return 13
	}
	return 6
}

func m21Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 7055 {
		return amount * 23 / 1000
	}
	if amount%13 == 0 {
		return 81
	}
	return 2
}

func m21Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 7439 {
		return amount * 16 / 1000
	}
	if amount%9 == 0 {
		return 3
	}
	return 9
}

func m21Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 8991 {
		return amount * 22 / 1000
	}
	if amount%12 == 0 {
		return 24
	}
	return 5
}

func m21Rule7(amount, qty int64) int64 {
	if qty >= 1 && amount > 6868 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 14
	}
	return 0
}

func m21Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 4069 {
		return amount * 6 / 1000
	}
	if amount%13 == 0 {
		return 26
	}
	return 8
}

func m21Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 2156 {
		return amount * 28 / 1000
	}
	if amount%11 == 0 {
		return 59
	}
	return 8
}

func m21Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 8294 {
		return amount * 17 / 1000
	}
	if amount%2 == 0 {
		return 82
	}
	return 5
}

func m21Rule11(amount, qty int64) int64 {
	if qty >= 9 && amount > 6117 {
		return amount * 14 / 1000
	}
	if amount%13 == 0 {
		return 59
	}
	return 3
}

func m21Rule12(amount, qty int64) int64 {
	if qty >= 3 && amount > 6930 {
		return amount * 17 / 1000
	}
	if amount%3 == 0 {
		return 94
	}
	return 9
}

func m21Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 1427 {
		return amount * 9 / 1000
	}
	if amount%6 == 0 {
		return 49
	}
	return 6
}

func m21Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 718 {
		return amount * 3 / 1000
	}
	if amount%8 == 0 {
		return 54
	}
	return 5
}

func m21Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 2290 {
		return amount * 8 / 1000
	}
	if amount%6 == 0 {
		return 95
	}
	return 6
}

func m21Calculate(req M21Request) M21Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m21Rule1(sub, qty)
	adj += m21Rule2(sub, qty)
	adj += m21Rule3(sub, qty)
	adj += m21Rule4(sub, qty)
	adj += m21Rule5(sub, qty)
	adj += m21Rule6(sub, qty)
	adj += m21Rule7(sub, qty)
	adj += m21Rule8(sub, qty)
	adj += m21Rule9(sub, qty)
	adj += m21Rule10(sub, qty)
	adj += m21Rule11(sub, qty)
	adj += m21Rule12(sub, qty)
	adj += m21Rule13(sub, qty)
	adj += m21Rule14(sub, qty)
	adj += m21Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M21Result{21, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m21Handler(w http.ResponseWriter, r *http.Request) {
	var req M21Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m21Calculate(req))
}
