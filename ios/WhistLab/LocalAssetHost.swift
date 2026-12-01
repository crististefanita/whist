import Foundation
import Network

/// Serves only verified packaged assets; game commands never pass through HTTP.
final class LocalAssetHost {
    static let applicationPort: UInt16 = 47913
    private let queue = DispatchQueue(label:"ro.whistlab.local-assets")
    private let bundle: SharedInterfaceBundle
    private let port: UInt16
    private let prefix = "/" + UUID().uuidString.lowercased() + "/"
    private var listener: NWListener?
    private var connections: [ObjectIdentifier:NWConnection] = [:]

    init(bundle: SharedInterfaceBundle, port: UInt16 = LocalAssetHost.applicationPort) { self.bundle=bundle; self.port=port }

    func start(completion: @escaping (Result<URL,Error>) -> Void) {
        queue.async {
            do {
                let parameters = NWParameters.tcp
                parameters.allowLocalEndpointReuse=false
                parameters.requiredLocalEndpoint = .hostPort(host:.init("127.0.0.1"), port:.init(rawValue:self.port)!)
                let listener = try NWListener(using:parameters)
                self.listener = listener
                var delivered = false
                listener.stateUpdateHandler = { [weak self,weak listener] state in
                    guard let self,let listener else { return }
                    switch state {
                    case .ready:
                        guard !delivered, let port=listener.port else { return }
                        delivered=true
                        completion(.success(URL(string:"http://localhost:\(port.rawValue)\(self.prefix)index.html")!))
                    case .waiting(let error):
                        if !delivered { delivered=true;completion(.failure(error));listener.cancel() }
                    case .failed(let error):
                        if !delivered { delivered=true;completion(.failure(error)) }
                    case .cancelled:
                        if !delivered { delivered=true;completion(.failure(CancellationError())) }
                    default: break
                    }
                }
                listener.newConnectionHandler = { [weak self,weak listener] connection in
                    guard let self, let port=listener?.port else { connection.cancel();return }
                    self.serve(connection,host:"localhost:\(port.rawValue)")
                }
                listener.start(queue:self.queue)
            } catch { completion(.failure(error)) }
        }
    }

    private func serve(_ connection: NWConnection, host: String) {
        guard connections.count < 32 else { connection.cancel();return }
        connections[ObjectIdentifier(connection)] = connection
        connection.start(queue:queue)
        read(connection,buffer:Data(),host:host)
        queue.asyncAfter(deadline:.now()+5) { [weak self,weak connection] in
            if let connection { connection.cancel();self?.connections.removeValue(forKey:ObjectIdentifier(connection)) }
        }
    }

    private func read(_ connection: NWConnection, buffer: Data, host: String) {
        connection.receive(minimumIncompleteLength:1,maximumLength:8192) { [weak self] chunk,_,complete,error in
            guard let self else { connection.cancel();return }
            var data=buffer
            if let chunk { data.append(chunk) }
            if data.count > 8192 || data.range(of:Data("\r\n\r\n".utf8)) != nil {
                let response=LocalAssetRequest.response(data,host:host,prefix:self.prefix,bundle:self.bundle)
                connection.send(content:response.wire(),completion:.contentProcessed { [weak self] _ in
                    connection.cancel();self?.connections.removeValue(forKey:ObjectIdentifier(connection))
                })
            } else if complete || error != nil {
                connection.cancel();self.connections.removeValue(forKey:ObjectIdentifier(connection))
            } else { self.read(connection,buffer:data,host:host) }
        }
    }

    func stop() {
        queue.async {
            self.listener?.cancel();self.listener=nil
            self.connections.values.forEach { $0.cancel() };self.connections.removeAll()
        }
    }
    deinit { listener?.cancel() }
}
