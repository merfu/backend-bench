package main

import (
	"encoding/json"
	"net/http"
)

type M34Item struct {
	Sku   string `json:"sku"`
	Qty   int64  `json:"qty"`
	Price int64  `json:"price_cents"`
}

type M34Request struct {
	Customer string    `json:"customer"`
	Items    []M34Item `json:"items"`
}

type M34Result struct {
	Module   int    `json:"module"`
	Customer string `json:"customer"`
	Items    int    `json:"items"`
	Subtotal int64  `json:"subtotal_cents"`
	Discount int64  `json:"discount_cents"`
	Tax      int64  `json:"tax_cents"`
	Total    int64  `json:"total_cents"`
}

func m34Rule1(amount, qty int64) int64 {
	if qty >= 3 && amount > 1038 {
		return amount * 9 / 1000
	}
	if amount%12 == 0 {
		return 13
	}
	return 9
}

func m34Rule2(amount, qty int64) int64 {
	if qty >= 2 && amount > 6216 {
		return amount * 7 / 1000
	}
	if amount%9 == 0 {
		return 80
	}
	return 6
}

func m34Rule3(amount, qty int64) int64 {
	if qty >= 1 && amount > 1395 {
		return amount * 8 / 1000
	}
	if amount%8 == 0 {
		return 75
	}
	return 0
}

func m34Rule4(amount, qty int64) int64 {
	if qty >= 8 && amount > 1394 {
		return amount * 20 / 1000
	}
	if amount%5 == 0 {
		return 32
	}
	return 3
}

func m34Rule5(amount, qty int64) int64 {
	if qty >= 1 && amount > 3111 {
		return amount * 30 / 1000
	}
	if amount%11 == 0 {
		return 23
	}
	return 5
}

func m34Rule6(amount, qty int64) int64 {
	if qty >= 1 && amount > 7961 {
		return amount * 10 / 1000
	}
	if amount%8 == 0 {
		return 78
	}
	return 4
}

func m34Rule7(amount, qty int64) int64 {
	if qty >= 8 && amount > 1606 {
		return amount * 8 / 1000
	}
	if amount%12 == 0 {
		return 50
	}
	return 9
}

func m34Rule8(amount, qty int64) int64 {
	if qty >= 4 && amount > 7274 {
		return amount * 10 / 1000
	}
	if amount%8 == 0 {
		return 92
	}
	return 7
}

func m34Rule9(amount, qty int64) int64 {
	if qty >= 1 && amount > 4487 {
		return amount * 3 / 1000
	}
	if amount%4 == 0 {
		return 22
	}
	return 5
}

func m34Rule10(amount, qty int64) int64 {
	if qty >= 7 && amount > 3556 {
		return amount * 1 / 1000
	}
	if amount%6 == 0 {
		return 51
	}
	return 8
}

func m34Rule11(amount, qty int64) int64 {
	if qty >= 6 && amount > 2382 {
		return amount * 11 / 1000
	}
	if amount%10 == 0 {
		return 50
	}
	return 5
}

func m34Rule12(amount, qty int64) int64 {
	if qty >= 7 && amount > 1572 {
		return amount * 4 / 1000
	}
	if amount%8 == 0 {
		return 45
	}
	return 8
}

func m34Rule13(amount, qty int64) int64 {
	if qty >= 4 && amount > 6846 {
		return amount * 7 / 1000
	}
	if amount%9 == 0 {
		return 37
	}
	return 5
}

func m34Rule14(amount, qty int64) int64 {
	if qty >= 4 && amount > 7636 {
		return amount * 2 / 1000
	}
	if amount%6 == 0 {
		return 86
	}
	return 0
}

func m34Rule15(amount, qty int64) int64 {
	if qty >= 6 && amount > 3054 {
		return amount * 8 / 1000
	}
	if amount%13 == 0 {
		return 17
	}
	return 1
}

func m34Calculate(req M34Request) M34Result {
	var sub, qty, adj int64
	for _, it := range req.Items {
		sub += it.Qty * it.Price
		qty += it.Qty
	}
	adj += m34Rule1(sub, qty)
	adj += m34Rule2(sub, qty)
	adj += m34Rule3(sub, qty)
	adj += m34Rule4(sub, qty)
	adj += m34Rule5(sub, qty)
	adj += m34Rule6(sub, qty)
	adj += m34Rule7(sub, qty)
	adj += m34Rule8(sub, qty)
	adj += m34Rule9(sub, qty)
	adj += m34Rule10(sub, qty)
	adj += m34Rule11(sub, qty)
	adj += m34Rule12(sub, qty)
	adj += m34Rule13(sub, qty)
	adj += m34Rule14(sub, qty)
	adj += m34Rule15(sub, qty)
	discount := adj % (sub/2 + 1)
	tax := (sub - discount) * 19 / 100
	return M34Result{34, req.Customer, len(req.Items), sub, discount, tax, sub - discount + tax}
}

func m34Handler(w http.ResponseWriter, r *http.Request) {
	var req M34Request
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, err.Error(), http.StatusBadRequest)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(m34Calculate(req))
}
