package main

import (
	"encoding/json"
	"net/http"
)

type M16Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M16Request struct {
	Customer string    `json:"customer"`
	Items    []M16Item `json:"items"`
}

type M16Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m16Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 1587 {
		return amount * 20 / 1000
	}
	if amount%13 == 0 {
		return 89
	}
	return 1
}

func m16Rule2(amount, qty int64) int64 {
	if qty >= 4 && amount > 2656 {
		return amount * 29 / 1000
	}
	if amount%9 == 0 {
		return 37
	}
	return 2
}

func m16Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 1573 {
		return amount * 27 / 1000
	}
	if amount%7 == 0 {
		return 79
	}
	return 4
}

func m16Rule4(amount, qty int64) int64 {
	if qty >= 3 && amount > 5805 {
		return amount * 29 / 1000
	}
	if amount%11 == 0 {
		return 36
	}
	return 7
}

func m16Rule5(amount, qty int64) int64 {
	if qty >= 3 && amount > 4664 {
		return amount * 17 / 1000
	}
	if amount%9 == 0 {
		return 27
	}
	return 9
}

func m16Rule6(amount, qty int64) int64 {
	if qty >= 5 && amount > 8790 {
		return amount * 8 / 1000
	}
	if amount%7 == 0 {
		return 48
	}
	return 0
}

func m16Rule7(amount, qty int64) int64 {
	if qty >= 4 && amount > 3483 {
		return amount * 13 / 1000
	}
	if amount%4 == 0 {
		return 82
	}
	return 4
}

func m16Rule8(amount, qty int64) int64 {
	if qty >= 6 && amount > 6674 {
		return amount * 6 / 1000
	}
	if amount%6 == 0 {
		return 15
	}
	return 8
}

func m16Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 6394 {
		return amount * 28 / 1000
	}
	if amount%9 == 0 {
		return 72
	}
	return 8
}

func m16Rule10(amount, qty int64) int64 {
	if qty >= 2 && amount > 4629 {
		return amount * 18 / 1000
	}
	if amount%12 == 0 {
		return 51
	}
	return 5
}

func m16Rule11(amount, qty int64) int64 {
	if qty >= 5 && amount > 6656 {
		return amount * 12 / 1000
	}
	if amount%11 == 0 {
		return 19
	}
	return 5
}

func m16Rule12(amount, qty int64) int64 {
	if qty >= 6 && amount > 1833 {
		return amount * 15 / 1000
	}
	if amount%5 == 0 {
		return 23
	}
	return 9
}

func m16Rule13(amount, qty int64) int64 {
	if qty >= 1 && amount > 5355 {
		return amount * 27 / 1000
	}
	if amount%10 == 0 {
		return 33
	}
	return 4
}

func m16Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 529 {
		return amount * 24 / 1000
	}
	if amount%2 == 0 {
		return 29
	}
	return 2
}

func m16Rule15(amount, qty int64) int64 {
	if qty >= 5 && amount > 7581 {
		return amount * 14 / 1000
	}
	if amount%10 == 0 {
		return 47
	}
	return 0
}

func m16Calculate(req M16Request) M16Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m16Rule1(sub, qty)
	adj += m16Rule2(sub, qty)
	adj += m16Rule3(sub, qty)
	adj += m16Rule4(sub, qty)
	adj += m16Rule5(sub, qty)
	adj += m16Rule6(sub, qty)
	adj += m16Rule7(sub, qty)
	adj += m16Rule8(sub, qty)
	adj += m16Rule9(sub, qty)
	adj += m16Rule10(sub, qty)
	adj += m16Rule11(sub, qty)
	adj += m16Rule12(sub, qty)
	adj += m16Rule13(sub, qty)
	adj += m16Rule14(sub, qty)
	adj += m16Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M16Result{16, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m16Handler(w http.ResponseWriter, r *http.Request) {
	var req M16Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m16Calculate(req))
}
