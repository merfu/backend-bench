package main

import (
	"encoding/json"
	"net/http"
)

type M9Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M9Request struct {
	Customer string    `json:"customer"`
	Items    []M9Item `json:"items"`
}

type M9Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m9Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 8835 {
		return amount * 9 / 1000
	}
	if amount%3 == 0 {
		return 91
	}
	return 5
}

func m9Rule2(amount, qty int64) int64 {
	if qty >= 4 && amount > 8657 {
		return amount * 29 / 1000
	}
	if amount%9 == 0 {
		return 51
	}
	return 0
}

func m9Rule3(amount, qty int64) int64 {
	if qty >= 3 && amount > 558 {
		return amount * 16 / 1000
	}
	if amount%12 == 0 {
		return 58
	}
	return 6
}

func m9Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 2805 {
		return amount * 14 / 1000
	}
	if amount%7 == 0 {
		return 49
	}
	return 5
}

func m9Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 5928 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 97
	}
	return 5
}

func m9Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 2466 {
		return amount * 30 / 1000
	}
	if amount%5 == 0 {
		return 92
	}
	return 0
}

func m9Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 4648 {
		return amount * 12 / 1000
	}
	if amount%3 == 0 {
		return 51
	}
	return 6
}

func m9Rule8(amount, qty int64) int64 {
	if qty >= 2 && amount > 6409 {
		return amount * 30 / 1000
	}
	if amount%8 == 0 {
		return 97
	}
	return 4
}

func m9Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 5097 {
		return amount * 4 / 1000
	}
	if amount%2 == 0 {
		return 85
	}
	return 4
}

func m9Rule10(amount, qty int64) int64 {
	if qty >= 3 && amount > 4584 {
		return amount * 9 / 1000
	}
	if amount%8 == 0 {
		return 66
	}
	return 5
}

func m9Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 6616 {
		return amount * 26 / 1000
	}
	if amount%8 == 0 {
		return 4
	}
	return 6
}

func m9Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 3833 {
		return amount * 24 / 1000
	}
	if amount%3 == 0 {
		return 7
	}
	return 6
}

func m9Rule13(amount, qty int64) int64 {
	if qty >= 8 && amount > 2770 {
		return amount * 21 / 1000
	}
	if amount%6 == 0 {
		return 63
	}
	return 0
}

func m9Rule14(amount, qty int64) int64 {
	if qty >= 9 && amount > 2585 {
		return amount * 6 / 1000
	}
	if amount%9 == 0 {
		return 54
	}
	return 5
}

func m9Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 5378 {
		return amount * 9 / 1000
	}
	if amount%13 == 0 {
		return 95
	}
	return 4
}

func m9Calculate(req M9Request) M9Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m9Rule1(sub, qty)
	adj += m9Rule2(sub, qty)
	adj += m9Rule3(sub, qty)
	adj += m9Rule4(sub, qty)
	adj += m9Rule5(sub, qty)
	adj += m9Rule6(sub, qty)
	adj += m9Rule7(sub, qty)
	adj += m9Rule8(sub, qty)
	adj += m9Rule9(sub, qty)
	adj += m9Rule10(sub, qty)
	adj += m9Rule11(sub, qty)
	adj += m9Rule12(sub, qty)
	adj += m9Rule13(sub, qty)
	adj += m9Rule14(sub, qty)
	adj += m9Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M9Result{9, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m9Handler(w http.ResponseWriter, r *http.Request) {
	var req M9Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m9Calculate(req))
}
