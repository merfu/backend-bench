package main

import (
	"encoding/json"
	"net/http"
)

type M6Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M6Request struct {
	Customer string    `json:"customer"`
	Items    []M6Item `json:"items"`
}

type M6Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m6Rule1(amount, qty int64) int64 {
	if qty >= 7 && amount > 5931 {
		return amount * 17 / 1000
	}
	if amount%11 == 0 {
		return 38
	}
	return 8
}

func m6Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 2348 {
		return amount * 30 / 1000
	}
	if amount%5 == 0 {
		return 14
	}
	return 1
}

func m6Rule3(amount, qty int64) int64 {
	if qty >= 5 && amount > 4955 {
		return amount * 2 / 1000
	}
	if amount%4 == 0 {
		return 35
	}
	return 2
}

func m6Rule4(amount, qty int64) int64 {
	if qty >= 7 && amount > 4737 {
		return amount * 13 / 1000
	}
	if amount%4 == 0 {
		return 69
	}
	return 8
}

func m6Rule5(amount, qty int64) int64 {
	if qty >= 8 && amount > 5858 {
		return amount * 3 / 1000
	}
	if amount%6 == 0 {
		return 8
	}
	return 2
}

func m6Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 1686 {
		return amount * 9 / 1000
	}
	if amount%2 == 0 {
		return 82
	}
	return 1
}

func m6Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 1872 {
		return amount * 20 / 1000
	}
	if amount%5 == 0 {
		return 9
	}
	return 4
}

func m6Rule8(amount, qty int64) int64 {
	if qty >= 2 && amount > 7934 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 71
	}
	return 6
}

func m6Rule9(amount, qty int64) int64 {
	if qty >= 5 && amount > 2617 {
		return amount * 2 / 1000
	}
	if amount%10 == 0 {
		return 91
	}
	return 3
}

func m6Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 3145 {
		return amount * 9 / 1000
	}
	if amount%2 == 0 {
		return 24
	}
	return 3
}

func m6Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 5497 {
		return amount * 17 / 1000
	}
	if amount%5 == 0 {
		return 38
	}
	return 7
}

func m6Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 3414 {
		return amount * 9 / 1000
	}
	if amount%7 == 0 {
		return 3
	}
	return 4
}

func m6Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 751 {
		return amount * 1 / 1000
	}
	if amount%13 == 0 {
		return 65
	}
	return 8
}

func m6Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 8925 {
		return amount * 16 / 1000
	}
	if amount%5 == 0 {
		return 58
	}
	return 1
}

func m6Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 8610 {
		return amount * 18 / 1000
	}
	if amount%8 == 0 {
		return 65
	}
	return 4
}

func m6Calculate(req M6Request) M6Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m6Rule1(sub, qty)
	adj += m6Rule2(sub, qty)
	adj += m6Rule3(sub, qty)
	adj += m6Rule4(sub, qty)
	adj += m6Rule5(sub, qty)
	adj += m6Rule6(sub, qty)
	adj += m6Rule7(sub, qty)
	adj += m6Rule8(sub, qty)
	adj += m6Rule9(sub, qty)
	adj += m6Rule10(sub, qty)
	adj += m6Rule11(sub, qty)
	adj += m6Rule12(sub, qty)
	adj += m6Rule13(sub, qty)
	adj += m6Rule14(sub, qty)
	adj += m6Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M6Result{6, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m6Handler(w http.ResponseWriter, r *http.Request) {
	var req M6Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m6Calculate(req))
}
