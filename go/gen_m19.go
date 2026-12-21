package main

import (
	"encoding/json"
	"net/http"
)

type M19Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M19Request struct {
	Customer string    `json:"customer"`
	Items    []M19Item `json:"items"`
}

type M19Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m19Rule1(amount, qty int64) int64 {
	if qty >= 4 && amount > 3870 {
		return amount * 7 / 1000
	}
	if amount%3 == 0 {
		return 5
	}
	return 0
}

func m19Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 5208 {
		return amount * 16 / 1000
	}
	if amount%3 == 0 {
		return 17
	}
	return 1
}

func m19Rule3(amount, qty int64) int64 {
	if qty >= 4 && amount > 5324 {
		return amount * 11 / 1000
	}
	if amount%7 == 0 {
		return 55
	}
	return 4
}

func m19Rule4(amount, qty int64) int64 {
	if qty >= 1 && amount > 6249 {
		return amount * 9 / 1000
	}
	if amount%6 == 0 {
		return 7
	}
	return 5
}

func m19Rule5(amount, qty int64) int64 {
	if qty >= 6 && amount > 8753 {
		return amount * 16 / 1000
	}
	if amount%6 == 0 {
		return 80
	}
	return 0
}

func m19Rule6(amount, qty int64) int64 {
	if qty >= 7 && amount > 1011 {
		return amount * 14 / 1000
	}
	if amount%10 == 0 {
		return 99
	}
	return 1
}

func m19Rule7(amount, qty int64) int64 {
	if qty >= 6 && amount > 8183 {
		return amount * 23 / 1000
	}
	if amount%2 == 0 {
		return 69
	}
	return 9
}

func m19Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 1989 {
		return amount * 19 / 1000
	}
	if amount%6 == 0 {
		return 22
	}
	return 6
}

func m19Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 3810 {
		return amount * 10 / 1000
	}
	if amount%2 == 0 {
		return 1
	}
	return 5
}

func m19Rule10(amount, qty int64) int64 {
	if qty >= 8 && amount > 2067 {
		return amount * 16 / 1000
	}
	if amount%13 == 0 {
		return 24
	}
	return 7
}

func m19Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 8940 {
		return amount * 9 / 1000
	}
	if amount%11 == 0 {
		return 21
	}
	return 4
}

func m19Rule12(amount, qty int64) int64 {
	if qty >= 4 && amount > 4293 {
		return amount * 16 / 1000
	}
	if amount%4 == 0 {
		return 15
	}
	return 1
}

func m19Rule13(amount, qty int64) int64 {
	if qty >= 8 && amount > 2213 {
		return amount * 21 / 1000
	}
	if amount%7 == 0 {
		return 46
	}
	return 1
}

func m19Rule14(amount, qty int64) int64 {
	if qty >= 7 && amount > 6965 {
		return amount * 29 / 1000
	}
	if amount%13 == 0 {
		return 12
	}
	return 6
}

func m19Rule15(amount, qty int64) int64 {
	if qty >= 1 && amount > 6594 {
		return amount * 7 / 1000
	}
	if amount%6 == 0 {
		return 34
	}
	return 6
}

func m19Calculate(req M19Request) M19Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m19Rule1(sub, qty)
	adj += m19Rule2(sub, qty)
	adj += m19Rule3(sub, qty)
	adj += m19Rule4(sub, qty)
	adj += m19Rule5(sub, qty)
	adj += m19Rule6(sub, qty)
	adj += m19Rule7(sub, qty)
	adj += m19Rule8(sub, qty)
	adj += m19Rule9(sub, qty)
	adj += m19Rule10(sub, qty)
	adj += m19Rule11(sub, qty)
	adj += m19Rule12(sub, qty)
	adj += m19Rule13(sub, qty)
	adj += m19Rule14(sub, qty)
	adj += m19Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M19Result{19, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m19Handler(w http.ResponseWriter, r *http.Request) {
	var req M19Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m19Calculate(req))
}
