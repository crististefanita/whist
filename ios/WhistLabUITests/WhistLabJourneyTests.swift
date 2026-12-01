import XCTest

final class WhistLabJourneyTests: XCTestCase {
    func testBidPlayScoreAndRelaunchKeepTheSameHand() throws {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launchArguments = ["-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()
        let start = app.buttons["setup.start"]
        XCTAssertTrue(start.waitForExistence(timeout: 20), "A fresh install opens setup")
        start.tap()
        let bid = app.buttons["game.bid"]
        reveal(bid, in: app)
        let heldCard = app.buttons.matching(NSPredicate(format: "identifier BEGINSWITH 'game.card.'")).firstMatch
        XCTAssertTrue(heldCard.exists, "The human sees the held card before choosing a bid")
        XCTAssertFalse(heldCard.isEnabled, "Bidding does not play a card")
        capture("01 · Native bidding", app: app)
        bid.tap()
        let card = app.buttons.matching(NSPredicate(format: "identifier BEGINSWITH 'game.card.'")).firstMatch
        reveal(card, in: app)
        XCTAssertTrue(card.isEnabled, "The engine offers a legal human action")
        card.tap()
        let score = app.staticTexts["game.score"]
        reveal(score, in: app)
        XCTAssertEqual(score.label, "Hand complete")
        let handBeforeRelaunch = app.staticTexts["game.hand"].label
        capture("02 · Completed hand", app: app)
        app.terminate()
        app.launch()
        reveal(app.staticTexts["game.score"], in: app)
        XCTAssertEqual(app.staticTexts["game.score"].label, "Hand complete")
        XCTAssertEqual(app.staticTexts["game.hand"].label, handBeforeRelaunch)
        capture("03 · Saved score after relaunch", app: app)
        let next = app.buttons["game.nextHand"]
        reveal(next, in: app)
        next.tap()
        reveal(app.buttons["game.bid"], in: app)
        XCTAssertTrue(app.staticTexts["game.hand"].label.contains("HAND 2"))
    }

    private func reveal(_ element: XCUIElement, in app: XCUIApplication) {
        XCTAssertTrue(element.waitForExistence(timeout: 30))
        for _ in 0..<8 {
            if element.isHittable { return }
            app.swipeUp()
        }
        XCTAssertTrue(element.isHittable, "The action is reachable on the native screen")
    }

    private func capture(_ name: String, app: XCUIApplication) {
        let attachment = XCTAttachment(screenshot: app.screenshot())
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
