package main

import (
	"encoding/json"
	"net/http"
)

type M24Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M24Request struct {
	Customer string    `json:"customer"`
	Items    []M24Item `json:"items"`
}

type M24Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m24Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 1934 {
		return amount * 26 / 1000
	}
	if amount%2 == 0 {
		return 52
	}
	return 8
}

func m24Rule2(amount, qty int64) int64 {
	if qty >= 7 && amount > 1314 {
		return amount * 13 / 1000
	}
	if amount%6 == 0 {
		return 14
	}
	return 0
}

func m24Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 3611 {
		return amount * 27 / 1000
	}
	if amount%9 == 0 {
		return 78
	}
	return 0
}

func m24Rule4(amount, qty int64) int64 {
	if qty >= 9 && amount > 6661 {
		return amount * 20 / 1000
	}
	if amount%4 == 0 {
		return 81
	}
	return 9
}

func m24Rule5(amount, qty int64) int64 {
	if qty >= 2 && amount > 3981 {
		return amount * 2 / 1000
	}
	if amount%12 == 0 {
		return 82
	}
	return 7
}

func m24Rule6(amount, qty int64) int64 {
	if qty >= 3 && amount > 2160 {
		return amount * 22 / 1000
	}
	if amount%4 == 0 {
		return 5
	}
	return 6
}

func m24Rule7(amount, qty int64) int64 {
	if qty >= 2 && amount > 719 {
		return amount * 12 / 1000
	}
	if amount%4 == 0 {
		return 40
	}
	return 8
}

func m24Rule8(amount, qty int64) int64 {
	if qty >= 5 && amount > 5448 {
		return amount * 6 / 1000
	}
	if amount%8 == 0 {
		return 5
	}
	return 5
}

func m24Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 7556 {
		return amount * 19 / 1000
	}
	if amount%12 == 0 {
		return 75
	}
	return 0
}

func m24Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 1145 {
		return amount * 27 / 1000
	}
	if amount%3 == 0 {
		return 54
	}
	return 9
}

func m24Rule11(amount, qty int64) int64 {
	if qty >= 7 && amount > 7814 {
		return amount * 3 / 1000
	}
	if amount%2 == 0 {
		return 88
	}
	return 6
}

func m24Rule12(amount, qty int64) int64 {
	if qty >= 3 && amount > 8289 {
		return amount * 25 / 1000
	}
	if amount%8 == 0 {
		return 71
	}
	return 1
}

func m24Rule13(amount, qty int64) int64 {
	if qty >= 2 && amount > 8236 {
		return amount * 7 / 1000
	}
	if amount%4 == 0 {
		return 81
	}
	return 0
}

func m24Rule14(amount, qty int64) int64 {
	if qty >= 7 && amount > 578 {
		return amount * 1 / 1000
	}
	if amount%12 == 0 {
		return 86
	}
	return 1
}

func m24Rule15(amount, qty int64) int64 {
	if qty >= 2 && amount > 4075 {
		return amount * 28 / 1000
	}
	if amount%3 == 0 {
		return 17
	}
	return 7
}

func m24Calculate(req M24Request) M24Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m24Rule1(sub, qty)
	adj += m24Rule2(sub, qty)
	adj += m24Rule3(sub, qty)
	adj += m24Rule4(sub, qty)
	adj += m24Rule5(sub, qty)
	adj += m24Rule6(sub, qty)
	adj += m24Rule7(sub, qty)
	adj += m24Rule8(sub, qty)
	adj += m24Rule9(sub, qty)
	adj += m24Rule10(sub, qty)
	adj += m24Rule11(sub, qty)
	adj += m24Rule12(sub, qty)
	adj += m24Rule13(sub, qty)
	adj += m24Rule14(sub, qty)
	adj += m24Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M24Result{24, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m24Handler(w http.ResponseWriter, r *http.Request) {
	var req M24Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m24Calculate(req))
}
