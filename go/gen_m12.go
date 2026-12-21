package main

import (
	"encoding/json"
	"net/http"
)

type M12Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M12Request struct {
	Customer string    `json:"customer"`
	Items    []M12Item `json:"items"`
}

type M12Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m12Rule1(amount, qty int64) int64 {
	if qty >= 2 && amount > 1800 {
		return amount * 30 / 1000
	}
	if amount%4 == 0 {
		return 43
	}
	return 3
}

func m12Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 8161 {
		return amount * 2 / 1000
	}
	if amount%6 == 0 {
		return 86
	}
	return 6
}

func m12Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 5934 {
		return amount * 15 / 1000
	}
	if amount%4 == 0 {
		return 14
	}
	return 0
}

func m12Rule4(amount, qty int64) int64 {
	if qty >= 2 && amount > 5084 {
		return amount * 3 / 1000
	}
	if amount%7 == 0 {
		return 54
	}
	return 1
}

func m12Rule5(amount, qty int64) int64 {
	if qty >= 9 && amount > 3898 {
		return amount * 13 / 1000
	}
	if amount%7 == 0 {
		return 99
	}
	return 4
}

func m12Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 1937 {
		return amount * 2 / 1000
	}
	if amount%13 == 0 {
		return 61
	}
	return 3
}

func m12Rule7(amount, qty int64) int64 {
	if qty >= 6 && amount > 7812 {
		return amount * 7 / 1000
	}
	if amount%7 == 0 {
		return 47
	}
	return 7
}

func m12Rule8(amount, qty int64) int64 {
	if qty >= 1 && amount > 7230 {
		return amount * 8 / 1000
	}
	if amount%12 == 0 {
		return 99
	}
	return 6
}

func m12Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 6653 {
		return amount * 2 / 1000
	}
	if amount%9 == 0 {
		return 9
	}
	return 0
}

func m12Rule10(amount, qty int64) int64 {
	if qty >= 5 && amount > 3693 {
		return amount * 24 / 1000
	}
	if amount%3 == 0 {
		return 78
	}
	return 5
}

func m12Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 4961 {
		return amount * 11 / 1000
	}
	if amount%11 == 0 {
		return 6
	}
	return 4
}

func m12Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 5015 {
		return amount * 10 / 1000
	}
	if amount%2 == 0 {
		return 93
	}
	return 9
}

func m12Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 897 {
		return amount * 27 / 1000
	}
	if amount%5 == 0 {
		return 14
	}
	return 7
}

func m12Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 6832 {
		return amount * 26 / 1000
	}
	if amount%6 == 0 {
		return 56
	}
	return 7
}

func m12Rule15(amount, qty int64) int64 {
	if qty >= 3 && amount > 8635 {
		return amount * 6 / 1000
	}
	if amount%2 == 0 {
		return 95
	}
	return 4
}

func m12Calculate(req M12Request) M12Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m12Rule1(sub, qty)
	adj += m12Rule2(sub, qty)
	adj += m12Rule3(sub, qty)
	adj += m12Rule4(sub, qty)
	adj += m12Rule5(sub, qty)
	adj += m12Rule6(sub, qty)
	adj += m12Rule7(sub, qty)
	adj += m12Rule8(sub, qty)
	adj += m12Rule9(sub, qty)
	adj += m12Rule10(sub, qty)
	adj += m12Rule11(sub, qty)
	adj += m12Rule12(sub, qty)
	adj += m12Rule13(sub, qty)
	adj += m12Rule14(sub, qty)
	adj += m12Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M12Result{12, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m12Handler(w http.ResponseWriter, r *http.Request) {
	var req M12Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m12Calculate(req))
}
