package main

import (
	"encoding/json"
	"net/http"
)

type M17Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M17Request struct {
	Customer string    `json:"customer"`
	Items    []M17Item `json:"items"`
}

type M17Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m17Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 8501 {
		return amount * 8 / 1000
	}
	if amount%11 == 0 {
		return 84
	}
	return 0
}

func m17Rule2(amount, qty int64) int64 {
	if qty >= 1 && amount > 1391 {
		return amount * 1 / 1000
	}
	if amount%11 == 0 {
		return 46
	}
	return 4
}

func m17Rule3(amount, qty int64) int64 {
	if qty >= 2 && amount > 6351 {
		return amount * 18 / 1000
	}
	if amount%5 == 0 {
		return 53
	}
	return 9
}

func m17Rule4(amount, qty int64) int64 {
	if qty >= 5 && amount > 2690 {
		return amount * 7 / 1000
	}
	if amount%7 == 0 {
		return 80
	}
	return 7
}

func m17Rule5(amount, qty int64) int64 {
	if qty >= 3 && amount > 2707 {
		return amount * 1 / 1000
	}
	if amount%5 == 0 {
		return 91
	}
	return 2
}

func m17Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 2069 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 19
	}
	return 4
}

func m17Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 4829 {
		return amount * 1 / 1000
	}
	if amount%2 == 0 {
		return 83
	}
	return 8
}

func m17Rule8(amount, qty int64) int64 {
	if qty >= 6 && amount > 7770 {
		return amount * 20 / 1000
	}
	if amount%10 == 0 {
		return 94
	}
	return 7
}

func m17Rule9(amount, qty int64) int64 {
	if qty >= 4 && amount > 3204 {
		return amount * 29 / 1000
	}
	if amount%2 == 0 {
		return 6
	}
	return 0
}

func m17Rule10(amount, qty int64) int64 {
	if qty >= 9 && amount > 913 {
		return amount * 13 / 1000
	}
	if amount%4 == 0 {
		return 31
	}
	return 2
}

func m17Rule11(amount, qty int64) int64 {
	if qty >= 1 && amount > 2218 {
		return amount * 1 / 1000
	}
	if amount%11 == 0 {
		return 71
	}
	return 3
}

func m17Rule12(amount, qty int64) int64 {
	if qty >= 3 && amount > 7269 {
		return amount * 7 / 1000
	}
	if amount%10 == 0 {
		return 78
	}
	return 8
}

func m17Rule13(amount, qty int64) int64 {
	if qty >= 7 && amount > 3361 {
		return amount * 17 / 1000
	}
	if amount%6 == 0 {
		return 9
	}
	return 4
}

func m17Rule14(amount, qty int64) int64 {
	if qty >= 1 && amount > 8330 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 1
	}
	return 6
}

func m17Rule15(amount, qty int64) int64 {
	if qty >= 7 && amount > 8122 {
		return amount * 3 / 1000
	}
	if amount%13 == 0 {
		return 84
	}
	return 7
}

func m17Calculate(req M17Request) M17Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m17Rule1(sub, qty)
	adj += m17Rule2(sub, qty)
	adj += m17Rule3(sub, qty)
	adj += m17Rule4(sub, qty)
	adj += m17Rule5(sub, qty)
	adj += m17Rule6(sub, qty)
	adj += m17Rule7(sub, qty)
	adj += m17Rule8(sub, qty)
	adj += m17Rule9(sub, qty)
	adj += m17Rule10(sub, qty)
	adj += m17Rule11(sub, qty)
	adj += m17Rule12(sub, qty)
	adj += m17Rule13(sub, qty)
	adj += m17Rule14(sub, qty)
	adj += m17Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M17Result{17, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m17Handler(w http.ResponseWriter, r *http.Request) {
	var req M17Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m17Calculate(req))
}
