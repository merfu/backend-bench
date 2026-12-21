package main

import (
	"encoding/json"
	"net/http"
)

type M5Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M5Request struct {
	Customer string    `json:"customer"`
	Items    []M5Item `json:"items"`
}

type M5Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m5Rule1(amount, qty int64) int64 {
	if qty >= 9 && amount > 1511 {
		return amount * 11 / 1000
	}
	if amount%12 == 0 {
		return 67
	}
	return 8
}

func m5Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 8405 {
		return amount * 26 / 1000
	}
	if amount%3 == 0 {
		return 72
	}
	return 0
}

func m5Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 3634 {
		return amount * 9 / 1000
	}
	if amount%2 == 0 {
		return 99
	}
	return 1
}

func m5Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 7908 {
		return amount * 18 / 1000
	}
	if amount%2 == 0 {
		return 98
	}
	return 1
}

func m5Rule5(amount, qty int64) int64 {
	if qty >= 8 && amount > 5834 {
		return amount * 20 / 1000
	}
	if amount%10 == 0 {
		return 78
	}
	return 8
}

func m5Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 5041 {
		return amount * 15 / 1000
	}
	if amount%10 == 0 {
		return 69
	}
	return 7
}

func m5Rule7(amount, qty int64) int64 {
	if qty >= 9 && amount > 4557 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 34
	}
	return 8
}

func m5Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 7832 {
		return amount * 5 / 1000
	}
	if amount%8 == 0 {
		return 16
	}
	return 6
}

func m5Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 5677 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 31
	}
	return 6
}

func m5Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 3984 {
		return amount * 22 / 1000
	}
	if amount%6 == 0 {
		return 16
	}
	return 2
}

func m5Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 2842 {
		return amount * 9 / 1000
	}
	if amount%4 == 0 {
		return 60
	}
	return 3
}

func m5Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 7025 {
		return amount * 29 / 1000
	}
	if amount%9 == 0 {
		return 21
	}
	return 3
}

func m5Rule13(amount, qty int64) int64 {
	if qty >= 3 && amount > 7570 {
		return amount * 17 / 1000
	}
	if amount%8 == 0 {
		return 44
	}
	return 6
}

func m5Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 6342 {
		return amount * 11 / 1000
	}
	if amount%3 == 0 {
		return 93
	}
	return 5
}

func m5Rule15(amount, qty int64) int64 {
	if qty >= 1 && amount > 6037 {
		return amount * 18 / 1000
	}
	if amount%9 == 0 {
		return 57
	}
	return 0
}

func m5Calculate(req M5Request) M5Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m5Rule1(sub, qty)
	adj += m5Rule2(sub, qty)
	adj += m5Rule3(sub, qty)
	adj += m5Rule4(sub, qty)
	adj += m5Rule5(sub, qty)
	adj += m5Rule6(sub, qty)
	adj += m5Rule7(sub, qty)
	adj += m5Rule8(sub, qty)
	adj += m5Rule9(sub, qty)
	adj += m5Rule10(sub, qty)
	adj += m5Rule11(sub, qty)
	adj += m5Rule12(sub, qty)
	adj += m5Rule13(sub, qty)
	adj += m5Rule14(sub, qty)
	adj += m5Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M5Result{5, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m5Handler(w http.ResponseWriter, r *http.Request) {
	var req M5Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m5Calculate(req))
}
