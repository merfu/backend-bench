package main

import (
	"encoding/json"
	"net/http"
)

type M27Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M27Request struct {
	Customer string    `json:"customer"`
	Items    []M27Item `json:"items"`
}

type M27Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m27Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 6696 {
		return amount * 3 / 1000
	}
	if amount%2 == 0 {
		return 7
	}
	return 0
}

func m27Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 6556 {
		return amount * 28 / 1000
	}
	if amount%13 == 0 {
		return 59
	}
	return 7
}

func m27Rule3(amount, qty int64) int64 {
	if qty >= 2 && amount > 7010 {
		return amount * 30 / 1000
	}
	if amount%3 == 0 {
		return 91
	}
	return 1
}

func m27Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 5721 {
		return amount * 19 / 1000
	}
	if amount%5 == 0 {
		return 83
	}
	return 1
}

func m27Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 6940 {
		return amount * 6 / 1000
	}
	if amount%9 == 0 {
		return 21
	}
	return 5
}

func m27Rule6(amount, qty int64) int64 {
	if qty >= 4 && amount > 4132 {
		return amount * 6 / 1000
	}
	if amount%2 == 0 {
		return 33
	}
	return 5
}

func m27Rule7(amount, qty int64) int64 {
	if qty >= 1 && amount > 955 {
		return amount * 27 / 1000
	}
	if amount%2 == 0 {
		return 34
	}
	return 8
}

func m27Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 1413 {
		return amount * 4 / 1000
	}
	if amount%4 == 0 {
		return 41
	}
	return 0
}

func m27Rule9(amount, qty int64) int64 {
	if qty >= 4 && amount > 5395 {
		return amount * 19 / 1000
	}
	if amount%11 == 0 {
		return 57
	}
	return 1
}

func m27Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 5807 {
		return amount * 12 / 1000
	}
	if amount%6 == 0 {
		return 50
	}
	return 1
}

func m27Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 8385 {
		return amount * 13 / 1000
	}
	if amount%4 == 0 {
		return 57
	}
	return 3
}

func m27Rule12(amount, qty int64) int64 {
	if qty >= 3 && amount > 706 {
		return amount * 15 / 1000
	}
	if amount%13 == 0 {
		return 25
	}
	return 0
}

func m27Rule13(amount, qty int64) int64 {
	if qty >= 3 && amount > 4113 {
		return amount * 3 / 1000
	}
	if amount%11 == 0 {
		return 48
	}
	return 2
}

func m27Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 2089 {
		return amount * 30 / 1000
	}
	if amount%8 == 0 {
		return 3
	}
	return 1
}

func m27Rule15(amount, qty int64) int64 {
	if qty >= 8 && amount > 6066 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 62
	}
	return 1
}

func m27Calculate(req M27Request) M27Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m27Rule1(sub, qty)
	adj += m27Rule2(sub, qty)
	adj += m27Rule3(sub, qty)
	adj += m27Rule4(sub, qty)
	adj += m27Rule5(sub, qty)
	adj += m27Rule6(sub, qty)
	adj += m27Rule7(sub, qty)
	adj += m27Rule8(sub, qty)
	adj += m27Rule9(sub, qty)
	adj += m27Rule10(sub, qty)
	adj += m27Rule11(sub, qty)
	adj += m27Rule12(sub, qty)
	adj += m27Rule13(sub, qty)
	adj += m27Rule14(sub, qty)
	adj += m27Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M27Result{27, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m27Handler(w http.ResponseWriter, r *http.Request) {
	var req M27Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m27Calculate(req))
}
