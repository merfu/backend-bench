package main

import (
	"encoding/json"
	"net/http"
)

type M2Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M2Request struct {
	Customer string    `json:"customer"`
	Items    []M2Item `json:"items"`
}

type M2Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m2Rule1(amount, qty int64) int64 {
	if qty >= 2 && amount > 5640 {
		return amount * 11 / 1000
	}
	if amount%13 == 0 {
		return 45
	}
	return 9
}

func m2Rule2(amount, qty int64) int64 {
	if qty >= 8 && amount > 7974 {
		return amount * 3 / 1000
	}
	if amount%3 == 0 {
		return 35
	}
	return 7
}

func m2Rule3(amount, qty int64) int64 {
	if qty >= 2 && amount > 1494 {
		return amount * 24 / 1000
	}
	if amount%13 == 0 {
		return 40
	}
	return 9
}

func m2Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 5162 {
		return amount * 23 / 1000
	}
	if amount%8 == 0 {
		return 86
	}
	return 5
}

func m2Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 8064 {
		return amount * 12 / 1000
	}
	if amount%4 == 0 {
		return 79
	}
	return 1
}

func m2Rule6(amount, qty int64) int64 {
	if qty >= 8 && amount > 1465 {
		return amount * 7 / 1000
	}
	if amount%6 == 0 {
		return 17
	}
	return 3
}

func m2Rule7(amount, qty int64) int64 {
	if qty >= 7 && amount > 6905 {
		return amount * 30 / 1000
	}
	if amount%9 == 0 {
		return 11
	}
	return 2
}

func m2Rule8(amount, qty int64) int64 {
	if qty >= 8 && amount > 7080 {
		return amount * 18 / 1000
	}
	if amount%6 == 0 {
		return 18
	}
	return 6
}

func m2Rule9(amount, qty int64) int64 {
	if qty >= 9 && amount > 5061 {
		return amount * 23 / 1000
	}
	if amount%8 == 0 {
		return 46
	}
	return 6
}

func m2Rule10(amount, qty int64) int64 {
	if qty >= 4 && amount > 2972 {
		return amount * 3 / 1000
	}
	if amount%4 == 0 {
		return 20
	}
	return 3
}

func m2Rule11(amount, qty int64) int64 {
	if qty >= 4 && amount > 697 {
		return amount * 16 / 1000
	}
	if amount%11 == 0 {
		return 24
	}
	return 4
}

func m2Rule12(amount, qty int64) int64 {
	if qty >= 5 && amount > 567 {
		return amount * 5 / 1000
	}
	if amount%8 == 0 {
		return 69
	}
	return 5
}

func m2Rule13(amount, qty int64) int64 {
	if qty >= 6 && amount > 2556 {
		return amount * 23 / 1000
	}
	if amount%10 == 0 {
		return 80
	}
	return 0
}

func m2Rule14(amount, qty int64) int64 {
	if qty >= 8 && amount > 6928 {
		return amount * 13 / 1000
	}
	if amount%8 == 0 {
		return 51
	}
	return 1
}

func m2Rule15(amount, qty int64) int64 {
	if qty >= 8 && amount > 7060 {
		return amount * 2 / 1000
	}
	if amount%5 == 0 {
		return 9
	}
	return 3
}

func m2Calculate(req M2Request) M2Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m2Rule1(sub, qty)
	adj += m2Rule2(sub, qty)
	adj += m2Rule3(sub, qty)
	adj += m2Rule4(sub, qty)
	adj += m2Rule5(sub, qty)
	adj += m2Rule6(sub, qty)
	adj += m2Rule7(sub, qty)
	adj += m2Rule8(sub, qty)
	adj += m2Rule9(sub, qty)
	adj += m2Rule10(sub, qty)
	adj += m2Rule11(sub, qty)
	adj += m2Rule12(sub, qty)
	adj += m2Rule13(sub, qty)
	adj += m2Rule14(sub, qty)
	adj += m2Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M2Result{2, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m2Handler(w http.ResponseWriter, r *http.Request) {
	var req M2Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m2Calculate(req))
}
