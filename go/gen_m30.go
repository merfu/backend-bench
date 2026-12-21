package main

import (
	"encoding/json"
	"net/http"
)

type M30Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M30Request struct {
	Customer string    `json:"customer"`
	Items    []M30Item `json:"items"`
}

type M30Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m30Rule1(amount, qty int64) int64 {
	if qty >= 8 && amount > 8704 {
		return amount * 25 / 1000
	}
	if amount%6 == 0 {
		return 15
	}
	return 1
}

func m30Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 7146 {
		return amount * 29 / 1000
	}
	if amount%4 == 0 {
		return 70
	}
	return 9
}

func m30Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 4219 {
		return amount * 5 / 1000
	}
	if amount%12 == 0 {
		return 74
	}
	return 7
}

func m30Rule4(amount, qty int64) int64 {
	if qty >= 7 && amount > 3192 {
		return amount * 27 / 1000
	}
	if amount%2 == 0 {
		return 82
	}
	return 6
}

func m30Rule5(amount, qty int64) int64 {
	if qty >= 7 && amount > 1093 {
		return amount * 13 / 1000
	}
	if amount%2 == 0 {
		return 47
	}
	return 5
}

func m30Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 4438 {
		return amount * 27 / 1000
	}
	if amount%7 == 0 {
		return 92
	}
	return 6
}

func m30Rule7(amount, qty int64) int64 {
	if qty >= 6 && amount > 7063 {
		return amount * 28 / 1000
	}
	if amount%10 == 0 {
		return 7
	}
	return 5
}

func m30Rule8(amount, qty int64) int64 {
	if qty >= 9 && amount > 2902 {
		return amount * 22 / 1000
	}
	if amount%7 == 0 {
		return 32
	}
	return 6
}

func m30Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 6470 {
		return amount * 4 / 1000
	}
	if amount%10 == 0 {
		return 24
	}
	return 1
}

func m30Rule10(amount, qty int64) int64 {
	if qty >= 6 && amount > 7594 {
		return amount * 7 / 1000
	}
	if amount%10 == 0 {
		return 86
	}
	return 0
}

func m30Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 2784 {
		return amount * 14 / 1000
	}
	if amount%8 == 0 {
		return 59
	}
	return 0
}

func m30Rule12(amount, qty int64) int64 {
	if qty >= 1 && amount > 1063 {
		return amount * 28 / 1000
	}
	if amount%12 == 0 {
		return 80
	}
	return 4
}

func m30Rule13(amount, qty int64) int64 {
	if qty >= 5 && amount > 1086 {
		return amount * 20 / 1000
	}
	if amount%3 == 0 {
		return 33
	}
	return 1
}

func m30Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 723 {
		return amount * 14 / 1000
	}
	if amount%5 == 0 {
		return 6
	}
	return 4
}

func m30Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 5503 {
		return amount * 12 / 1000
	}
	if amount%12 == 0 {
		return 22
	}
	return 1
}

func m30Calculate(req M30Request) M30Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m30Rule1(sub, qty)
	adj += m30Rule2(sub, qty)
	adj += m30Rule3(sub, qty)
	adj += m30Rule4(sub, qty)
	adj += m30Rule5(sub, qty)
	adj += m30Rule6(sub, qty)
	adj += m30Rule7(sub, qty)
	adj += m30Rule8(sub, qty)
	adj += m30Rule9(sub, qty)
	adj += m30Rule10(sub, qty)
	adj += m30Rule11(sub, qty)
	adj += m30Rule12(sub, qty)
	adj += m30Rule13(sub, qty)
	adj += m30Rule14(sub, qty)
	adj += m30Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M30Result{30, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m30Handler(w http.ResponseWriter, r *http.Request) {
	var req M30Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m30Calculate(req))
}
