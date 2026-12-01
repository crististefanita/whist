import XCTest

/// WebKit exposes native select options outside the WebView, but cards inside a named group.
enum SharedNativeControls {
    static func hand(_ app:XCUIApplication, language:String="en") -> XCUIElement {
        app.webViews.descendants(matching:.any).matching(NSPredicate(format:"label == %@",
            language == "ro" ? "Cărțile tale":"Your cards")).firstMatch
    }

    static func chooseRomanian(_ app:XCUIApplication) {
        let option=app.buttons["Romanian (1–8–1)"]
        if option.waitForExistence(timeout:3) { option.tap();return }
        let wheel=app.pickerWheels.firstMatch
        XCTAssertTrue(wheel.waitForExistence(timeout:3),"The native variant picker is accessible")
        wheel.adjust(toPickerWheelValue:"Romanian (1–8–1)")
        let done=app.buttons["Done"];if done.exists { done.tap() }
    }

    static func reveal(_ card:XCUIElement, in hand:XCUIElement, viewport:CGRect) -> CGRect {
        for _ in 0..<4 {
            let bounds=card.frame
            if viewport.insetBy(dx:-1,dy:-1).contains(bounds) { return bounds }
            if bounds.minX < viewport.minX { hand.swipeRight() }
            else if bounds.maxX > viewport.maxX { hand.swipeLeft() }
            else { return bounds }
        }
        return card.frame
    }
}
