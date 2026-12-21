package main

import (
	"encoding/json"
	"net/http"
)

type M38Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M38Request struct {
	Customer string    `json:"customer"`
	Items    []M38Item `json:"items"`
}

type M38Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m38Rule1(amount, qty int64) int64 {
	if qty >= 1 && amount > 6976 {
		return amount * 27 / 1000
	}
	if amount%4 == 0 {
		return 38
	}
	return 5
}

func m38Rule2(amount, qty int64) int64 {
	if qty >= 3 && amount > 3260 {
		return amount * 4 / 1000
	}
	if amount%13 == 0 {
		return 40
	}
	return 9
}

func m38Rule3(amount, qty int64) int64 {
	if qty >= 6 && amount > 6715 {
		return amount * 6 / 1000
	}
	if amount%12 == 0 {
		return 46
	}
	return 5
}

func m38Rule4(amount, qty int64) int64 {
	if qty >= 4 && amount > 6537 {
		return amount * 5 / 1000
	}
	if amount%10 == 0 {
		return 48
	}
	return 4
}

func m38Rule5(amount, qty int64) int64 {
	if qty >= 4 && amount > 1445 {
		return amount * 2 / 1000
	}
	if amount%3 == 0 {
		return 73
	}
	return 6
}

func m38Rule6(amount, qty int64) int64 {
	if qty >= 1 && amount > 4046 {
		return amount * 16 / 1000
	}
	if amount%8 == 0 {
		return 64
	}
	return 2
}

func m38Rule7(amount, qty int64) int64 {
	if qty >= 5 && amount > 1814 {
		return amount * 5 / 1000
	}
	if amount%13 == 0 {
		return 30
	}
	return 2
}

func m38Rule8(amount, qty int64) int64 {
	if qty >= 3 && amount > 7761 {
		return amount * 21 / 1000
	}
	if amount%8 == 0 {
		return 12
	}
	return 0
}

func m38Rule9(amount, qty int64) int64 {
	if qty >= 8 && amount > 8354 {
		return amount * 7 / 1000
	}
	if amount%5 == 0 {
		return 93
	}
	return 5
}

func m38Rule10(amount, qty int64) int64 {
	if qty >= 1 && amount > 1024 {
		return amount * 27 / 1000
	}
	if amount%11 == 0 {
		return 66
	}
	return 6
}

func m38Rule11(amount, qty int64) int64 {
	if qty >= 3 && amount > 5140 {
		return amount * 3 / 1000
	}
	if amount%12 == 0 {
		return 8
	}
	return 8
}

func m38Rule12(amount, qty int64) int64 {
	if qty >= 7 && amount > 6048 {
		return amount * 3 / 1000
	}
	if amount%9 == 0 {
		return 2
	}
	return 2
}

func m38Rule13(amount, qty int64) int64 {
	if qty >= 3 && amount > 6706 {
		return amount * 10 / 1000
	}
	if amount%2 == 0 {
		return 57
	}
	return 9
}

func m38Rule14(amount, qty int64) int64 {
	if qty >= 6 && amount > 3701 {
		return amount * 16 / 1000
	}
	if amount%3 == 0 {
		return 70
	}
	return 5
}

func m38Rule15(amount, qty int64) int64 {
	if qty >= 9 && amount > 8044 {
		return amount * 14 / 1000
	}
	if amount%10 == 0 {
		return 81
	}
	return 2
}

func m38Calculate(req M38Request) M38Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m38Rule1(sub, qty)
	adj += m38Rule2(sub, qty)
	adj += m38Rule3(sub, qty)
	adj += m38Rule4(sub, qty)
	adj += m38Rule5(sub, qty)
	adj += m38Rule6(sub, qty)
	adj += m38Rule7(sub, qty)
	adj += m38Rule8(sub, qty)
	adj += m38Rule9(sub, qty)
	adj += m38Rule10(sub, qty)
	adj += m38Rule11(sub, qty)
	adj += m38Rule12(sub, qty)
	adj += m38Rule13(sub, qty)
	adj += m38Rule14(sub, qty)
	adj += m38Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M38Result{38, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m38Handler(w http.ResponseWriter, r *http.Request) {
	var req M38Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m38Calculate(req))
}
