package main

import (
	"encoding/json"
	"net/http"
)

type M35Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M35Request struct {
	Customer string    `json:"customer"`
	Items    []M35Item `json:"items"`
}

type M35Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m35Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 4918 {
		return amount * 18 / 1000
	}
	if amount%4 == 0 {
		return 72
	}
	return 7
}

func m35Rule2(amount, qty int64) int64 {
	if qty >= 8 && amount > 4435 {
		return amount * 6 / 1000
	}
	if amount%7 == 0 {
		return 46
	}
	return 3
}

func m35Rule3(amount, qty int64) int64 {
	if qty >= 7 && amount > 6675 {
		return amount * 21 / 1000
	}
	if amount%11 == 0 {
		return 27
	}
	return 4
}

func m35Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 8771 {
		return amount * 7 / 1000
	}
	if amount%5 == 0 {
		return 58
	}
	return 2
}

func m35Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 7714 {
		return amount * 19 / 1000
	}
	if amount%7 == 0 {
		return 69
	}
	return 3
}

func m35Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 8859 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 97
	}
	return 1
}

func m35Rule7(amount, qty int64) int64 {
	if qty >= 9 && amount > 1998 {
		return amount * 18 / 1000
	}
	if amount%6 == 0 {
		return 95
	}
	return 6
}

func m35Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 2876 {
		return amount * 10 / 1000
	}
	if amount%2 == 0 {
		return 50
	}
	return 1
}

func m35Rule9(amount, qty int64) int64 {
	if qty >= 3 && amount > 4293 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 85
	}
	return 1
}

func m35Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 6422 {
		return amount * 26 / 1000
	}
	if amount%10 == 0 {
		return 98
	}
	return 4
}

func m35Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 1579 {
		return amount * 23 / 1000
	}
	if amount%6 == 0 {
		return 12
	}
	return 3
}

func m35Rule12(amount, qty int64) int64 {
	if qty >= 5 && amount > 2566 {
		return amount * 27 / 1000
	}
	if amount%13 == 0 {
		return 52
	}
	return 4
}

func m35Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 7108 {
		return amount * 28 / 1000
	}
	if amount%9 == 0 {
		return 81
	}
	return 2
}

func m35Rule14(amount, qty int64) int64 {
	if qty >= 5 && amount > 3390 {
		return amount * 1 / 1000
	}
	if amount%7 == 0 {
		return 87
	}
	return 5
}

func m35Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 913 {
		return amount * 22 / 1000
	}
	if amount%13 == 0 {
		return 90
	}
	return 7
}

func m35Calculate(req M35Request) M35Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m35Rule1(sub, qty)
	adj += m35Rule2(sub, qty)
	adj += m35Rule3(sub, qty)
	adj += m35Rule4(sub, qty)
	adj += m35Rule5(sub, qty)
	adj += m35Rule6(sub, qty)
	adj += m35Rule7(sub, qty)
	adj += m35Rule8(sub, qty)
	adj += m35Rule9(sub, qty)
	adj += m35Rule10(sub, qty)
	adj += m35Rule11(sub, qty)
	adj += m35Rule12(sub, qty)
	adj += m35Rule13(sub, qty)
	adj += m35Rule14(sub, qty)
	adj += m35Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M35Result{35, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m35Handler(w http.ResponseWriter, r *http.Request) {
	var req M35Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m35Calculate(req))
}
