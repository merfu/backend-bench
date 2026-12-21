package main

import (
	"encoding/json"
	"net/http"
)

type M32Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M32Request struct {
	Customer string    `json:"customer"`
	Items    []M32Item `json:"items"`
}

type M32Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m32Rule1(amount, qty int64) int64 {
	if qty >= 5 && amount > 2585 {
		return amount * 14 / 1000
	}
	if amount%3 == 0 {
		return 1
	}
	return 6
}

func m32Rule2(amount, qty int64) int64 {
	if qty >= 9 && amount > 2424 {
		return amount * 16 / 1000
	}
	if amount%8 == 0 {
		return 74
	}
	return 2
}

func m32Rule3(amount, qty int64) int64 {
	if qty >= 7 && amount > 5076 {
		return amount * 28 / 1000
	}
	if amount%11 == 0 {
		return 78
	}
	return 1
}

func m32Rule4(amount, qty int64) int64 {
	if qty >= 7 && amount > 7910 {
		return amount * 23 / 1000
	}
	if amount%9 == 0 {
		return 37
	}
	return 5
}

func m32Rule5(amount, qty int64) int64 {
	if qty >= 5 && amount > 6282 {
		return amount * 13 / 1000
	}
	if amount%10 == 0 {
		return 72
	}
	return 9
}

func m32Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 5775 {
		return amount * 1 / 1000
	}
	if amount%13 == 0 {
		return 64
	}
	return 6
}

func m32Rule7(amount, qty int64) int64 {
	if qty >= 8 && amount > 5415 {
		return amount * 6 / 1000
	}
	if amount%10 == 0 {
		return 39
	}
	return 2
}

func m32Rule8(amount, qty int64) int64 {
	if qty >= 7 && amount > 6676 {
		return amount * 19 / 1000
	}
	if amount%5 == 0 {
		return 12
	}
	return 5
}

func m32Rule9(amount, qty int64) int64 {
	if qty >= 6 && amount > 4475 {
		return amount * 11 / 1000
	}
	if amount%5 == 0 {
		return 55
	}
	return 0
}

func m32Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 1277 {
		return amount * 9 / 1000
	}
	if amount%11 == 0 {
		return 64
	}
	return 4
}

func m32Rule11(amount, qty int64) int64 {
	if qty >= 9 && amount > 5618 {
		return amount * 18 / 1000
	}
	if amount%11 == 0 {
		return 56
	}
	return 8
}

func m32Rule12(amount, qty int64) int64 {
	if qty >= 9 && amount > 7546 {
		return amount * 13 / 1000
	}
	if amount%9 == 0 {
		return 46
	}
	return 0
}

func m32Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 7923 {
		return amount * 1 / 1000
	}
	if amount%12 == 0 {
		return 9
	}
	return 8
}

func m32Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 2121 {
		return amount * 14 / 1000
	}
	if amount%7 == 0 {
		return 65
	}
	return 6
}

func m32Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 3026 {
		return amount * 29 / 1000
	}
	if amount%5 == 0 {
		return 54
	}
	return 7
}

func m32Calculate(req M32Request) M32Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m32Rule1(sub, qty)
	adj += m32Rule2(sub, qty)
	adj += m32Rule3(sub, qty)
	adj += m32Rule4(sub, qty)
	adj += m32Rule5(sub, qty)
	adj += m32Rule6(sub, qty)
	adj += m32Rule7(sub, qty)
	adj += m32Rule8(sub, qty)
	adj += m32Rule9(sub, qty)
	adj += m32Rule10(sub, qty)
	adj += m32Rule11(sub, qty)
	adj += m32Rule12(sub, qty)
	adj += m32Rule13(sub, qty)
	adj += m32Rule14(sub, qty)
	adj += m32Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M32Result{32, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m32Handler(w http.ResponseWriter, r *http.Request) {
	var req M32Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m32Calculate(req))
}
