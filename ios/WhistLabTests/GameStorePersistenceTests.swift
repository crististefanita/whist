import XCTest
@testable import WhistLab

@MainActor
final class GameStorePersistenceTests: XCTestCase {
    func testNativeCommandsPersistAndRestoreTheScoredHand() async throws {
        let suite = "whist-ios-tests.\(UUID().uuidString)"
        let defaults = try XCTUnwrap(UserDefaults(suiteName: suite))
        defer { defaults.removePersistentDomain(forName: suite) }
        let store = GameStore(defaults: defaults)
        store.start(playerCount: 4, mode: "ROMANIAN_WHIST", hard: false,
                    name: "Tester", streaks: true, bonus: 10, zeroGame: true)
        try await waitForCommand(store)
        XCTAssertEqual(store.game?.phase, "BIDDING")
        store.bid()
        try await waitForCommand(store)
        let card = try XCTUnwrap(store.game?.legalCards.first)
        store.play(card)
        try await waitForCommand(store)
        XCTAssertEqual(store.game?.phase, "SCORE")
        let scores = try XCTUnwrap(store.game?.players.map(\.totalScore))
        let reopened = GameStore(defaults: defaults)
        XCTAssertNil(reopened.errorMessage)
        XCTAssertEqual(reopened.game?.phase, "SCORE")
        XCTAssertEqual(reopened.game?.players.map(\.totalScore), scores)
        XCTAssertEqual(reopened.game?.scoreHistory.count, 1)
        reopened.newGame()
        XCTAssertNil(GameStore(defaults: defaults).game)
    }

    func testCorruptCheckpointIsReportedWithoutCreatingAPartialGame() throws {
        let suite = "whist-ios-tests.\(UUID().uuidString)"
        let defaults = try XCTUnwrap(UserDefaults(suiteName: suite))
        defer { defaults.removePersistentDomain(forName: suite) }
        defaults.set("not-base64", forKey: "whistlab.ios.checkpoint.v1")
        let store = GameStore(defaults: defaults)
        XCTAssertNil(store.game)
        XCTAssertNotNil(store.errorMessage)
        XCTAssertNil(defaults.string(forKey: "whistlab.ios.checkpoint.v1"))
    }

    private func waitForCommand(_ store: GameStore) async throws {
        for _ in 0..<300 {
            if !store.isBusy { break }
            try await Task.sleep(for: .milliseconds(50))
        }
        XCTAssertFalse(store.isBusy, "The native command finishes without blocking the main actor")
        XCTAssertNil(store.errorMessage)
    }
}
