import AsyncHTTPClient
import Foundation
import Hummingbird

struct Order: Codable, Sendable {
    let customer: String
    let category: String
    let status: String
    let amount_cents: Int
}

struct Page: Codable, Sendable {
    let orders: [Order]
}

struct Customer: Codable, Sendable {
    let customer: String
    let total_cents: Int
}

struct Report: ResponseCodable {
    let orders: Int
    let total_cents: Int
    let by_category: [String: Int]
    let by_status: [String: Int]
    let top_customers: [Customer]
    let p95_amount_cents: Int
}

func analyze(_ pages: [Page]) -> Report {
    var total = 0
    var amounts: [Int] = []
    var byCategory: [String: Int] = [:]
    var byStatus: [String: Int] = [:]
    var customers: [String: Int] = [:]
    for page in pages {
        for o in page.orders {
            total += o.amount_cents
            amounts.append(o.amount_cents)
            byCategory[o.category, default: 0] += o.amount_cents
            byStatus[o.status, default: 0] += 1
            customers[o.customer, default: 0] += o.amount_cents
        }
    }
    let top = customers.map { Customer(customer: $0.key, total_cents: $0.value) }
        .sorted { ($1.total_cents, $0.customer) < ($0.total_cents, $1.customer) }
        .prefix(5)
    amounts.sort()
    let n = amounts.count
    return Report(
        orders: n, total_cents: total, by_category: byCategory, by_status: byStatus,
        top_customers: Array(top), p95_amount_cents: n > 0 ? amounts[(n * 95 + 99) / 100 - 1] : 0)
}

@main
struct Bench {
    static func main() async throws {
        let env = ProcessInfo.processInfo.environment
        let upstream = env["UPSTREAM_URL"] ?? "http://localhost:9000"
        var config = HTTPClient.Configuration()
        config.connectionPool.concurrentHTTP1ConnectionsPerHostSoftLimit = 400
        let client = HTTPClient(eventLoopGroupProvider: .singleton, configuration: config)

        let router = Router()
        router.get("health") { _, _ in "ok" }
        router.get("report") { _, _ -> Report in
            let pages = try await withThrowingTaskGroup(of: Page.self) { group in
                for p in 1...10 {
                    group.addTask {
                        let request = HTTPClientRequest(url: "\(upstream)/orders?page=\(p)")
                        let response = try await client.execute(request, timeout: .seconds(30))
                        guard response.status == .ok else { throw HTTPError(.badGateway) }
                        let body = try await response.body.collect(upTo: 4 * 1024 * 1024)
                        return try JSONDecoder().decode(Page.self, from: Data(body.readableBytesView))
                    }
                }
                return try await group.reduce(into: [Page]()) { $0.append($1) }
            }
            return analyze(pages)
        }
        registerModules(router)

        let app = Application(
            router: router,
            configuration: .init(address: .hostname("0.0.0.0", port: Int(env["PORT"] ?? "") ?? 8080)))
        try await app.runService()
        try await client.shutdown()
    }
}
