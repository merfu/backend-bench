package main

import (
	"encoding/json"
	"net/http"
)

type M11Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M11Request struct {
	Customer string    `json:"customer"`
	Items    []M11Item `json:"items"`
}

type M11Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m11Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 5477 {
		return amount * 5 / 1000
	}
	if amount%12 == 0 {
		return 33
	}
	return 8
}

func m11Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 2337 {
		return amount * 4 / 1000
	}
	if amount%3 == 0 {
		return 39
	}
	return 8
}

func m11Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 6858 {
		return amount * 9 / 1000
	}
	if amount%5 == 0 {
		return 77
	}
	return 0
}

func m11Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 5440 {
		return amount * 15 / 1000
	}
	if amount%6 == 0 {
		return 41
	}
	return 3
}

func m11Rule5(amount, qty int64) int64 {
	if qty >= 8 && amount > 4346 {
		return amount * 18 / 1000
	}
	if amount%5 == 0 {
		return 4
	}
	return 6
}

func m11Rule6(amount, qty int64) int64 {
	if qty >= 5 && amount > 1406 {
		return amount * 1 / 1000
	}
	if amount%5 == 0 {
		return 64
	}
	return 6
}

func m11Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 4714 {
		return amount * 8 / 1000
	}
	if amount%12 == 0 {
		return 55
	}
	return 5
}

func m11Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 8576 {
		return amount * 2 / 1000
	}
	if amount%13 == 0 {
		return 44
	}
	return 6
}

func m11Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 6993 {
		return amount * 7 / 1000
	}
	if amount%2 == 0 {
		return 38
	}
	return 8
}

func m11Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 3862 {
		return amount * 16 / 1000
	}
	if amount%5 == 0 {
		return 40
	}
	return 3
}

func m11Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 8120 {
		return amount * 8 / 1000
	}
	if amount%6 == 0 {
		return 98
	}
	return 4
}

func m11Rule12(amount, qty int64) int64 {
	if qty >= 2 && amount > 8622 {
		return amount * 20 / 1000
	}
	if amount%4 == 0 {
		return 29
	}
	return 7
}

func m11Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 1424 {
		return amount * 20 / 1000
	}
	if amount%4 == 0 {
		return 51
	}
	return 0
}

func m11Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 887 {
		return amount * 20 / 1000
	}
	if amount%4 == 0 {
		return 54
	}
	return 0
}

func m11Rule15(amount, qty int64) int64 {
	if qty >= 1 && amount > 3516 {
		return amount * 13 / 1000
	}
	if amount%9 == 0 {
		return 92
	}
	return 5
}

func m11Calculate(req M11Request) M11Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m11Rule1(sub, qty)
	adj += m11Rule2(sub, qty)
	adj += m11Rule3(sub, qty)
	adj += m11Rule4(sub, qty)
	adj += m11Rule5(sub, qty)
	adj += m11Rule6(sub, qty)
	adj += m11Rule7(sub, qty)
	adj += m11Rule8(sub, qty)
	adj += m11Rule9(sub, qty)
	adj += m11Rule10(sub, qty)
	adj += m11Rule11(sub, qty)
	adj += m11Rule12(sub, qty)
	adj += m11Rule13(sub, qty)
	adj += m11Rule14(sub, qty)
	adj += m11Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M11Result{11, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m11Handler(w http.ResponseWriter, r *http.Request) {
	var req M11Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m11Calculate(req))
}
