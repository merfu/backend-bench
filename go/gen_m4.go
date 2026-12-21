package main

import (
	"encoding/json"
	"net/http"
)

type M4Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M4Request struct {
	Customer string    `json:"customer"`
	Items    []M4Item `json:"items"`
}

type M4Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m4Rule1(amount, qty int64) int64 {
	if qty >= 2 && amount > 4112 {
		return amount * 4 / 1000
	}
	if amount%5 == 0 {
		return 61
	}
	return 3
}

func m4Rule2(amount, qty int64) int64 {
	if qty >= 6 && amount > 3848 {
		return amount * 16 / 1000
	}
	if amount%11 == 0 {
		return 79
	}
	return 0
}

func m4Rule3(amount, qty int64) int64 {
	if qty >= 8 && amount > 6136 {
		return amount * 26 / 1000
	}
	if amount%12 == 0 {
		return 11
	}
	return 1
}

func m4Rule4(amount, qty int64) int64 {
	if qty >= 7 && amount > 3765 {
		return amount * 16 / 1000
	}
	if amount%4 == 0 {
		return 56
	}
	return 5
}

func m4Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 6985 {
		return amount * 15 / 1000
	}
	if amount%8 == 0 {
		return 96
	}
	return 1
}

func m4Rule6(amount, qty int64) int64 {
	if qty >= 3 && amount > 3285 {
		return amount * 5 / 1000
	}
	if amount%2 == 0 {
		return 20
	}
	return 9
}

func m4Rule7(amount, qty int64) int64 {
	if qty >= 8 && amount > 2894 {
		return amount * 20 / 1000
	}
	if amount%11 == 0 {
		return 61
	}
	return 5
}

func m4Rule8(amount, qty int64) int64 {
	if qty >= 3 && amount > 2646 {
		return amount * 1 / 1000
	}
	if amount%2 == 0 {
		return 93
	}
	return 1
}

func m4Rule9(amount, qty int64) int64 {
	if qty >= 9 && amount > 2781 {
		return amount * 14 / 1000
	}
	if amount%5 == 0 {
		return 28
	}
	return 0
}

func m4Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 3986 {
		return amount * 10 / 1000
	}
	if amount%10 == 0 {
		return 31
	}
	return 9
}

func m4Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 4749 {
		return amount * 18 / 1000
	}
	if amount%8 == 0 {
		return 17
	}
	return 0
}

func m4Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 8006 {
		return amount * 22 / 1000
	}
	if amount%11 == 0 {
		return 67
	}
	return 6
}

func m4Rule13(amount, qty int64) int64 {
	if qty >= 9 && amount > 2642 {
		return amount * 18 / 1000
	}
	if amount%4 == 0 {
		return 68
	}
	return 8
}

func m4Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 7711 {
		return amount * 25 / 1000
	}
	if amount%4 == 0 {
		return 78
	}
	return 0
}

func m4Rule15(amount, qty int64) int64 {
	if qty >= 3 && amount > 3323 {
		return amount * 5 / 1000
	}
	if amount%9 == 0 {
		return 80
	}
	return 1
}

func m4Calculate(req M4Request) M4Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m4Rule1(sub, qty)
	adj += m4Rule2(sub, qty)
	adj += m4Rule3(sub, qty)
	adj += m4Rule4(sub, qty)
	adj += m4Rule5(sub, qty)
	adj += m4Rule6(sub, qty)
	adj += m4Rule7(sub, qty)
	adj += m4Rule8(sub, qty)
	adj += m4Rule9(sub, qty)
	adj += m4Rule10(sub, qty)
	adj += m4Rule11(sub, qty)
	adj += m4Rule12(sub, qty)
	adj += m4Rule13(sub, qty)
	adj += m4Rule14(sub, qty)
	adj += m4Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M4Result{4, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m4Handler(w http.ResponseWriter, r *http.Request) {
	var req M4Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m4Calculate(req))
}
