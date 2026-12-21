package main

import (
	"encoding/json"
	"net/http"
)

type M20Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M20Request struct {
	Customer string    `json:"customer"`
	Items    []M20Item `json:"items"`
}

type M20Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m20Rule1(amount, qty int64) int64 {
	if qty >= 9 && amount > 8711 {
		return amount * 6 / 1000
	}
	if amount%8 == 0 {
		return 81
	}
	return 3
}

func m20Rule2(amount, qty int64) int64 {
	if qty >= 8 && amount > 2578 {
		return amount * 18 / 1000
	}
	if amount%11 == 0 {
		return 97
	}
	return 9
}

func m20Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 6209 {
		return amount * 19 / 1000
	}
	if amount%7 == 0 {
		return 67
	}
	return 2
}

func m20Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 5797 {
		return amount * 6 / 1000
	}
	if amount%9 == 0 {
		return 57
	}
	return 4
}

func m20Rule5(amount, qty int64) int64 {
	if qty >= 4 && amount > 2565 {
		return amount * 11 / 1000
	}
	if amount%9 == 0 {
		return 83
	}
	return 3
}

func m20Rule6(amount, qty int64) int64 {
	if qty >= 9 && amount > 3638 {
		return amount * 9 / 1000
	}
	if amount%6 == 0 {
		return 97
	}
	return 9
}

func m20Rule7(amount, qty int64) int64 {
	if qty >= 3 && amount > 3055 {
		return amount * 8 / 1000
	}
	if amount%13 == 0 {
		return 42
	}
	return 9
}

func m20Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 6211 {
		return amount * 6 / 1000
	}
	if amount%5 == 0 {
		return 42
	}
	return 3
}

func m20Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 2167 {
		return amount * 6 / 1000
	}
	if amount%12 == 0 {
		return 14
	}
	return 3
}

func m20Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 2973 {
		return amount * 5 / 1000
	}
	if amount%6 == 0 {
		return 94
	}
	return 4
}

func m20Rule11(amount, qty int64) int64 {
	if qty >= 7 && amount > 4986 {
		return amount * 7 / 1000
	}
	if amount%3 == 0 {
		return 82
	}
	return 1
}

func m20Rule12(amount, qty int64) int64 {
	if qty >= 5 && amount > 3882 {
		return amount * 29 / 1000
	}
	if amount%8 == 0 {
		return 60
	}
	return 0
}

func m20Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 7037 {
		return amount * 28 / 1000
	}
	if amount%8 == 0 {
		return 89
	}
	return 3
}

func m20Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 5353 {
		return amount * 15 / 1000
	}
	if amount%2 == 0 {
		return 19
	}
	return 4
}

func m20Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 590 {
		return amount * 24 / 1000
	}
	if amount%5 == 0 {
		return 56
	}
	return 9
}

func m20Calculate(req M20Request) M20Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m20Rule1(sub, qty)
	adj += m20Rule2(sub, qty)
	adj += m20Rule3(sub, qty)
	adj += m20Rule4(sub, qty)
	adj += m20Rule5(sub, qty)
	adj += m20Rule6(sub, qty)
	adj += m20Rule7(sub, qty)
	adj += m20Rule8(sub, qty)
	adj += m20Rule9(sub, qty)
	adj += m20Rule10(sub, qty)
	adj += m20Rule11(sub, qty)
	adj += m20Rule12(sub, qty)
	adj += m20Rule13(sub, qty)
	adj += m20Rule14(sub, qty)
	adj += m20Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M20Result{20, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m20Handler(w http.ResponseWriter, r *http.Request) {
	var req M20Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m20Calculate(req))
}
