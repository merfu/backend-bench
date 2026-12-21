package main

import (
	"encoding/json"
	"net/http"
)

type M13Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M13Request struct {
	Customer string    `json:"customer"`
	Items    []M13Item `json:"items"`
}

type M13Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m13Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 4368 {
		return amount * 11 / 1000
	}
	if amount%7 == 0 {
		return 59
	}
	return 5
}

func m13Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 8886 {
		return amount * 7 / 1000
	}
	if amount%8 == 0 {
		return 97
	}
	return 2
}

func m13Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 7180 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 5
	}
	return 7
}

func m13Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 5837 {
		return amount * 6 / 1000
	}
	if amount%8 == 0 {
		return 14
	}
	return 1
}

func m13Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 1877 {
		return amount * 7 / 1000
	}
	if amount%3 == 0 {
		return 54
	}
	return 7
}

func m13Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 3337 {
		return amount * 8 / 1000
	}
	if amount%4 == 0 {
		return 54
	}
	return 7
}

func m13Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 2485 {
		return amount * 25 / 1000
	}
	if amount%6 == 0 {
		return 38
	}
	return 4
}

func m13Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 6610 {
		return amount * 9 / 1000
	}
	if amount%13 == 0 {
		return 34
	}
	return 3
}

func m13Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 4553 {
		return amount * 6 / 1000
	}
	if amount%5 == 0 {
		return 31
	}
	return 2
}

func m13Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 3584 {
		return amount * 11 / 1000
	}
	if amount%3 == 0 {
		return 51
	}
	return 4
}

func m13Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 8812 {
		return amount * 17 / 1000
	}
	if amount%5 == 0 {
		return 84
	}
	return 1
}

func m13Rule12(amount, qty int64) int64 {
	if qty >= 8 && amount > 1106 {
		return amount * 4 / 1000
	}
	if amount%2 == 0 {
		return 61
	}
	return 3
}

func m13Rule13(amount, qty int64) int64 {
	if qty >= 8 && amount > 6625 {
		return amount * 2 / 1000
	}
	if amount%6 == 0 {
		return 30
	}
	return 1
}

func m13Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 3605 {
		return amount * 20 / 1000
	}
	if amount%11 == 0 {
		return 25
	}
	return 1
}

func m13Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 8899 {
		return amount * 28 / 1000
	}
	if amount%4 == 0 {
		return 58
	}
	return 9
}

func m13Calculate(req M13Request) M13Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m13Rule1(sub, qty)
	adj += m13Rule2(sub, qty)
	adj += m13Rule3(sub, qty)
	adj += m13Rule4(sub, qty)
	adj += m13Rule5(sub, qty)
	adj += m13Rule6(sub, qty)
	adj += m13Rule7(sub, qty)
	adj += m13Rule8(sub, qty)
	adj += m13Rule9(sub, qty)
	adj += m13Rule10(sub, qty)
	adj += m13Rule11(sub, qty)
	adj += m13Rule12(sub, qty)
	adj += m13Rule13(sub, qty)
	adj += m13Rule14(sub, qty)
	adj += m13Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M13Result{13, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m13Handler(w http.ResponseWriter, r *http.Request) {
	var req M13Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m13Calculate(req))
}
