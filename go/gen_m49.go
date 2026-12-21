package main

import (
	"encoding/json"
	"net/http"
)

type M49Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M49Request struct {
	Customer string    `json:"customer"`
	Items    []M49Item `json:"items"`
}

type M49Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m49Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 2744 {
		return amount * 28 / 1000
	}
	if amount%3 == 0 {
		return 77
	}
	return 7
}

func m49Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 732 {
		return amount * 30 / 1000
	}
	if amount%13 == 0 {
		return 72
	}
	return 2
}

func m49Rule3(amount, qty int64) int64 {
	if qty >= 8 && amount > 4117 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 87
	}
	return 4
}

func m49Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 3104 {
		return amount * 5 / 1000
	}
	if amount%13 == 0 {
		return 27
	}
	return 8
}

func m49Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 8129 {
		return amount * 4 / 1000
	}
	if amount%5 == 0 {
		return 12
	}
	return 0
}

func m49Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 4166 {
		return amount * 22 / 1000
	}
	if amount%6 == 0 {
		return 91
	}
	return 7
}

func m49Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 3036 {
		return amount * 28 / 1000
	}
	if amount%2 == 0 {
		return 90
	}
	return 2
}

func m49Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 3123 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 38
	}
	return 3
}

func m49Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 3022 {
		return amount * 10 / 1000
	}
	if amount%6 == 0 {
		return 42
	}
	return 8
}

func m49Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 2988 {
		return amount * 26 / 1000
	}
	if amount%12 == 0 {
		return 30
	}
	return 6
}

func m49Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 5867 {
		return amount * 13 / 1000
	}
	if amount%4 == 0 {
		return 83
	}
	return 4
}

func m49Rule12(amount, qty int64) int64 {
	if qty >= 4 && amount > 2033 {
		return amount * 7 / 1000
	}
	if amount%9 == 0 {
		return 20
	}
	return 2
}

func m49Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 5958 {
		return amount * 22 / 1000
	}
	if amount%8 == 0 {
		return 15
	}
	return 0
}

func m49Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 2500 {
		return amount * 22 / 1000
	}
	if amount%5 == 0 {
		return 84
	}
	return 8
}

func m49Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 1694 {
		return amount * 10 / 1000
	}
	if amount%9 == 0 {
		return 45
	}
	return 0
}

func m49Calculate(req M49Request) M49Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m49Rule1(sub, qty)
	adj += m49Rule2(sub, qty)
	adj += m49Rule3(sub, qty)
	adj += m49Rule4(sub, qty)
	adj += m49Rule5(sub, qty)
	adj += m49Rule6(sub, qty)
	adj += m49Rule7(sub, qty)
	adj += m49Rule8(sub, qty)
	adj += m49Rule9(sub, qty)
	adj += m49Rule10(sub, qty)
	adj += m49Rule11(sub, qty)
	adj += m49Rule12(sub, qty)
	adj += m49Rule13(sub, qty)
	adj += m49Rule14(sub, qty)
	adj += m49Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M49Result{49, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m49Handler(w http.ResponseWriter, r *http.Request) {
	var req M49Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m49Calculate(req))
}
