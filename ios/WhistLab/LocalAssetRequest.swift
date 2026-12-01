import Foundation

struct LocalAssetResponse {
    let status: Int
    let type: String
    let body: Data
    let headOnly: Bool

    func wire() -> Data {
        let reason = [200:"OK", 400:"Bad Request", 403:"Forbidden", 404:"Not Found", 405:"Method Not Allowed"][status] ?? "Error"
        let headers = "HTTP/1.1 \(status) \(reason)\r\nContent-Type: \(type)\r\nContent-Length: \(body.count)\r\nConnection: close\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nCross-Origin-Resource-Policy: same-origin\r\nReferrer-Policy: no-referrer\r\nContent-Security-Policy: frame-ancestors 'none'\r\n\r\n"
        return Data(headers.utf8) + (headOnly ? Data() : body)
    }
}

enum LocalAssetRequest {
    static func response(_ data: Data, host: String, prefix: String, bundle: SharedInterfaceBundle) -> LocalAssetResponse {
        func rejected(_ code: Int) -> LocalAssetResponse {
            LocalAssetResponse(status: code, type: "text/plain; charset=utf-8", body: Data("Unavailable".utf8), headOnly: false)
        }
        guard data.count <= 8192, let text = String(data:data, encoding:.utf8), text.contains("\r\n\r\n") else { return rejected(400) }
        let lines = text.components(separatedBy:"\r\n")
        let request = lines[0].split(separator:" ", omittingEmptySubsequences:false)
        guard request.count == 3, ["HTTP/1.0", "HTTP/1.1"].contains(String(request[2])) else { return rejected(400) }
        let headers = lines.dropFirst().filter { $0.lowercased().hasPrefix("host:") }
        guard headers.count == 1, headers[0].dropFirst(5).trimmingCharacters(in:.whitespaces).lowercased() == host else { return rejected(403) }
        guard request[0] == "GET" || request[0] == "HEAD" else { return rejected(405) }
        let path = String(request[1].split(separator:"?",maxSplits:1,omittingEmptySubsequences:false)[0])
        guard path.hasPrefix(prefix), let name = String(path.dropFirst(prefix.count)).removingPercentEncoding,
              SharedInterfaceBundle.validName(name) else { return rejected(404) }
        do {
            guard let body = try bundle.data(named:name) else { return rejected(404) }
            let ext = (name as NSString).pathExtension
            let type = ["html":"text/html; charset=utf-8", "mjs":"text/javascript; charset=utf-8",
                        "css":"text/css; charset=utf-8", "json":"application/json", "png":"image/png",
                        "ttf":"font/ttf", "woff2":"font/woff2", "txt":"text/plain; charset=utf-8"][ext]
                ?? "application/octet-stream"
            return LocalAssetResponse(status:200,type:type,body:body,headOnly:request[0] == "HEAD")
        } catch { return rejected(404) }
    }
}
