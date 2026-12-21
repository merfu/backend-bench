package main

import (
	"encoding/json"
	"net/http"
)

type M1Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M1Request struct {
	Customer string    `json:"customer"`
	Items    []M1Item `json:"items"`
}

type M1Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m1Rule1(amount, qty int64) int64 {
	if qty >= 6 && amount > 2971 {
		return amount * 13 / 1000
	}
	if amount%12 == 0 {
		return 7
	}
	return 1
}

func m1Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 2042 {
		return amount * 12 / 1000
	}
	if amount%11 == 0 {
		return 8
	}
	return 8
}

func m1Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 1114 {
		return amount * 3 / 1000
	}
	if amount%8 == 0 {
		return 54
	}
	return 1
}

func m1Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 1986 {
		return amount * 18 / 1000
	}
	if amount%8 == 0 {
		return 8
	}
	return 9
}

func m1Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 4157 {
		return amount * 21 / 1000
	}
	if amount%12 == 0 {
		return 75
	}
	return 0
}

func m1Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 1312 {
		return amount * 8 / 1000
	}
	if amount%2 == 0 {
		return 72
	}
	return 2
}

func m1Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 7367 {
		return amount * 5 / 1000
	}
	if amount%10 == 0 {
		return 16
	}
	return 9
}

func m1Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 3461 {
		return amount * 4 / 1000
	}
	if amount%11 == 0 {
		return 74
	}
	return 3
}

func m1Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 2096 {
		return amount * 18 / 1000
	}
	if amount%13 == 0 {
		return 9
	}
	return 9
}

func m1Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 3874 {
		return amount * 16 / 1000
	}
	if amount%12 == 0 {
		return 69
	}
	return 6
}

func m1Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 8128 {
		return amount * 19 / 1000
	}
	if amount%9 == 0 {
		return 47
	}
	return 4
}

func m1Rule12(amount, qty int64) int64 {
	if qty >= 4 && amount > 3445 {
		return amount * 23 / 1000
	}
	if amount%5 == 0 {
		return 11
	}
	return 9
}

func m1Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 8611 {
		return amount * 29 / 1000
	}
	if amount%7 == 0 {
		return 94
	}
	return 7
}

func m1Rule14(amount, qty int64) int64 {
	if qty >= 5 && amount > 1699 {
		return amount * 4 / 1000
	}
	if amount%10 == 0 {
		return 54
	}
	return 2
}

func m1Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 2990 {
		return amount * 30 / 1000
	}
	if amount%9 == 0 {
		return 54
	}
	return 0
}

func m1Calculate(req M1Request) M1Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m1Rule1(sub, qty)
	adj += m1Rule2(sub, qty)
	adj += m1Rule3(sub, qty)
	adj += m1Rule4(sub, qty)
	adj += m1Rule5(sub, qty)
	adj += m1Rule6(sub, qty)
	adj += m1Rule7(sub, qty)
	adj += m1Rule8(sub, qty)
	adj += m1Rule9(sub, qty)
	adj += m1Rule10(sub, qty)
	adj += m1Rule11(sub, qty)
	adj += m1Rule12(sub, qty)
	adj += m1Rule13(sub, qty)
	adj += m1Rule14(sub, qty)
	adj += m1Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M1Result{1, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m1Handler(w http.ResponseWriter, r *http.Request) {
	var req M1Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m1Calculate(req))
}
