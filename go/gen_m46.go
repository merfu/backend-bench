package main

import (
	"encoding/json"
	"net/http"
)

type M46Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M46Request struct {
	Customer string    `json:"customer"`
	Items    []M46Item `json:"items"`
}

type M46Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m46Rule1(amount, qty int64) int64 {
	if qty >= 5 && amount > 5777 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 70
	}
	return 3
}

func m46Rule2(amount, qty int64) int64 {
	if qty >= 5 && amount > 4797 {
		return amount * 30 / 1000
	}
	if amount%9 == 0 {
		return 93
	}
	return 5
}

func m46Rule3(amount, qty int64) int64 {
	if qty >= 9 && amount > 8308 {
		return amount * 19 / 1000
	}
	if amount%5 == 0 {
		return 19
	}
	return 1
}

func m46Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 6465 {
		return amount * 17 / 1000
	}
	if amount%5 == 0 {
		return 68
	}
	return 2
}

func m46Rule5(amount, qty int64) int64 {
	if qty >= 6 && amount > 4409 {
		return amount * 22 / 1000
	}
	if amount%4 == 0 {
		return 20
	}
	return 7
}

func m46Rule6(amount, qty int64) int64 {
	if qty >= 3 && amount > 1208 {
		return amount * 11 / 1000
	}
	if amount%8 == 0 {
		return 47
	}
	return 6
}

func m46Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 7217 {
		return amount * 5 / 1000
	}
	if amount%13 == 0 {
		return 33
	}
	return 6
}

func m46Rule8(amount, qty int64) int64 {
	if qty >= 2 && amount > 6476 {
		return amount * 12 / 1000
	}
	if amount%12 == 0 {
		return 67
	}
	return 8
}

func m46Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 7918 {
		return amount * 22 / 1000
	}
	if amount%3 == 0 {
		return 36
	}
	return 6
}

func m46Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 7810 {
		return amount * 23 / 1000
	}
	if amount%3 == 0 {
		return 58
	}
	return 7
}

func m46Rule11(amount, qty int64) int64 {
	if qty >= 3 && amount > 8976 {
		return amount * 5 / 1000
	}
	if amount%2 == 0 {
		return 88
	}
	return 2
}

func m46Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 8508 {
		return amount * 17 / 1000
	}
	if amount%12 == 0 {
		return 31
	}
	return 9
}

func m46Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 6072 {
		return amount * 26 / 1000
	}
	if amount%8 == 0 {
		return 33
	}
	return 0
}

func m46Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 3790 {
		return amount * 1 / 1000
	}
	if amount%11 == 0 {
		return 34
	}
	return 0
}

func m46Rule15(amount, qty int64) int64 {
	if qty >= 3 && amount > 5522 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 36
	}
	return 5
}

func m46Calculate(req M46Request) M46Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m46Rule1(sub, qty)
	adj += m46Rule2(sub, qty)
	adj += m46Rule3(sub, qty)
	adj += m46Rule4(sub, qty)
	adj += m46Rule5(sub, qty)
	adj += m46Rule6(sub, qty)
	adj += m46Rule7(sub, qty)
	adj += m46Rule8(sub, qty)
	adj += m46Rule9(sub, qty)
	adj += m46Rule10(sub, qty)
	adj += m46Rule11(sub, qty)
	adj += m46Rule12(sub, qty)
	adj += m46Rule13(sub, qty)
	adj += m46Rule14(sub, qty)
	adj += m46Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M46Result{46, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m46Handler(w http.ResponseWriter, r *http.Request) {
	var req M46Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m46Calculate(req))
}
