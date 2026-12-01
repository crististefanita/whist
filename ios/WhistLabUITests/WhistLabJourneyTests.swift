import XCTest

final class WhistLabJourneyTests: XCTestCase {
    func testSharedMenusManualAndAutomaticHandsPersistAfterRelaunch() throws {
        continueAfterFailure=false
        let app=XCUIApplication()
        app.launchArguments=["-AppleLanguages","(en)","-AppleLocale","en_US"]
        app.launch()
        XCTContext.runActivity(named:"GIVEN the local shared home and a saved profile") { _ in
            tap(app,"Your name: You",prefix:true)
            let input=app.webViews.textFields.firstMatch
            XCTAssertTrue(input.waitForExistence(timeout:10));input.tap()
            input.typeText(String(repeating:XCUIKeyboardKey.delete.rawValue,count:20)+"TeoiOS")
            tap(app,"Save")
            XCTAssertTrue(element(app,"Your name: TeoiOS").waitForExistence(timeout:10))
        }
        XCTContext.runActivity(named:"WHEN a four-player Romanian match is configured") { _ in
            tap(app,"New game")
            tap(app,"Oh Hell")
            let wheel=app.pickerWheels.firstMatch
            if wheel.waitForExistence(timeout:2) {
                wheel.adjust(toPickerWheelValue:"Romanian (1–8–1)")
                let done=app.buttons["Done"];if done.exists { done.tap() }
            } else { tap(app,"Romanian (1–8–1)") }
            tap(app,"Start game")
            XCTAssertTrue(app.webViews.buttons["Place bid"].waitForExistence(timeout:30))
            capture("01 · Shared bidding table",app:app)
        }
        XCTContext.runActivity(named:"WHEN the human confirms advice and plays the first hand manually") { _ in
            tap(app,"Place bid")
            let card=app.webViews.buttons.matching(NSPredicate(format:"label MATCHES %@",".*[♠♣♥♦].*")).firstMatch
            XCTAssertTrue(card.waitForExistence(timeout:30));card.tap()
            XCTAssertTrue(app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("02 · Manual score and totals",app:app)
            tap(app,"Score history");tap(app,"Close")
        }
        XCTContext.runActivity(named:"WHEN AutoGame plays only the second hand") { _ in
            tap(app,"Next hand")
            XCTAssertTrue(app.webViews.buttons["Place bid"].waitForExistence(timeout:30))
            tap(app,"Auto play")
            XCTAssertTrue(app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("03 · AutoGame score and history",app:app)
            tap(app,"Main menu")
        }
        XCTContext.runActivity(named:"THEN achievements, rankings and rules use the shared routes") { _ in
            tap(app,"Achievements");tap(app,"Close")
            tap(app,"High scores");tap(app,"Close")
            tap(app,"How to play");tap(app,"Close")
            XCTAssertTrue(element(app,"Your name: TeoiOS").exists)
        }
        XCTContext.runActivity(named:"THEN profile and the scored match survive process termination") { _ in
            app.terminate();app.launch()
            XCTAssertTrue(element(app,"Your name: TeoiOS").waitForExistence(timeout:30))
            tap(app,"Resume game")
            XCTAssertTrue(app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("04 · Saved profile and score restored",app:app)
        }
    }

    private func element(_ app:XCUIApplication,_ label:String,prefix:Bool=false)->XCUIElement {
        app.webViews.descendants(matching:.any).matching(NSPredicate(format:prefix ? "label BEGINSWITH %@" : "label == %@",label)).firstMatch
    }
    private func tap(_ app:XCUIApplication,_ label:String,prefix:Bool=false) {
        let item=element(app,label,prefix:prefix)
        XCTAssertTrue(item.waitForExistence(timeout:30),label)
        XCTAssertTrue(item.isHittable,label);item.tap()
    }
    private func closeNotice(_ app:XCUIApplication) {
        let close=app.webViews.buttons["Close"]
        if close.exists&&close.isHittable { close.tap() }
    }
    private func capture(_ name:String,app:XCUIApplication) {
        let image=XCTAttachment(screenshot:app.screenshot());image.name=name;image.lifetime = .keepAlways;add(image)
    }
}
