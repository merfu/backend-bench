package main

import (
	"encoding/json"
	"net/http"
)

type M36Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M36Request struct {
	Customer string    `json:"customer"`
	Items    []M36Item `json:"items"`
}

type M36Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m36Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 7062 {
		return amount * 12 / 1000
	}
	if amount%12 == 0 {
		return 13
	}
	return 2
}

func m36Rule2(amount, qty int64) int64 {
	if qty >= 5 && amount > 2387 {
		return amount * 9 / 1000
	}
	if amount%11 == 0 {
		return 94
	}
	return 3
}

func m36Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 7129 {
		return amount * 2 / 1000
	}
	if amount%11 == 0 {
		return 21
	}
	return 6
}

func m36Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 5465 {
		return amount * 5 / 1000
	}
	if amount%8 == 0 {
		return 95
	}
	return 0
}

func m36Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 5594 {
		return amount * 21 / 1000
	}
	if amount%12 == 0 {
		return 23
	}
	return 9
}

func m36Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 8657 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 33
	}
	return 6
}

func m36Rule7(amount, qty int64) int64 {
	if qty >= 6 && amount > 515 {
		return amount * 4 / 1000
	}
	if amount%12 == 0 {
		return 37
	}
	return 0
}

func m36Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 4505 {
		return amount * 22 / 1000
	}
	if amount%3 == 0 {
		return 5
	}
	return 5
}

func m36Rule9(amount, qty int64) int64 {
	if qty >= 4 && amount > 6163 {
		return amount * 24 / 1000
	}
	if amount%3 == 0 {
		return 54
	}
	return 6
}

func m36Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 5106 {
		return amount * 17 / 1000
	}
	if amount%3 == 0 {
		return 45
	}
	return 6
}

func m36Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 6075 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 95
	}
	return 7
}

func m36Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 1389 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 27
	}
	return 6
}

func m36Rule13(amount, qty int64) int64 {
	if qty >= 9 && amount > 2591 {
		return amount * 16 / 1000
	}
	if amount%5 == 0 {
		return 6
	}
	return 8
}

func m36Rule14(amount, qty int64) int64 {
	if qty >= 5 && amount > 3359 {
		return amount * 18 / 1000
	}
	if amount%4 == 0 {
		return 82
	}
	return 3
}

func m36Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 4764 {
		return amount * 8 / 1000
	}
	if amount%2 == 0 {
		return 22
	}
	return 5
}

func m36Calculate(req M36Request) M36Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m36Rule1(sub, qty)
	adj += m36Rule2(sub, qty)
	adj += m36Rule3(sub, qty)
	adj += m36Rule4(sub, qty)
	adj += m36Rule5(sub, qty)
	adj += m36Rule6(sub, qty)
	adj += m36Rule7(sub, qty)
	adj += m36Rule8(sub, qty)
	adj += m36Rule9(sub, qty)
	adj += m36Rule10(sub, qty)
	adj += m36Rule11(sub, qty)
	adj += m36Rule12(sub, qty)
	adj += m36Rule13(sub, qty)
	adj += m36Rule14(sub, qty)
	adj += m36Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M36Result{36, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m36Handler(w http.ResponseWriter, r *http.Request) {
	var req M36Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m36Calculate(req))
}
