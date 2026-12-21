package main

import (
	"encoding/json"
	"net/http"
)

type M41Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M41Request struct {
	Customer string    `json:"customer"`
	Items    []M41Item `json:"items"`
}

type M41Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m41Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 3963 {
		return amount * 6 / 1000
	}
	if amount%7 == 0 {
		return 94
	}
	return 7
}

func m41Rule2(amount, qty int64) int64 {
	if qty >= 6 && amount > 8174 {
		return amount * 13 / 1000
	}
	if amount%7 == 0 {
		return 41
	}
	return 0
}

func m41Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 8420 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 3
	}
	return 3
}

func m41Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 1243 {
		return amount * 21 / 1000
	}
	if amount%4 == 0 {
		return 94
	}
	return 2
}

func m41Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 6798 {
		return amount * 9 / 1000
	}
	if amount%3 == 0 {
		return 65
	}
	return 4
}

func m41Rule6(amount, qty int64) int64 {
	if qty >= 6 && amount > 2778 {
		return amount * 23 / 1000
	}
	if amount%2 == 0 {
		return 72
	}
	return 1
}

func m41Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 7483 {
		return amount * 21 / 1000
	}
	if amount%11 == 0 {
		return 82
	}
	return 1
}

func m41Rule8(amount, qty int64) int64 {
	if qty >= 6 && amount > 5113 {
		return amount * 26 / 1000
	}
	if amount%5 == 0 {
		return 19
	}
	return 1
}

func m41Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 6095 {
		return amount * 24 / 1000
	}
	if amount%7 == 0 {
		return 66
	}
	return 3
}

func m41Rule10(amount, qty int64) int64 {
	if qty >= 6 && amount > 7151 {
		return amount * 11 / 1000
	}
	if amount%2 == 0 {
		return 91
	}
	return 5
}

func m41Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 8388 {
		return amount * 17 / 1000
	}
	if amount%7 == 0 {
		return 32
	}
	return 3
}

func m41Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 2970 {
		return amount * 5 / 1000
	}
	if amount%5 == 0 {
		return 1
	}
	return 7
}

func m41Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 7799 {
		return amount * 13 / 1000
	}
	if amount%11 == 0 {
		return 99
	}
	return 4
}

func m41Rule14(amount, qty int64) int64 {
	if qty >= 3 && amount > 1586 {
		return amount * 5 / 1000
	}
	if amount%6 == 0 {
		return 93
	}
	return 4
}

func m41Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 6078 {
		return amount * 3 / 1000
	}
	if amount%5 == 0 {
		return 75
	}
	return 1
}

func m41Calculate(req M41Request) M41Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m41Rule1(sub, qty)
	adj += m41Rule2(sub, qty)
	adj += m41Rule3(sub, qty)
	adj += m41Rule4(sub, qty)
	adj += m41Rule5(sub, qty)
	adj += m41Rule6(sub, qty)
	adj += m41Rule7(sub, qty)
	adj += m41Rule8(sub, qty)
	adj += m41Rule9(sub, qty)
	adj += m41Rule10(sub, qty)
	adj += m41Rule11(sub, qty)
	adj += m41Rule12(sub, qty)
	adj += m41Rule13(sub, qty)
	adj += m41Rule14(sub, qty)
	adj += m41Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M41Result{41, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m41Handler(w http.ResponseWriter, r *http.Request) {
	var req M41Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m41Calculate(req))
}
