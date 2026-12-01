import XCTest

final class WhistLabJourneyTests: XCTestCase {
    private var comparisons:[[String:Any]]=[]
    private var currentStep="Setup"
    override func tearDownWithError() throws {
        let data=try JSONSerialization.data(withJSONObject:["id":"IOS-LOCAL-JOURNEY","checks":comparisons],options:[.prettyPrinted,.sortedKeys])
        let attachment=XCTAttachment(data:data,uniformTypeIdentifier:"public.json")
        attachment.name="iOS journey expected and actual comparisons";attachment.lifetime = .keepAlways;add(attachment)
        if testRun?.failureCount == 0 { XCUIApplication().terminate() }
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
            check("Profile input exists",available(input,timeout:10));input.tap()
            input.typeText(String(repeating:XCUIKeyboardKey.delete.rawValue,count:(input.value as? String ?? "You").count)+"TeoiOS")
            tap(app,"Save")
            check("Saved name is visible",available(element(app,"Your name: TeoiOS"),timeout:10))
        }
        step("WHEN a four-player Romanian match is configured") {
            tap(app,"New game")
            let mode=element(app,"Game type")
            let actual=mode.value as? String ?? "<missing>"
            comparisons.append(["step":currentStep,"name":"Initial variant","expected":"Oh Hell","actual":actual,"passed":actual=="Oh Hell"])
            XCTAssertEqual(actual,"Oh Hell")
            tap(app,"Game type")
            SharedNativeControls.chooseRomanian(app)
            check("The selected variant is Romanian",mode.value as? String == "Romanian (1–8–1)")
            tap(app,"Start game")
            check("Manual bidding is available",available(app.webViews.buttons["Place bid"]))
            capture("01 · Shared bidding table",app:app)
        }
        step("WHEN the human confirms advice and plays the first hand manually") {
            tap(app,"Place bid")
            let card=SharedNativeControls.hand(app).buttons.firstMatch
            let actionable=XCTNSPredicateExpectation(predicate:NSPredicate(format:"exists == true AND enabled == true AND hittable == true"),object:card)
            check("A legal human card is actionable",XCTWaiter.wait(for:[actionable],timeout:30) == .completed);card.tap()
            waitForScore(app)
            capture("02 · Manual score and totals",app:app)
            tap(app,"Score history");tap(app,"Close")
        }
        step("WHEN AutoGame plays only the second hand") {
            tap(app,"Next hand")
            check("Manual bidding is available",app.webViews.buttons["Place bid"].waitForExistence(timeout:30))
            tap(app,"Auto play")
            waitForScore(app)
            capture("03 · AutoGame score and history",app:app)
            tap(app,"Main menu")
        }
        step("THEN returning home preserves the profile") {
            check("Navigation preserves the profile",element(app,"Your name: TeoiOS").exists)
        }
        step("THEN profile and the scored match survive process termination") {
            app.terminate();app.launch()
            check("Process restart preserves the profile",available(element(app,"Your name: TeoiOS")))
            tap(app,"Resume game")
            check("The saved score is restored",available(app.webViews.buttons["Next hand"]))
            check("Reopening does not repeat an achievement acknowledgement",!app.webViews.buttons.matching(NSPredicate(format:"label ==[c] %@","Close")).firstMatch.exists)
            capture("04 · Saved profile and score restored",app:app)
        }
    }

    private func element(_ app:XCUIApplication,_ label:String,prefix:Bool=false)->XCUIElement {
        app.webViews.descendants(matching:.any).matching(NSPredicate(format:prefix ? "label BEGINSWITH[c] %@" : "label ==[c] %@",label)).firstMatch
    }
    private func available(_ item:XCUIElement,timeout:TimeInterval=30)->Bool {
        item.exists || item.waitForExistence(timeout:timeout)
    }
    private func tap(_ app:XCUIApplication,_ label:String,prefix:Bool=false) {
        let item=element(app,label,prefix:prefix)
        check("Control exists: "+label,available(item))
        check("Control is hittable: "+label,item.isHittable);item.tap()
    }
    private func waitForScore(_ app:XCUIApplication) {
        let next=app.webViews.buttons["Next hand"]
        let close=app.webViews.buttons.matching(NSPredicate(format:"label ==[c] %@","Close")).firstMatch
        let ready=XCTNSPredicateExpectation(predicate:NSPredicate{_,_ in next.exists || close.exists},object:nil)
        check("Score or its achievement acknowledgement is available",XCTWaiter.wait(for:[ready],timeout:30) == .completed)
        if close.exists&&close.isHittable { close.tap() }
        check("The hand reaches score",available(next))
    }
    private func capture(_ name:String,app:XCUIApplication) {
        let image=XCTAttachment(screenshot:app.screenshot());image.name=name;image.lifetime = .keepAlways;add(image)
    }
}
