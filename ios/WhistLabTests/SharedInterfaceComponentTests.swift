import XCTest
import WebKit
import UIKit
@testable import WhistLab

private let textScaleSerializationTolerance = 0.0000001

private func matchesTextScale(_ actual:Double?, _ expected:Double) -> Bool {
    guard let actual,actual.isFinite,expected.isFinite,actual>0,expected>0 else { return false }
    return abs(actual-expected)<=textScaleSerializationTolerance
}

private func admittedBundle() throws -> SharedInterfaceBundle {
    try SharedInterfaceBundle(root:XCTUnwrap(Bundle.main.url(forResource:"SharedInterface",withExtension:nil)),
        expectedFingerprint:XCTUnwrap(Bundle.main.object(forInfoDictionaryKey:"WhistSharedInputFingerprint") as? String))
}

final class SharedInterfaceAssetTests: XCTestCase {
    func testPackagedBytesAndLocalOnlyConfigurationAreAdmitted() throws {
        let bundle=try admittedBundle()
        XCTAssertGreaterThan(bundle.manifest.files.count,15)
        XCTAssertTrue(try XCTUnwrap(String(data:XCTUnwrap(bundle.data(named:"index.html")),encoding:.utf8)).contains("connect-src 'none'"))
        let ats=try XCTUnwrap(Bundle.main.object(forInfoDictionaryKey:"NSAppTransportSecurity") as? [String:Any])
        XCTAssertEqual(ats["NSAllowsLocalNetworking"] as? Bool,true)
        XCTAssertNil(ats["NSAllowsArbitraryLoads"])
    }

    func testChangedMissingAndUnlistedAssetsAreRefused() throws {
        let original=try admittedBundle()
        let root=FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        try FileManager.default.copyItem(at:original.root,to:root)
        defer { try? FileManager.default.removeItem(at:root) }
        let expected=original.manifest.inputFingerprint
        try Data("changed".utf8).write(to:root.appendingPathComponent("table.css"))
        XCTAssertThrowsError(try SharedInterfaceBundle(root:root,expectedFingerprint:expected))
        try FileManager.default.removeItem(at:root.appendingPathComponent("table.css"))
        XCTAssertThrowsError(try SharedInterfaceBundle(root:root,expectedFingerprint:expected))
        try FileManager.default.copyItem(at:original.root.appendingPathComponent("table.css"),to:root.appendingPathComponent("table.css"))
        try Data("unlisted".utf8).write(to:root.appendingPathComponent("foreign.mjs"))
        XCTAssertThrowsError(try SharedInterfaceBundle(root:root,expectedFingerprint:expected))
        XCTAssertThrowsError(try SharedInterfaceBundle(root:original.root,expectedFingerprint:String(repeating:"0",count:64)))
    }

    func testHttpRouteServesModulesAndRefusesForeignOrEscapingRequests() throws {
        let bundle=try admittedBundle(), host="localhost:47913", prefix="/case/"
        func response(_ target:String,method:String="GET",authority:String?=nil)->LocalAssetResponse {
            LocalAssetRequest.response(Data("\(method) \(target) HTTP/1.1\r\nHost: \(authority ?? host)\r\n\r\n".utf8),host:host,prefix:prefix,bundle:bundle)
        }
        XCTAssertEqual(response("/case/table.mjs?v=1").status,200)
        XCTAssertEqual(response("/case/table.mjs").type,"text/javascript; charset=utf-8")
        let head=response("/case/table.css",method:"HEAD")
        XCTAssertEqual(head.status,200)
        XCTAssertTrue(String(decoding:head.wire(),as:UTF8.self).hasSuffix("\r\n\r\n"))
        for path in ["/other/table.mjs","/case/../index.html","/case/%2e%2e%2findex.html","/case/%252e%252e","/case/foreign.mjs","http://foreign/case/table.mjs"] {
            XCTAssertEqual(response(path).status,404,path)
        }
        XCTAssertEqual(response("/case/table.mjs",method:"POST").status,405)
        XCTAssertEqual(response("/case/table.mjs",authority:"foreign.example").status,403)
    }

    func testOccupiedPortIsReportedWithoutChangingTheOrigin() async throws {
        let first=LocalAssetHost(bundle:try admittedBundle(),port:0)
        defer { first.stop() }
        let url:URL=try await withCheckedThrowingContinuation { continuation in first.start { continuation.resume(with:$0) } }
        XCTAssertEqual(url.host,"localhost")
        let second=LocalAssetHost(bundle:try admittedBundle(),port:UInt16(try XCTUnwrap(url.port)))
        defer { second.stop() }
        let rejected=expectation(description:"An occupied origin must not silently change its port")
        second.start { result in
            if case .failure=result { rejected.fulfill() }
            else { XCTFail("The occupied origin was unexpectedly reused") }
        }
        await fulfillment(of:[rejected],timeout:8)
    }
}

@MainActor
final class SharedInterfaceRuntimeTests: XCTestCase {
    func testTextScaleComparisonAdmitsSerializationNoiseOnly() {
        for value in [1.3,1.2999999375,1.3000000625] { XCTAssertTrue(matchesTextScale(value,1.3)) }
        for value in [0,-1,1.0,1.29999,1.30001,Double.nan,Double.infinity] { XCTAssertFalse(matchesTextScale(value,1.3)) }
        XCTAssertFalse(matchesTextScale(nil,1.3));XCTAssertFalse(matchesTextScale(1.3,Double.nan))
    }

    private func ready(_ controller:WebGameController) async throws {
        for _ in 0..<600 {
            if let error=controller.failure { XCTFail(error);throw NSError(domain:"WhistUI",code:1) }
            if controller.ready,
               (try? await controller.webView.callAsyncJavaScript("return !!document.querySelector('.whist-home .primary') && document.querySelector('#table')?.getAttribute('aria-busy')==='false';",arguments:[:],in:nil,contentWorld:.page)) as? Bool == true { return }
            try await Task.sleep(for:.milliseconds(50))
        }
        XCTFail("The local shared interface did not become ready")
        throw NSError(domain:"WhistUI",code:2)
    }

    func testRealWebKitWorkerUsesTheSharedAndroidConformanceCases() async throws {
        let controller=WebGameController(port:0,dataStore:.nonPersistent())
        let scene=try XCTUnwrap(UIApplication.shared.connectedScenes.compactMap{$0 as? UIWindowScene}.first)
        let previous=scene.windows.first(where:{$0.isKeyWindow})
        let window=UIWindow(windowScene:scene),host=UIViewController()
        window.rootViewController=host;window.makeKeyAndVisible()
        host.view.addSubview(controller.webView)
        host.view.layoutIfNeeded()
        controller.webView.frame=host.view.safeAreaLayoutGuide.layoutFrame
        defer { window.rootViewController=nil;window.isHidden=true;window.windowScene=nil;previous?.makeKeyAndVisible() }
        controller.start()
        try await ready(controller)
        let fixtureURL=try XCTUnwrap(Bundle(for:Self.self).url(forResource:"android-ios-parity",withExtension:"json"))
        let fixture=try JSONSerialization.jsonObject(with:Data(contentsOf:fixtureURL))
        let moduleURL=try XCTUnwrap(Bundle(for:Self.self).url(forResource:"local-game-conformance",withExtension:"mjs"))
        let module=try String(contentsOf:moduleURL,encoding:.utf8).replacingOccurrences(of:"export async function",with:"async function")
        let code=module+"""

        const {localTransport}=await import(new URL('local-transport.mjs',location.href));
        const key='whistlab:pages:profile:v1';
        return await verifyLocalGameConformance({createTransport:()=>localTransport(),
          readRecord:()=>JSON.parse(localStorage.getItem(key)),writeRecord:value=>localStorage.setItem(key,JSON.stringify(value))},fixture);
        """
        let result=try await controller.webView.callAsyncJavaScript(code,arguments:["fixture":fixture],in:nil,contentWorld:.page)
        var checks=try XCTUnwrap(result as? [[String:Any]])
        defer {
            if let data=try? JSONSerialization.data(withJSONObject:checks,options:[.prettyPrinted,.sortedKeys]) {
                let attachment=XCTAttachment(data:data,uniformTypeIdentifier:"public.json")
                attachment.name="Shared Android–iOS component comparisons";attachment.lifetime = .keepAlways;add(attachment)
            }
        }
        XCTAssertGreaterThan(checks.count,30)
        for check in checks { XCTAssertEqual(check["passed"] as? Bool,true,check["name"] as? String ?? "Shared check") }
        let before=try await controller.webView.callAsyncJavaScript("return localStorage.getItem('whistlab:pages:profile:v1');",arguments:[:],in:nil,contentWorld:.page) as? String
        controller.reload()
        try await ready(controller)
        let after=try await controller.webView.callAsyncJavaScript("return localStorage.getItem('whistlab:pages:profile:v1');",arguments:[:],in:nil,contentWorld:.page) as? String
        XCTAssertEqual(before,after,"A reloaded native page keeps the profile, checkpoint, achievement IDs and rankings")
        let supported=try await controller.webView.callAsyncJavaScript("return isSecureContext && typeof Worker==='function';",arguments:[:],in:nil,contentWorld:.page) as? Bool
        XCTAssertEqual(supported,true)
        _ = try await controller.webView.callAsyncJavaScript("[...document.querySelectorAll('.whist-home button')].find(button=>button.textContent==='Resume game').click();",arguments:[:],in:nil,contentWorld:.page)
        for _ in 0..<600 {
            let visible=try await controller.webView.callAsyncJavaScript("return !!document.querySelector('.whist-auto input');",arguments:[:],in:nil,contentWorld:.page) as? Bool
            if visible == true { break }
            try await Task.sleep(for:.milliseconds(50))
        }
        let selected=try await controller.webView.callAsyncJavaScript("const control=document.querySelector('.whist-auto input');control.click();return control.checked;",arguments:[:],in:nil,contentWorld:.page) as? Bool
        XCTAssertEqual(selected,true,"The real common AutoGame control is selected")
        controller.sceneActivityChanged(active:false)
        let paused=try await controller.webView.callAsyncJavaScript("return document.querySelector('.whist-auto input')?.checked;",arguments:[:],in:nil,contentWorld:.page) as? Bool
        XCTAssertEqual(paused,false,"Native inactivity uses the same cancellation command as manual deselection")
        controller.sceneActivityChanged(active:true)
        let resumed=try await controller.webView.callAsyncJavaScript("return document.querySelector('.whist-auto input')?.checked;",arguments:[:],in:nil,contentWorld:.page) as? Bool
        XCTAssertEqual(resumed,false,"Returning to the app keeps human control")
        for (name,expected,actual) in [("Native AutoGame selection",true,selected),("Inactive scene cancels AutoGame",false,paused),("Active scene keeps manual control",false,resumed)] {
            checks.append(["name":name,"expected":expected,"actual":actual.map{$0 as Any} ?? NSNull(),"passed":actual==expected])
        }
        checks.append(["name":"Native reload preserves the complete saved profile","expected":SharedInterfaceBundle.hash(Data((before ?? "").utf8)),"actual":SharedInterfaceBundle.hash(Data((after ?? "").utf8)),"passed":before==after])
        // Drain accepted playback, then exercise the mounted routes without native UI automation.
        let idle=try await waitFor("document.querySelector('#table')?.getAttribute('aria-busy')==='false'",controller)
        XCTAssertTrue(idle)
        controller.reload();try await ready(controller)
        for (label,selector) in [("Achievements","dialog.achievement-catalogue[open]"),("High scores","dialog.game-rankings[open]"),("How to play",".whist-help")] {
            _ = try await controller.webView.callAsyncJavaScript("[...document.querySelectorAll('.whist-home button')].find(button=>button.textContent===label).click();",arguments:["label":label],in:nil,contentWorld:.page)
            let opened=try await waitFor("!!document.querySelector('"+selector+"')",controller)
            checks.append(["name":"Mounted route opens: "+label,"expected":true,"actual":opened,"passed":opened]);XCTAssertTrue(opened)
            _ = try await controller.webView.callAsyncJavaScript("[...document.querySelector(selector).querySelectorAll('button')].find(button=>button.textContent==='Close').click();",arguments:["selector":selector],in:nil,contentWorld:.page)
            let closed=try await waitFor("!document.querySelector('"+selector+"')",controller)
            checks.append(["name":"Mounted route closes: "+label,"expected":true,"actual":closed,"passed":closed]);XCTAssertTrue(closed)
        }
        let mounted=try XCTUnwrap((fixture as? [String:Any])?["uiManualCheckpoint"] as? String)
        _ = try await controller.webView.callAsyncJavaScript("localStorage.setItem('whistlab:pages:profile:v1',JSON.stringify({name:'Tester',checkpoint:checkpoint,progress:null,rankings:null}));",arguments:["checkpoint":mounted],in:nil,contentWorld:.page)
        controller.reload();try await ready(controller)
        _ = try await controller.webView.callAsyncJavaScript("[...document.querySelectorAll('.whist-home button')].find(button=>button.textContent==='Resume game').click();",arguments:[:],in:nil,contentWorld:.page)
        let legal=try await waitFor("document.querySelector('#table')?.getAttribute('aria-busy')==='false' && !!document.querySelector('.whist-match:not([data-preparing]) .fan .legal-card')",controller);XCTAssertTrue(legal)
        _ = try await controller.webView.callAsyncJavaScript("document.querySelector('.whist-match:not([data-preparing]) .fan .legal-card').click();",arguments:[:],in:nil,contentWorld:.page)
        let scored=try await waitFor("!!document.querySelector('.whist-score')",controller)
        let diagnostic=try await controller.webView.callAsyncJavaScript("return JSON.stringify({busy:document.querySelector('#table')?.getAttribute('aria-busy'),played:document.querySelectorAll('.played-card').length,problem:document.querySelector('.error')?.textContent});",arguments:[:],in:nil,contentWorld:.page) as? String ?? "No native diagnostic"
        checks.append(["name":"Mounted human lift and following AI playback reach score","expected":true,"actual":scored,"passed":scored,"diagnostic":diagnostic]);XCTAssertTrue(scored,diagnostic)
        let saved=try await controller.webView.callAsyncJavaScript("return JSON.stringify(JSON.parse(JSON.parse(localStorage.getItem('whistlab:pages:profile:v1')).checkpoint).players.map(player=>player.totalScore));",arguments:[:],in:nil,contentWorld:.page) as? String
        let actual=try JSONSerialization.jsonObject(with:Data((saved ?? "null").utf8))
        let expected=try XCTUnwrap((fixture as? [String:Any])?["uiManualTotals"])
        let same=NSDictionary(dictionary:["value":expected]).isEqual(to:["value":actual])
        checks.append(["name":"Mounted score matches the independent JVM oracle","expected":expected,"actual":actual,"passed":same]);XCTAssertTrue(same)
        let longCheckpoint=try XCTUnwrap((fixture as? [String:Any])?["longHandCheckpoint"] as? String)
        let advised=try XCTUnwrap((fixture as? [String:Any])?["expectedLongBid"] as? Int)
        for (locale,scale,resume) in [("en",1.0,"Resume game"),("ro",1.3,"Reia partida")] {
            _ = try await controller.webView.callAsyncJavaScript("localStorage.setItem('whistlab:pages:profile:v1',JSON.stringify({name:'Tester',checkpoint:checkpoint,progress:null,rankings:null}));localStorage.setItem('whistlab:web:language:v1',language);",arguments:["checkpoint":longCheckpoint,"language":locale],in:nil,contentWorld:.page)
            controller.reload();try await ready(controller)
            _ = try await controller.webView.callAsyncJavaScript(try LocalInterfaceConfiguration.typographyScript(scale:scale),arguments:[:],in:nil,contentWorld:.page)
            _ = try await controller.webView.callAsyncJavaScript("[...document.querySelectorAll('.whist-home button')].find(button=>button.textContent===label).click();",arguments:["label":resume],in:nil,contentWorld:.page)
            let visible=try await waitFor("(()=>{const row=document.querySelector('.whist-match:not([data-preparing]) .bid-strip'),chosen=row?.querySelector('[aria-pressed=true]');if(!row||!chosen)return false;const a=row.getBoundingClientRect(),b=chosen.getBoundingClientRect();return b.left>=a.left-1&&b.right<=a.right+1;})()",controller)
            let adviceKey=try await controller.webView.callAsyncJavaScript("return document.querySelector('.whist-match .bid-strip [aria-pressed=true]')?.dataset.bid;",arguments:[:],in:nil,contentWorld:.page) as? String
            let observedScale=try await controller.webView.callAsyncJavaScript("return parseFloat(getComputedStyle(document.documentElement).fontSize)/16;",arguments:[:],in:nil,contentWorld:.page) as? Double
            let scaleMatches=matchesTextScale(observedScale,scale)
            checks.append(["name":"Native long-hand text scale: "+locale,"expected":true,"actual":scaleMatches,"passed":scaleMatches,
                "measurement":["expected":scale,"actual":observedScale ?? -1,"absoluteTolerance":textScaleSerializationTolerance]])
            checks.append(["name":"Long-hand advice remains selected after native view commitment: "+locale,"expected":"bid:"+String(advised),"actual":adviceKey ?? "missing","passed":adviceKey=="bid:"+String(advised)])
            checks.append(["name":"The committed overflowing strip exposes the complete advised option: "+locale,"expected":true,"actual":visible,"passed":visible])
            XCTAssertTrue(scaleMatches,"Raw text scale \(observedScale ?? -1), expected \(scale) ± \(textScaleSerializationTolerance)");XCTAssertEqual(adviceKey,"bid:"+String(advised));XCTAssertTrue(visible)
        }

    }

    private func waitFor(_ expression:String,_ controller:WebGameController) async throws -> Bool {
        for _ in 0..<300 {
            if (try await controller.webView.callAsyncJavaScript("return "+expression+";",arguments:[:],in:nil,contentWorld:.page)) as? Bool == true { return true }
            try await Task.sleep(for:.milliseconds(50))
        }
        return false
    }
}

final class LocalInterfaceConfigurationTests: XCTestCase {
    func testNativeTextScaleUsesTheSharedLogicalBaseWithoutClamping() throws {
        XCTAssertEqual(try LocalInterfaceConfiguration.typographyScript(scale:1),"document.documentElement.style.fontSize='16.0px';")
        XCTAssertEqual(try LocalInterfaceConfiguration.typographyScript(scale:1.3),"document.documentElement.style.fontSize='20.8px';")
        XCTAssertEqual(try LocalInterfaceConfiguration.preferredTextScale(native:1,environment:["WHIST_UI_FONT_SCALE":"1.3"]),1.3)
        XCTAssertThrowsError(try LocalInterfaceConfiguration.preferredTextScale(native:1,environment:["WHIST_UI_FONT_SCALE":"invalid"]))
        for scale in [Double.nan,Double.infinity,0,-1] { XCTAssertThrowsError(try LocalInterfaceConfiguration.typographyScript(scale:scale)) }
    }
    func testDevelopmentFixturesAreExplicitBoundedAndDoNotResetEveryReload() throws {
        XCTAssertNil(try LocalInterfaceConfiguration.fixtureScript(environment:[:]))
        let identity=UUID().uuidString
        let valid=["WHIST_UI_PROFILE":"{\"name\":\"Tester\",\"checkpoint\":null,\"progress\":null,\"rankings\":null}","WHIST_UI_FIXTURE_ID":identity,"WHIST_UI_LANGUAGE":"ro"]
        let script=try XCTUnwrap(LocalInterfaceConfiguration.fixtureScript(environment:valid))
        XCTAssertTrue(script.contains("!==\""+identity+"\""));XCTAssertTrue(script.contains("whistlab:pages:profile:v1"))
        for mutation in [["WHIST_UI_PROFILE":"not-json"],["WHIST_UI_FIXTURE_ID":"foreign"],["WHIST_UI_LANGUAGE":"xx"],["WHIST_UI_PROFILE":"{}"]] {
            XCTAssertThrowsError(try LocalInterfaceConfiguration.fixtureScript(environment:valid.merging(mutation){_,new in new}))
        }
    }
}
