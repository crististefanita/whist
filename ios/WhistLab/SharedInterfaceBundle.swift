import CryptoKit
import Foundation

struct SharedInterfaceBundle {
    struct Asset: Decodable { let path: String; let bytes: Int; let sha256: String }
    struct Manifest: Decodable { let schemaVersion: Int; let inputFingerprint: String; let files: [Asset] }
    enum AdmissionError: Error { case invalidManifest, changedInventory, invalidAsset(String) }
    let root: URL
    let manifest: Manifest
    private let admitted: [String:Asset]

    init(root: URL, expectedFingerprint: String) throws {
        self.root = root.resolvingSymlinksInPath()
        let manifest = try JSONDecoder().decode(Manifest.self,
            from: Data(contentsOf: root.appendingPathComponent("bundle-provenance.json")))
        guard manifest.schemaVersion == 1, expectedFingerprint.count == 64,
              manifest.inputFingerprint == expectedFingerprint,
              !manifest.files.isEmpty, manifest.files.count <= 64 else { throw AdmissionError.invalidManifest }
        let names = Set(manifest.files.map(\.path))
        guard names.count == manifest.files.count,
              Set(try FileManager.default.contentsOfDirectory(atPath: root.path)) == names.union(["bundle-provenance.json"])
        else { throw AdmissionError.changedInventory }
        for asset in manifest.files {
            guard Self.validName(asset.path), asset.bytes > 0, asset.bytes <= 8_000_000 else {
                throw AdmissionError.invalidAsset(asset.path)
            }
            let url = root.appendingPathComponent(asset.path)
            let attributes = try url.resourceValues(forKeys: [.isRegularFileKey, .isSymbolicLinkKey])
            guard attributes.isRegularFile == true, attributes.isSymbolicLink != true else {
                throw AdmissionError.invalidAsset(asset.path)
            }
            let data = try Data(contentsOf: url)
            guard data.count == asset.bytes, Self.hash(data) == asset.sha256 else {
                throw AdmissionError.invalidAsset(asset.path)
            }
        }
        guard ["index.html", "whist-engine.mjs", "engine-worker.mjs", "local-transport.mjs",
               "table.css", "table.mjs", "display-frame.mjs", "bid-viewport.mjs", "Roboto-Regular.ttf", "Roboto-Bold.ttf", "card-suits.woff2"]
            .allSatisfy(names.contains) else { throw AdmissionError.invalidManifest }
        self.manifest = manifest
        admitted = Dictionary(uniqueKeysWithValues:manifest.files.map { ($0.path,$0) })
    }

    func data(named name: String) throws -> Data? {
        guard let asset=admitted[name] else { return nil }
        let data=try Data(contentsOf: root.appendingPathComponent(name))
        guard data.count==asset.bytes, Self.hash(data)==asset.sha256 else { throw AdmissionError.invalidAsset(name) }
        return data
    }

    static func validName(_ value: String) -> Bool {
        value != "." && value != ".." && value.range(of: "^[A-Za-z0-9._-]+$", options: .regularExpression) != nil
    }

    static func hash(_ data: Data) -> String { SHA256.hash(data: data).map { String(format: "%02x", $0) }.joined() }
}
