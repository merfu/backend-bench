package main

import (
	"encoding/json"
	"net/http"
)

type M43Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M43Request struct {
	Customer string    `json:"customer"`
	Items    []M43Item `json:"items"`
}

type M43Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m43Rule1(amount, qty int64) int64 {
	if qty >= 9 && amount > 1972 {
		return amount * 12 / 1000
	}
	if amount%7 == 0 {
		return 55
	}
	return 5
}

func m43Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 3013 {
		return amount * 22 / 1000
	}
	if amount%11 == 0 {
		return 74
	}
	return 5
}

func m43Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 4724 {
		return amount * 27 / 1000
	}
	if amount%13 == 0 {
		return 62
	}
	return 0
}

func m43Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 7924 {
		return amount * 18 / 1000
	}
	if amount%6 == 0 {
		return 47
	}
	return 8
}

func m43Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 4988 {
		return amount * 5 / 1000
	}
	if amount%6 == 0 {
		return 2
	}
	return 8
}

func m43Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 2134 {
		return amount * 21 / 1000
	}
	if amount%7 == 0 {
		return 20
	}
	return 3
}

func m43Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 1973 {
		return amount * 30 / 1000
	}
	if amount%2 == 0 {
		return 80
	}
	return 2
}

func m43Rule8(amount, qty int64) int64 {
	if qty >= 2 && amount > 1485 {
		return amount * 18 / 1000
	}
	if amount%10 == 0 {
		return 27
	}
	return 8
}

func m43Rule9(amount, qty int64) int64 {
	if qty >= 3 && amount > 4745 {
		return amount * 20 / 1000
	}
	if amount%7 == 0 {
		return 95
	}
	return 2
}

func m43Rule10(amount, qty int64) int64 {
	if qty >= 3 && amount > 3155 {
		return amount * 17 / 1000
	}
	if amount%2 == 0 {
		return 45
	}
	return 3
}

func m43Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 8674 {
		return amount * 7 / 1000
	}
	if amount%12 == 0 {
		return 45
	}
	return 6
}

func m43Rule12(amount, qty int64) int64 {
	if qty >= 8 && amount > 3974 {
		return amount * 11 / 1000
	}
	if amount%2 == 0 {
		return 14
	}
	return 0
}

func m43Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 7083 {
		return amount * 22 / 1000
	}
	if amount%7 == 0 {
		return 8
	}
	return 3
}

func m43Rule14(amount, qty int64) int64 {
	if qty >= 7 && amount > 7216 {
		return amount * 30 / 1000
	}
	if amount%8 == 0 {
		return 85
	}
	return 3
}

func m43Rule15(amount, qty int64) int64 {
	if qty >= 1 && amount > 4627 {
		return amount * 1 / 1000
	}
	if amount%6 == 0 {
		return 91
	}
	return 6
}

func m43Calculate(req M43Request) M43Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m43Rule1(sub, qty)
	adj += m43Rule2(sub, qty)
	adj += m43Rule3(sub, qty)
	adj += m43Rule4(sub, qty)
	adj += m43Rule5(sub, qty)
	adj += m43Rule6(sub, qty)
	adj += m43Rule7(sub, qty)
	adj += m43Rule8(sub, qty)
	adj += m43Rule9(sub, qty)
	adj += m43Rule10(sub, qty)
	adj += m43Rule11(sub, qty)
	adj += m43Rule12(sub, qty)
	adj += m43Rule13(sub, qty)
	adj += m43Rule14(sub, qty)
	adj += m43Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M43Result{43, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m43Handler(w http.ResponseWriter, r *http.Request) {
	var req M43Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m43Calculate(req))
}
