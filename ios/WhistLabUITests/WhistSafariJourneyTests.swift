import XCTest

/// A separate public-site acceptance: the bundled native journey retains its own evidence identity.
@MainActor final class WhistSafariJourneyTests: XCTestCase {
    private var comparisons:[[String:Any]]=[]
    private var currentStep="Setup"
    override func tearDownWithError() throws {
        let id=name.contains("testSavedProfileAndScore") ? "IOS-SAFARI-RESTART":"IOS-SAFARI-JOURNEY"
        let data=try JSONSerialization.data(withJSONObject:["id":id,"checks":comparisons],options:[.prettyPrinted,.sortedKeys])
        let attachment=XCTAttachment(data:data,uniformTypeIdentifier:"public.json")
        attachment.name="Safari journey expected and actual comparisons";attachment.lifetime = .keepAlways;add(attachment)
        try super.tearDownWithError()
    }
    private func check(_ name:String,_ actual:Bool){
        comparisons.append(["step":currentStep,"name":name,"expected":true,"actual":actual,"passed":actual]);XCTAssertTrue(actual,name)
    }
    private func element(_ app:XCUIApplication,_ label:String,prefix:Bool=false)->XCUIElement {
        app.webViews.descendants(matching:.any).matching(NSPredicate(format:prefix ? "label BEGINSWITH[c] %@":"label ==[c] %@",label)).firstMatch
    }
    private func tap(_ app:XCUIApplication,_ label:String,prefix:Bool=false){
        let item=element(app,label,prefix:prefix);check("Control exists: "+label,item.waitForExistence(timeout:30))
        check("Control is hittable: "+label,item.isHittable);item.tap()
    }
    private func capture(_ name:String,_ app:XCUIApplication){
        let image=XCTAttachment(screenshot:app.screenshot());image.name=name;image.lifetime = .keepAlways;add(image)
    }
    func testPublicWhistHandAndSavedProfile() async throws {
        continueAfterFailure=false
        let safari=XCUIApplication(bundleIdentifier:"com.apple.mobilesafari")
        currentStep="GIVEN the public site in iPhone Safari"
        // The workflow opens the public URL through simctl, outside the UI runner's restricted process.
        safari.activate()
        tap(safari,"Numele tău:",prefix:true)
        let input=safari.webViews.textFields.firstMatch
        check("The local profile field exists",input.waitForExistence(timeout:10));input.tap()
        input.typeText(String(repeating:XCUIKeyboardKey.delete.rawValue,count:(input.value as? String ?? "Tu").count)+"TeoSafari")
        tap(safari,"Salvează")
        check("The saved profile is visible",element(safari,"Numele tău: TeoSafari").waitForExistence(timeout:10))
        currentStep="WHEN a Romanian hand is played through the browser adapter"
        tap(safari,"Joc nou")
        // The default Oh Hell hand is bounded too; choose the one-card Romanian schedule explicitly.
        let mode=element(safari,"Varianta de joc")
        check("The variant selector exists",mode.waitForExistence(timeout:10));mode.tap()
        let option=safari.buttons["Românesc (1–8–1)"]
        if option.waitForExistence(timeout:3){option.tap()}
        else {
            let wheel=safari.pickerWheels.firstMatch;check("The variant picker exists",wheel.waitForExistence(timeout:3))
            wheel.adjust(toPickerWheelValue:"Românesc (1–8–1)");let done=safari.buttons["Done"];if done.exists{done.tap()}
        }
        tap(safari,"Începe partida")
        check("Bidding is available",element(safari,"Licitează").waitForExistence(timeout:30))
        capture("01 · Public Safari bidding and saved profile",safari)
        tap(safari,"Automat")
        let next=element(safari,"Mâna următoare"),close=element(safari,"Închide")
        let settled=XCTNSPredicateExpectation(predicate:NSPredicate{_,_ in next.exists||close.exists},object:nil)
        await fulfillment(of:[settled],timeout:40)
        check("AutoGame reaches score or its acknowledgement",next.exists||close.exists)
        if close.exists&&close.isHittable{close.tap()}
        check("The scored hand is available",next.waitForExistence(timeout:10))
        capture("02 · Public Safari score",safari)
        tap(safari,"Meniu principal")
        check("The local profile remains saved",element(safari,"Numele tău: TeoSafari").exists)
    }
    func testSavedProfileAndScoreAfterSafariRestart() throws {
        continueAfterFailure=false
        let safari=XCUIApplication(bundleIdentifier:"com.apple.mobilesafari")
        // The workflow terminates Safari and opens a new document before this separate probe.
        safari.activate()
        currentStep="THEN profile and score survive Safari process restart"
        check("The local profile survives",element(safari,"Numele tău: TeoSafari").waitForExistence(timeout:30))
        tap(safari,"Reia partida")
        check("The saved score survives",element(safari,"Mâna următoare").waitForExistence(timeout:15))
        capture("03 · Public Safari profile and score restored",safari)
    }
}
