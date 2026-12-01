import SwiftUI
import WebKit

@MainActor
struct ContentView: View {
    @State private var controller=WebGameController()
    var body: some View {
        ZStack {
            Color(red:0.09,green:0.31,blue:0.24).ignoresSafeArea()
            if let failure=controller.failure {
                Text(failure).foregroundStyle(.white).padding()
            } else {
                SharedWebSurface(webView:controller.webView)
            }
        }
        .ignoresSafeArea(.keyboard,edges:.bottom)
        .preferredColorScheme(.dark)
        .onAppear { controller.start() }
    }
}

private struct SharedWebSurface: UIViewRepresentable {
    let webView: WKWebView
    func makeUIView(context:Context) -> WKWebView { webView }
    func updateUIView(_ uiView:WKWebView,context:Context) { }
}
