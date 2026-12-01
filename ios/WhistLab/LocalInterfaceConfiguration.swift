import Foundation

/// Maps native text scale to the existing renderer's logical 16-pixel text contract.
struct LocalInterfaceConfiguration {
    enum InvalidConfiguration: Error { case textScale, fixture }
    static let frameScript="Object.defineProperty(globalThis,'__whistNativeFrameBudget',{value:250});"
    static func preferredTextScale(native:Double,environment:[String:String]) throws -> Double {
        var scale=native
        #if DEBUG
        if let encoded=environment["WHIST_UI_FONT_SCALE"] {
            guard let controlled=Double(encoded) else { throw InvalidConfiguration.textScale }
            scale=controlled
        }
        #endif
        _ = try typographyScript(scale:scale)
        return scale
    }
    static func typographyScript(scale: Double) throws -> String {
        guard scale.isFinite, scale > 0 else { throw InvalidConfiguration.textScale }
        return "document.documentElement.style.fontSize='\(16*scale)px';"
    }

    #if DEBUG
    /// Only UI-test launches can seed the private local origin; release builds omit this port.
    static func fixtureScript(environment: [String:String]) throws -> String? {
        guard let encoded=environment["WHIST_UI_PROFILE"] else { return nil }
        guard encoded.utf8.count <= 1_000_000,
              let data=encoded.data(using:.utf8),
              let record=try JSONSerialization.jsonObject(with:data) as? [String:Any],
              Set(record.keys)==Set(["name","checkpoint","progress","rankings"]),
              record.values.allSatisfy({ $0 is String || $0 is NSNull }),
              let identity=environment["WHIST_UI_FIXTURE_ID"],UUID(uuidString:identity) != nil,
              let language=environment["WHIST_UI_LANGUAGE"],["ro","en"].contains(language)
        else { throw InvalidConfiguration.fixture }
        func literal(_ value:String)throws->String { String(decoding:try JSONEncoder().encode(value),as:UTF8.self) }
        return "if(localStorage.getItem('whistlab:test:fixture')!==\(try literal(identity))){localStorage.setItem('whistlab:pages:profile:v1',\(try literal(encoded)));localStorage.setItem('whistlab:web:language:v1',\(try literal(language)));localStorage.setItem('whistlab:test:fixture',\(try literal(identity)));}"
    }
    #endif
}
