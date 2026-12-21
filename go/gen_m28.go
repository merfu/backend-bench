package main

import (
	"encoding/json"
	"net/http"
)

type M28Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M28Request struct {
	Customer string    `json:"customer"`
	Items    []M28Item `json:"items"`
}

type M28Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m28Rule1(amount, qty int64) int64 {
	if qty >= 6 && amount > 2839 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 95
	}
	return 0
}

func m28Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 7895 {
		return amount * 18 / 1000
	}
	if amount%4 == 0 {
		return 57
	}
	return 2
}

func m28Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 7352 {
		return amount * 14 / 1000
	}
	if amount%5 == 0 {
		return 20
	}
	return 0
}

func m28Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 5358 {
		return amount * 11 / 1000
	}
	if amount%4 == 0 {
		return 34
	}
	return 7
}

func m28Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 5711 {
		return amount * 15 / 1000
	}
	if amount%9 == 0 {
		return 15
	}
	return 2
}

func m28Rule6(amount, qty int64) int64 {
	if qty >= 9 && amount > 1431 {
		return amount * 21 / 1000
	}
	if amount%12 == 0 {
		return 28
	}
	return 8
}

func m28Rule7(amount, qty int64) int64 {
	if qty >= 8 && amount > 5189 {
		return amount * 4 / 1000
	}
	if amount%6 == 0 {
		return 97
	}
	return 3
}

func m28Rule8(amount, qty int64) int64 {
	if qty >= 6 && amount > 7578 {
		return amount * 9 / 1000
	}
	if amount%5 == 0 {
		return 31
	}
	return 1
}

func m28Rule9(amount, qty int64) int64 {
	if qty >= 7 && amount > 5241 {
		return amount * 14 / 1000
	}
	if amount%4 == 0 {
		return 8
	}
	return 4
}

func m28Rule10(amount, qty int64) int64 {
	if qty >= 3 && amount > 762 {
		return amount * 15 / 1000
	}
	if amount%10 == 0 {
		return 44
	}
	return 8
}

func m28Rule11(amount, qty int64) int64 {
	if qty >= 3 && amount > 7758 {
		return amount * 1 / 1000
	}
	if amount%10 == 0 {
		return 37
	}
	return 2
}

func m28Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 7631 {
		return amount * 2 / 1000
	}
	if amount%8 == 0 {
		return 28
	}
	return 4
}

func m28Rule13(amount, qty int64) int64 {
	if qty >= 3 && amount > 2762 {
		return amount * 27 / 1000
	}
	if amount%4 == 0 {
		return 67
	}
	return 3
}

func m28Rule14(amount, qty int64) int64 {
	if qty >= 3 && amount > 3722 {
		return amount * 20 / 1000
	}
	if amount%3 == 0 {
		return 12
	}
	return 9
}

func m28Rule15(amount, qty int64) int64 {
	if qty >= 8 && amount > 4987 {
		return amount * 6 / 1000
	}
	if amount%5 == 0 {
		return 18
	}
	return 9
}

func m28Calculate(req M28Request) M28Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m28Rule1(sub, qty)
	adj += m28Rule2(sub, qty)
	adj += m28Rule3(sub, qty)
	adj += m28Rule4(sub, qty)
	adj += m28Rule5(sub, qty)
	adj += m28Rule6(sub, qty)
	adj += m28Rule7(sub, qty)
	adj += m28Rule8(sub, qty)
	adj += m28Rule9(sub, qty)
	adj += m28Rule10(sub, qty)
	adj += m28Rule11(sub, qty)
	adj += m28Rule12(sub, qty)
	adj += m28Rule13(sub, qty)
	adj += m28Rule14(sub, qty)
	adj += m28Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M28Result{28, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m28Handler(w http.ResponseWriter, r *http.Request) {
	var req M28Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m28Calculate(req))
}
