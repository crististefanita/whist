import XCTest

/// Matched checkpoint captures complement the larger screenshot-free shared component matrix.
final class WhistLabParityTests: XCTestCase {
    private var observations:[[String:Any]]=[]
    override func tearDownWithError() throws {
        let data=try JSONSerialization.data(withJSONObject:["id":"IOS-ANDROID-MATCHED","observations":observations],options:[.prettyPrinted,.sortedKeys])
        let a=XCTAttachment(data:data,uniformTypeIdentifier:"public.json");a.name="Matched native viewport observations";a.lifetime = .keepAlways;add(a)
        XCUIApplication().terminate()
        try super.tearDownWithError()
    }
    func testMatchedCheckpointsKeepTheVisibleTableInsideTheNativeViewport() throws {
        continueAfterFailure=false
        let url=try XCTUnwrap(Bundle(for:Self.self).url(forResource:"android-ios-parity",withExtension:"json"))
        let fixture=try XCTUnwrap(JSONSerialization.jsonObject(with:Data(contentsOf:url)) as? [String:Any])
        let cases=try XCTUnwrap(fixture["cases"] as? [[String:Any]])
        let first=try XCTUnwrap(cases.first?["checkpoint"] as? String)
        let long=try XCTUnwrap(fixture["longHandCheckpoint"] as? String)
        for (caseID,checkpoint,language,scale) in [("IOS-ADVICE-NORMAL",first,"en",1.0),("IOS-LONG-HAND",long,"ro",1.3)] {
                let app=XCUIApplication()
                let record:[String:Any]=["name":"Tester","checkpoint":checkpoint,"progress":NSNull(),"rankings":NSNull()]
                app.launchEnvironment=["WHIST_UI_PROFILE":String(decoding:try JSONSerialization.data(withJSONObject:record),as:UTF8.self),
                    "WHIST_UI_FIXTURE_ID":UUID().uuidString,"WHIST_UI_LANGUAGE":language,"WHIST_UI_FONT_SCALE":String(scale)]
                app.launch()
                let resume=app.webViews.buttons[language=="en" ? "Resume game":"Reia partida"]
                XCTAssertTrue(resume.waitForExistence(timeout:30));resume.tap()
                let bid=app.webViews.buttons[language=="en" ? "Place bid":"Licitează"]
                XCTAssertTrue(bid.waitForExistence(timeout:30));XCTAssertTrue(bid.isHittable)
                let viewport=app.webViews.firstMatch.frame
                let image=XCTAttachment(screenshot:app.screenshot());image.name=caseID+" · "+language+" · text "+String(scale);image.lifetime = .keepAlways;add(image)
                if caseID=="IOS-LONG-HAND" {
                    let advised=try XCTUnwrap(fixture["expectedLongBid"] as? Int)
                    // Pressed WebKit controls may have a different native accessibility role.
                    let choice=app.webViews.descendants(matching:.any).matching(NSPredicate(format:"label == %@",String(advised))).firstMatch
                    let exists=choice.exists || choice.waitForExistence(timeout:5)
                    let visible=exists && choice.isHittable && viewport.insetBy(dx:-1,dy:-1).contains(choice.frame)
                    observations.append(["caseID":caseID,"language":language,"textScale":scale,"advice":advised,"expectedAdviceVisible":true,"actualAdviceVisible":visible,
                        "accessibleRole":exists ? String(describing:choice.elementType):"missing"])
                    XCTAssertTrue(visible,"The initial long-hand advice is visible without manual scrolling")
                }

                func rectangle(_ r:CGRect)->[Double] { [r.minX-viewport.minX,r.minY-viewport.minY,r.width,r.height].map(Double.init) }
                var elements:[[String:Any]]=[]
                let state=try XCTUnwrap(JSONSerialization.jsonObject(with:Data(checkpoint.utf8)) as? [String:Any])
                let players=try XCTUnwrap(state["players"] as? [[String:Any]])
                for player in players {
                    let name=try XCTUnwrap(player["name"] as? String)
                    let node=app.webViews.staticTexts[name].firstMatch
                    XCTAssertTrue(node.exists,name)
                    let bounds=node.frame
                    let inside=viewport.insetBy(dx:-1,dy:-1).contains(bounds)
                    XCTAssertTrue(inside,"A player label must be inside the local WebKit content viewport")
                    elements.append(["role":"player-name","text":name,"rectangle":rectangle(bounds),"expectedContained":true,"actualContained":inside])
                }
                let hand=SharedNativeControls.hand(app,language:language)
                XCTAssertTrue(hand.exists,"The shared localized hand group is accessible")
                let cards=hand.buttons
                let expectedCards=try XCTUnwrap(players[0]["hand"] as? [[String:Any]]).count
                observations.append(["caseID":caseID,"language":language,"textScale":scale,"viewport":[viewport.width,viewport.height],"expectedCards":expectedCards,"actualCards":cards.count])
                XCTAssertEqual(cards.count,expectedCards,"Every held face reaches native accessibility")
                for card in cards.allElementsBoundByIndex {
                    let bounds=card.frame
                    let visible=bounds.width>0 && bounds.height>0 && bounds.minY>=viewport.minY-1 && bounds.maxY<=viewport.maxY+1
                    XCTAssertTrue(visible,"Held card "+card.label+" must not be clipped vertically")
                    elements.append(["role":"held-card","text":card.label,"rectangle":rectangle(bounds),"expectedVerticallyContained":true,"actualVerticallyContained":visible])
                }
                for card in [cards.element(boundBy:0),cards.element(boundBy:expectedCards-1)] {
                    let bounds=SharedNativeControls.reveal(card,in:hand,viewport:viewport)
                    let reachable=viewport.insetBy(dx:-1,dy:-1).contains(bounds)
                    XCTAssertTrue(reachable,"The horizontal hand exposes both boundary cards completely")
                    elements.append(["role":"reachable-boundary-card","text":card.label,"rectangle":rectangle(bounds),"expectedContained":true,"actualContained":reachable])
                }
                observations.append(["caseID":caseID,"language":language,"textScale":scale,"viewport":[viewport.width,viewport.height],"elements":elements,"expectedCards":expectedCards,"actualCards":cards.count,
                    "bidControl":["text":bid.label,"rectangle":rectangle(bid.frame),"expectedHittable":true,"actualHittable":bid.isHittable]])
                app.terminate()
        }
    }
}
