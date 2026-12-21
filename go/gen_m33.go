package main

import (
	"encoding/json"
	"net/http"
)

type M33Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M33Request struct {
	Customer string    `json:"customer"`
	Items    []M33Item `json:"items"`
}

type M33Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m33Rule1(amount, qty int64) int64 {
	if qty >= 7 && amount > 7711 {
		return amount * 25 / 1000
	}
	if amount%11 == 0 {
		return 76
	}
	return 5
}

func m33Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 2011 {
		return amount * 6 / 1000
	}
	if amount%7 == 0 {
		return 41
	}
	return 5
}

func m33Rule3(amount, qty int64) int64 {
	if qty >= 2 && amount > 5589 {
		return amount * 17 / 1000
	}
	if amount%4 == 0 {
		return 15
	}
	return 4
}

func m33Rule4(amount, qty int64) int64 {
	if qty >= 6 && amount > 8837 {
		return amount * 29 / 1000
	}
	if amount%8 == 0 {
		return 81
	}
	return 2
}

func m33Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 5250 {
		return amount * 27 / 1000
	}
	if amount%10 == 0 {
		return 27
	}
	return 8
}

func m33Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 7254 {
		return amount * 6 / 1000
	}
	if amount%2 == 0 {
		return 81
	}
	return 9
}

func m33Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 6286 {
		return amount * 19 / 1000
	}
	if amount%12 == 0 {
		return 82
	}
	return 0
}

func m33Rule8(amount, qty int64) int64 {
	if qty >= 7 && amount > 675 {
		return amount * 26 / 1000
	}
	if amount%2 == 0 {
		return 40
	}
	return 8
}

func m33Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 5488 {
		return amount * 13 / 1000
	}
	if amount%3 == 0 {
		return 76
	}
	return 0
}

func m33Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 3721 {
		return amount * 6 / 1000
	}
	if amount%9 == 0 {
		return 99
	}
	return 8
}

func m33Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 8926 {
		return amount * 5 / 1000
	}
	if amount%11 == 0 {
		return 26
	}
	return 6
}

func m33Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 2881 {
		return amount * 6 / 1000
	}
	if amount%10 == 0 {
		return 98
	}
	return 8
}

func m33Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 975 {
		return amount * 4 / 1000
	}
	if amount%3 == 0 {
		return 22
	}
	return 8
}

func m33Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 8159 {
		return amount * 20 / 1000
	}
	if amount%8 == 0 {
		return 8
	}
	return 0
}

func m33Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 2858 {
		return amount * 23 / 1000
	}
	if amount%5 == 0 {
		return 46
	}
	return 4
}

func m33Calculate(req M33Request) M33Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m33Rule1(sub, qty)
	adj += m33Rule2(sub, qty)
	adj += m33Rule3(sub, qty)
	adj += m33Rule4(sub, qty)
	adj += m33Rule5(sub, qty)
	adj += m33Rule6(sub, qty)
	adj += m33Rule7(sub, qty)
	adj += m33Rule8(sub, qty)
	adj += m33Rule9(sub, qty)
	adj += m33Rule10(sub, qty)
	adj += m33Rule11(sub, qty)
	adj += m33Rule12(sub, qty)
	adj += m33Rule13(sub, qty)
	adj += m33Rule14(sub, qty)
	adj += m33Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M33Result{33, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m33Handler(w http.ResponseWriter, r *http.Request) {
	var req M33Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m33Calculate(req))
}
