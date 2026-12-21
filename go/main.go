package main

import (
	"cmp"
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"slices"
	"sync"
)

type Order struct {
	Customer string `json:"customer"`
	Category string `json:"category"`
	Status   string `json:"status"`
	Amount   int64  `json:"amount_cents"`
}

type Page struct {
	Orders []Order `json:"orders"`
}

type Customer struct {
	Customer string `json:"customer"`
	Total    int64  `json:"total_cents"`
}

type Report struct {
	Orders     int              `json:"orders"`
	Total      int64            `json:"total_cents"`
	ByCategory map[string]int64 `json:"by_category"`
	ByStatus   map[string]int   `json:"by_status"`
	Top        []Customer       `json:"top_customers"`
	P95        int64            `json:"p95_amount_cents"`
}

var client = &http.Client{Transport: &http.Transport{MaxIdleConns: 400, MaxIdleConnsPerHost: 400}}

func fetch(url string) ([]Order, error) {
	res, err := client.Get(url)
	if err != nil {
		return nil, err
	}
	defer res.Body.Close()
	if res.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("upstream %d", res.StatusCode)
	}
	var p Page
	err = json.NewDecoder(res.Body).Decode(&p)
	return p.Orders, err
}

func analyze(pages [][]Order) Report {
	r := Report{ByCategory: map[string]int64{}, ByStatus: map[string]int{}}
	customers := map[string]int64{}
	var amounts []int64
	for _, page := range pages {
		for _, o := range page {
			r.Orders++
			r.Total += o.Amount
			r.ByCategory[o.Category] += o.Amount
			r.ByStatus[o.Status]++
			customers[o.Customer] += o.Amount
			amounts = append(amounts, o.Amount)
		}
	}
	for c, t := range customers {
		r.Top = append(r.Top, Customer{c, t})
	}
	slices.SortFunc(r.Top, func(a, b Customer) int {
		return cmp.Or(cmp.Compare(b.Total, a.Total), cmp.Compare(a.Customer, b.Customer))
	})
	r.Top = r.Top[:min(5, len(r.Top))]
	slices.Sort(amounts)
	if n := len(amounts); n > 0 {
		r.P95 = amounts[(n*95+99)/100-1]
	}
	return r
}

func main() {
	upstream := cmp.Or(os.Getenv("UPSTREAM_URL"), "http://localhost:9000")
	http.HandleFunc("/health", func(w http.ResponseWriter, _ *http.Request) { w.Write([]byte("ok")) })
	http.HandleFunc("/report", func(w http.ResponseWriter, _ *http.Request) {
		pages := make([][]Order, 10)
		errs := make([]error, 10)
		var wg sync.WaitGroup
		for i := range 10 {
			wg.Go(func() { pages[i], errs[i] = fetch(fmt.Sprintf("%s/orders?page=%d", upstream, i+1)) })
		}
		wg.Wait()
		for _, err := range errs {
			if err != nil {
				http.Error(w, err.Error(), http.StatusBadGateway)
				return
			}
		}
		w.Header().Set("Content-Type", "application/json")
		json.NewEncoder(w).Encode(analyze(pages))
	})
	registerModules()
	log.Fatal(http.ListenAndServe(":"+cmp.Or(os.Getenv("PORT"), "8080"), nil))
}
