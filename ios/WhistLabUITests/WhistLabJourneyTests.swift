import XCTest

final class WhistLabJourneyTests: XCTestCase {
    private var comparisons:[[String:Any]]=[]
    private var currentStep="Setup"
    override func tearDownWithError() throws {
        let data=try JSONSerialization.data(withJSONObject:["id":"IOS-LOCAL-JOURNEY","checks":comparisons],options:[.prettyPrinted,.sortedKeys])
        let attachment=XCTAttachment(data:data,uniformTypeIdentifier:"public.json")
        attachment.name="iOS journey expected and actual comparisons";attachment.lifetime = .keepAlways;add(attachment)
        try super.tearDownWithError()
    }
    private func step(_ title:String,_ body:()->Void){ currentStep=title;XCTContext.runActivity(named:title){_ in body()} }
    private func check(_ name:String,_ actual:Bool){comparisons.append(["step":currentStep,"name":name,"expected":true,"actual":actual,"passed":actual]);XCTAssertTrue(actual,name)}
    func testSharedMenusManualAndAutomaticHandsPersistAfterRelaunch() throws {
        continueAfterFailure=false
        let app=XCUIApplication()
        app.launchArguments=["-AppleLanguages","(en)","-AppleLocale","en_US"]
        app.launch()
        step("GIVEN the local shared home and a saved profile") {
            tap(app,"Your name: You",prefix:true)
            let input=app.webViews.textFields.firstMatch
            check("Profile input exists",input.waitForExistence(timeout:10));input.tap()
            input.typeText(String(repeating:XCUIKeyboardKey.delete.rawValue,count:20)+"TeoiOS")
            tap(app,"Save")
            check("Saved name is visible",element(app,"Your name: TeoiOS").waitForExistence(timeout:10))
        }
        step("WHEN a four-player Romanian match is configured") {
            tap(app,"New game")
            let mode=element(app,"Game type")
            let actual=mode.value as? String ?? "<missing>"
            comparisons.append(["step":currentStep,"name":"Initial variant","expected":"Oh Hell","actual":actual,"passed":actual=="Oh Hell"])
            XCTAssertEqual(actual,"Oh Hell")
            tap(app,"Game type")
            let wheel=app.pickerWheels.firstMatch
            if wheel.waitForExistence(timeout:2) {
                wheel.adjust(toPickerWheelValue:"Romanian (1–8–1)")
                let done=app.buttons["Done"];if done.exists { done.tap() }
            } else { tap(app,"Romanian (1–8–1)") }
            tap(app,"Start game")
            check("Manual bidding is available",app.webViews.buttons["Place bid"].waitForExistence(timeout:30))
            capture("01 · Shared bidding table",app:app)
        }
        step("WHEN the human confirms advice and plays the first hand manually") {
            tap(app,"Place bid")
            let card=app.webViews.buttons.matching(NSPredicate(format:"label MATCHES %@",".*[♠♣♥♦].*")).firstMatch
            check("A legal human card is accessible",card.waitForExistence(timeout:30));card.tap()
            check("The hand reaches score",app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("02 · Manual score and totals",app:app)
            tap(app,"Score history");tap(app,"Close")
        }
        step("WHEN AutoGame plays only the second hand") {
            tap(app,"Next hand")
            check("Manual bidding is available",app.webViews.buttons["Place bid"].waitForExistence(timeout:30))
            tap(app,"Auto play")
            check("The hand reaches score",app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("03 · AutoGame score and history",app:app)
            tap(app,"Main menu")
        }
        step("THEN achievements, rankings and rules use the shared routes") {
            tap(app,"Achievements");tap(app,"Close")
            tap(app,"High scores");tap(app,"Close")
            tap(app,"How to play");tap(app,"Close")
            check("Navigation preserves the profile",element(app,"Your name: TeoiOS").exists)
        }
        step("THEN profile and the scored match survive process termination") {
            app.terminate();app.launch()
            check("Process restart preserves the profile",element(app,"Your name: TeoiOS").waitForExistence(timeout:30))
            tap(app,"Resume game")
            check("The hand reaches score",app.webViews.buttons["Next hand"].waitForExistence(timeout:30))
            closeNotice(app)
            capture("04 · Saved profile and score restored",app:app)
        }
    }

    private func element(_ app:XCUIApplication,_ label:String,prefix:Bool=false)->XCUIElement {
        app.webViews.descendants(matching:.any).matching(NSPredicate(format:prefix ? "label BEGINSWITH %@" : "label == %@",label)).firstMatch
    }
    private func tap(_ app:XCUIApplication,_ label:String,prefix:Bool=false) {
        let item=element(app,label,prefix:prefix)
        check("Control exists: "+label,item.waitForExistence(timeout:30))
        check("Control is hittable: "+label,item.isHittable);item.tap()
    }
    private func closeNotice(_ app:XCUIApplication) {
        let close=app.webViews.buttons["Close"]
        if close.waitForExistence(timeout:1)&&close.isHittable { close.tap() }
    }
    private func capture(_ name:String,app:XCUIApplication) {
        let image=XCTAttachment(screenshot:app.screenshot());image.name=name;image.lifetime = .keepAlways;add(image)
    }
}
