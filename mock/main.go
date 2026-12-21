// Deterministische Upstream-API: 10 Seiten a 500 Bestellungen, beim Start vorserialisiert.
package main

import (
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"strconv"
	"time"
)

type order struct {
	ID       int    `json:"id"`
	Customer string `json:"customer"`
	Category string `json:"category"`
	Status   string `json:"status"`
	Amount   int64  `json:"amount_cents"`
}

func main() {
	cats := []string{"books", "electronics", "garden", "toys", "food", "fashion"}
	stats := []string{"paid", "open", "shipped", "cancelled"}
	seed := uint64(42)
	rnd := func(n int) int {
		seed = seed*6364136223846793005 + 1442695040888963407
		return int((seed >> 33) % uint64(n))
	}
	pages := map[string][]byte{}
	id := 0
	for p := 1; p <= 10; p++ {
		orders := make([]order, 500)
		for i := range orders {
			id++
			orders[i] = order{id, fmt.Sprintf("C%03d", rnd(200)), cats[rnd(len(cats))], stats[rnd(len(stats))], int64(100 + rnd(100000))}
		}
		b, err := json.Marshal(map[string]any{"page": p, "orders": orders})
		if err != nil {
			log.Fatal(err)
		}
		pages[strconv.Itoa(p)] = b
	}
	ms, _ := strconv.Atoi(os.Getenv("MOCK_DELAY_MS"))
	delay := time.Duration(ms) * time.Millisecond
	http.HandleFunc("/orders", func(w http.ResponseWriter, r *http.Request) {
		b, ok := pages[r.URL.Query().Get("page")]
		if !ok {
			http.NotFound(w, r)
			return
		}
		time.Sleep(delay)
		w.Header().Set("Content-Type", "application/json")
		w.Header().Set("Content-Length", strconv.Itoa(len(b)))
		w.Write(b)
	})
	port := os.Getenv("PORT")
	if port == "" {
		port = "9000"
	}
	log.Fatal(http.ListenAndServe(":"+port, nil))
}
