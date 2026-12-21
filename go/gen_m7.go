package main

import (
	"encoding/json"
	"net/http"
)

type M7Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M7Request struct {
	Customer string    `json:"customer"`
	Items    []M7Item `json:"items"`
}

type M7Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m7Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 4261 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 91
	}
	return 2
}

func m7Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 6194 {
		return amount * 2 / 1000
	}
	if amount%4 == 0 {
		return 2
	}
	return 1
}

func m7Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 7557 {
		return amount * 6 / 1000
	}
	if amount%2 == 0 {
		return 11
	}
	return 6
}

func m7Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 5119 {
		return amount * 20 / 1000
	}
	if amount%5 == 0 {
		return 89
	}
	return 4
}

func m7Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 8027 {
		return amount * 6 / 1000
	}
	if amount%4 == 0 {
		return 35
	}
	return 7
}

func m7Rule6(amount, qty int64) int64 {
	if qty >= 1 && amount > 4812 {
		return amount * 12 / 1000
	}
	if amount%7 == 0 {
		return 71
	}
	return 5
}

func m7Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 1064 {
		return amount * 29 / 1000
	}
	if amount%6 == 0 {
		return 28
	}
	return 5
}

func m7Rule8(amount, qty int64) int64 {
	if qty >= 3 && amount > 517 {
		return amount * 11 / 1000
	}
	if amount%8 == 0 {
		return 11
	}
	return 7
}

func m7Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 8737 {
		return amount * 21 / 1000
	}
	if amount%5 == 0 {
		return 32
	}
	return 8
}

func m7Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 1988 {
		return amount * 9 / 1000
	}
	if amount%3 == 0 {
		return 19
	}
	return 6
}

func m7Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 6954 {
		return amount * 1 / 1000
	}
	if amount%6 == 0 {
		return 39
	}
	return 3
}

func m7Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 3043 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 77
	}
	return 6
}

func m7Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 8596 {
		return amount * 5 / 1000
	}
	if amount%6 == 0 {
		return 93
	}
	return 9
}

func m7Rule14(amount, qty int64) int64 {
	if qty >= 3 && amount > 1217 {
		return amount * 27 / 1000
	}
	if amount%13 == 0 {
		return 66
	}
	return 6
}

func m7Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 2782 {
		return amount * 30 / 1000
	}
	if amount%10 == 0 {
		return 97
	}
	return 8
}

func m7Calculate(req M7Request) M7Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m7Rule1(sub, qty)
	adj += m7Rule2(sub, qty)
	adj += m7Rule3(sub, qty)
	adj += m7Rule4(sub, qty)
	adj += m7Rule5(sub, qty)
	adj += m7Rule6(sub, qty)
	adj += m7Rule7(sub, qty)
	adj += m7Rule8(sub, qty)
	adj += m7Rule9(sub, qty)
	adj += m7Rule10(sub, qty)
	adj += m7Rule11(sub, qty)
	adj += m7Rule12(sub, qty)
	adj += m7Rule13(sub, qty)
	adj += m7Rule14(sub, qty)
	adj += m7Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M7Result{7, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m7Handler(w http.ResponseWriter, r *http.Request) {
	var req M7Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m7Calculate(req))
}
