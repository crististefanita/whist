import XCTest
@testable import WhistLab

final class WhistLabBridgeSmokeTests: XCTestCase {
    func testSharedEnginePlaysAndRestoresACompleteRomanianHand() throws {
        let initial = try Self.state(WhistGameBridge.startGame(
            withPlayerCount: 4,
            mode: "ROMANIAN_WHIST",
            difficulty: "NORMAL",
            humanName: "Tester",
            streakBonuses: false,
            streakPoints: 5,
            allowZeroGame: false,
            seed: 20261107))

        XCTAssertEqual(initial["phase"] as? String, "BIDDING")
        XCTAssertEqual(initial["handSize"] as? Int, 1)
        XCTAssertEqual(initial["biddingSeat"] as? Int, 0)
        let allowedBids = try XCTUnwrap(initial["allowedBids"] as? [Int])
        let bid: Int
        if let recommended = initial["recommendedBid"] as? Int {
            bid = recommended
        } else {
            bid = try XCTUnwrap(allowedBids.first)
        }

        let playing = try Self.state(WhistGameBridge.submitBid(withBid: Int32(bid)))
        XCTAssertEqual(playing["phase"] as? String, "PLAYING")
        let legalCards = try XCTUnwrap(playing["legalCards"] as? [[String: Any]])
        let card = try XCTUnwrap(legalCards.first)

        let completedJson = try XCTUnwrap(WhistGameBridge.playCard(
            withSuitName: try XCTUnwrap(card["suit"] as? String),
            rank: Int32(try XCTUnwrap(card["rank"] as? Int))))
        let completedHand = try Self.state(completedJson)
        XCTAssertEqual(completedHand["phase"] as? String, "SCORE")
        XCTAssertEqual((completedHand["history"] as? [[String: Any]])?.count, 4)
        XCTAssertEqual((completedHand["scoreHistory"] as? [[String: Any]])?.count, 1)

        let checkpoint = try XCTUnwrap(WhistGameBridge.saveCheckpoint())
        XCTAssertFalse(checkpoint.isEmpty)
        XCTAssertEqual(completedJson, WhistGameBridge.restoreGame(withCheckpoint: checkpoint))
    }

    func testInvalidCheckpointReturnsBridgeErrorWithoutObjectiveCException() throws {
        let response = try Self.state(WhistGameBridge.restoreGame(withCheckpoint: "not-base64"))
        XCTAssertNotNil(response["error"] as? String)
        XCTAssertTrue(try XCTUnwrap(WhistGameBridge.currentState()).isEmpty)
    }

    func testSeventeenCardCheckpointRestoresOnThreePlayerDescending() throws {
        let json = try XCTUnwrap(WhistGameBridge.startGame(
            withPlayerCount: 3, mode: "DESCENDING", difficulty: "NORMAL",
            humanName: "Tester", streakBonuses: false, streakPoints: 5,
            allowZeroGame: false, seed: 20261201))
        let initial = try Self.state(json)
        XCTAssertEqual(initial["handSize"] as? Int, 17)
        XCTAssertEqual((initial["hand"] as? [Any])?.count, 17)
        let checkpoint = try XCTUnwrap(WhistGameBridge.saveCheckpoint())
        XCTAssertFalse(checkpoint.isEmpty)
        XCTAssertEqual(json, WhistGameBridge.restoreGame(withCheckpoint: checkpoint))
    }

    func testRejectedBidKeepsTheNativeSessionPlayable() throws {
        let initial = try XCTUnwrap(WhistGameBridge.startGame(
            withPlayerCount: 4, mode: "ROMANIAN_WHIST", difficulty: "HARD",
            humanName: "Tester", streakBonuses: true, streakPoints: 10,
            allowZeroGame: true, seed: 20261201))
        XCTAssertNil(try Self.state(initial)["error"])
        XCTAssertNotNil(try Self.state(WhistGameBridge.submitBid(withBid: 99))["error"])
        XCTAssertEqual(initial, WhistGameBridge.currentState())
    }

    func testHumanAdviceKeepsTheAndroidRegressionWithNormalOrHardOpponents() throws {
        let fixtureURL = try XCTUnwrap(Bundle(for: Self.self)
            .url(forResource: "android-ios-parity", withExtension: "json"))
        let fixture = try JSONDecoder().decode(AdviceFixture.self, from: Data(contentsOf: fixtureURL))
        XCTAssertEqual(fixture.schemaVersion, 1)
        XCTAssertEqual(fixture.cases.count, 2)
        for scenario in fixture.cases {
            let initial = try Self.state(WhistGameBridge.startGame(
                withPlayerCount: Int32(fixture.playerCount), mode: fixture.mode,
                difficulty: scenario.difficulty, humanName: fixture.humanName,
                streakBonuses: fixture.streakBonuses, streakPoints: Int32(fixture.streakPoints),
                allowZeroGame: fixture.allowZeroGame, seed: fixture.seed))
            XCTAssertEqual(initial["phase"] as? String, "BIDDING", scenario.id)
            XCTAssertEqual(initial["biddingSeat"] as? Int, 0, scenario.id)
            XCTAssertEqual(initial["recommendedBid"] as? Int, scenario.expectedBid, scenario.id)
            let players = try XCTUnwrap(initial["players"] as? [[String: Any]])
            XCTAssertTrue(players[0]["bid"] is NSNull, "Advice does not submit the human bid")
        }
    }

    private struct AdviceFixture: Decodable {
        let schemaVersion: Int
        let playerCount: Int
        let mode: String
        let humanName: String
        let streakBonuses: Bool
        let streakPoints: Int
        let allowZeroGame: Bool
        let seed: Int64
        let cases: [Scenario]

        struct Scenario: Decodable {
            let id: String
            let difficulty: String
            let expectedBid: Int
        }
    }

    private static func state(_ json: String) throws -> [String: Any] {
        try XCTUnwrap(JSONSerialization.jsonObject(with: Data(json.utf8)) as? [String: Any])
    }
}
