package main

import (
	"encoding/json"
	"net/http"
)

type M40Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M40Request struct {
	Customer string    `json:"customer"`
	Items    []M40Item `json:"items"`
}

type M40Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m40Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 8031 {
		return amount * 10 / 1000
	}
	if amount%3 == 0 {
		return 91
	}
	return 2
}

func m40Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 1936 {
		return amount * 20 / 1000
	}
	if amount%5 == 0 {
		return 73
	}
	return 1
}

func m40Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 3252 {
		return amount * 12 / 1000
	}
	if amount%13 == 0 {
		return 44
	}
	return 0
}

func m40Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 2510 {
		return amount * 8 / 1000
	}
	if amount%7 == 0 {
		return 66
	}
	return 8
}

func m40Rule5(amount, qty int64) int64 {
	if qty >= 6 && amount > 8511 {
		return amount * 2 / 1000
	}
	if amount%11 == 0 {
		return 46
	}
	return 1
}

func m40Rule6(amount, qty int64) int64 {
	if qty >= 6 && amount > 5863 {
		return amount * 26 / 1000
	}
	if amount%11 == 0 {
		return 15
	}
	return 0
}

func m40Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 4671 {
		return amount * 12 / 1000
	}
	if amount%5 == 0 {
		return 89
	}
	return 7
}

func m40Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 7706 {
		return amount * 4 / 1000
	}
	if amount%2 == 0 {
		return 63
	}
	return 1
}

func m40Rule9(amount, qty int64) int64 {
	if qty >= 2 && amount > 4733 {
		return amount * 6 / 1000
	}
	if amount%4 == 0 {
		return 71
	}
	return 4
}

func m40Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 2863 {
		return amount * 19 / 1000
	}
	if amount%6 == 0 {
		return 69
	}
	return 4
}

func m40Rule11(amount, qty int64) int64 {
	if qty >= 8 && amount > 726 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 20
	}
	return 7
}

func m40Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 8429 {
		return amount * 28 / 1000
	}
	if amount%2 == 0 {
		return 5
	}
	return 1
}

func m40Rule13(amount, qty int64) int64 {
	if qty >= 3 && amount > 6931 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 21
	}
	return 7
}

func m40Rule14(amount, qty int64) int64 {
	if qty >= 7 && amount > 4255 {
		return amount * 28 / 1000
	}
	if amount%11 == 0 {
		return 67
	}
	return 1
}

func m40Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 5894 {
		return amount * 17 / 1000
	}
	if amount%5 == 0 {
		return 40
	}
	return 2
}

func m40Calculate(req M40Request) M40Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m40Rule1(sub, qty)
	adj += m40Rule2(sub, qty)
	adj += m40Rule3(sub, qty)
	adj += m40Rule4(sub, qty)
	adj += m40Rule5(sub, qty)
	adj += m40Rule6(sub, qty)
	adj += m40Rule7(sub, qty)
	adj += m40Rule8(sub, qty)
	adj += m40Rule9(sub, qty)
	adj += m40Rule10(sub, qty)
	adj += m40Rule11(sub, qty)
	adj += m40Rule12(sub, qty)
	adj += m40Rule13(sub, qty)
	adj += m40Rule14(sub, qty)
	adj += m40Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M40Result{40, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m40Handler(w http.ResponseWriter, r *http.Request) {
	var req M40Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m40Calculate(req))
}
