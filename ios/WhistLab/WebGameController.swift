import Foundation
import Observation
import WebKit
import UIKit

@MainActor
@Observable
final class WebGameController: NSObject, WKNavigationDelegate {
    private(set) var webView: WKWebView
    private(set) var failure: String?
    private(set) var ready = false
    private let port: UInt16
    @ObservationIgnored private var host: LocalAssetHost?
    private var origin: URL?
    private var started = false
    private var sceneActive = true

    init(port:UInt16=LocalAssetHost.applicationPort, dataStore:WKWebsiteDataStore = .default()) {
        self.port=port
        let config=WKWebViewConfiguration()
        config.websiteDataStore = dataStore
        config.preferences.javaScriptCanOpenWindowsAutomatically=false
        config.mediaTypesRequiringUserActionForPlayback = .all
        config.userContentController.addUserScript(WKUserScript(source:LocalInterfaceConfiguration.frameScript,
            injectionTime:.atDocumentStart,forMainFrameOnly:true))
        let language=Locale.current.language.languageCode?.identifier == "ro" ? "ro" : "en"
        config.userContentController.addUserScript(WKUserScript(source:
            "if(localStorage.getItem('whistlab:web:language:v1')===null)localStorage.setItem('whistlab:web:language:v1','\(language)');",
            injectionTime:.atDocumentStart,forMainFrameOnly:true))
        var fixtureError:Error?
        #if DEBUG
        do { if let script=try LocalInterfaceConfiguration.fixtureScript(environment:ProcessInfo.processInfo.environment) {
            config.userContentController.addUserScript(WKUserScript(source:script,injectionTime:.atDocumentStart,forMainFrameOnly:true))
        } } catch { fixtureError=error }
        #endif
        let nativeScale=Double(UIFontMetrics(forTextStyle:.body).scaledValue(for:16))/16
        if let scale=try? LocalInterfaceConfiguration.preferredTextScale(native:nativeScale,environment:ProcessInfo.processInfo.environment),
           let script=try? LocalInterfaceConfiguration.typographyScript(scale:scale) {
            config.userContentController.addUserScript(WKUserScript(source:script,injectionTime:.atDocumentEnd,forMainFrameOnly:true))
        }
        webView=WKWebView(frame:.zero,configuration:config)
        super.init()
        if fixtureError != nil { failure=problemText }
        webView.navigationDelegate=self
        webView.isOpaque=false
        webView.backgroundColor = .init(red:0.09,green:0.31,blue:0.24,alpha:1)
        webView.scrollView.backgroundColor=webView.backgroundColor
        webView.scrollView.bounces=false
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        webView.allowsBackForwardNavigationGestures=false
        webView.accessibilityIdentifier="whist.shared-interface"
    }

    func start() {
        guard failure == nil,!started else { return };started=true
        do {
            guard let root=Bundle.main.url(forResource:"SharedInterface",withExtension:nil),
                  let expected=Bundle.main.object(forInfoDictionaryKey:"WhistSharedInputFingerprint") as? String else {
                throw SharedInterfaceBundle.AdmissionError.invalidManifest
            }
            let bundle=try SharedInterfaceBundle(root:root,expectedFingerprint:expected)
            let host=LocalAssetHost(bundle:bundle,port:port)
            self.host=host
            host.start { [weak self] result in
                Task { @MainActor in
                    guard let self else { return }
                    switch result {
                    case .success(let url): self.origin=url;self.webView.load(URLRequest(url:url))
                    case .failure: self.failure=self.problemText
                    }
                }
            }
        } catch { failure=problemText }
    }

    private var problemText: String {
        Locale.current.language.languageCode?.identifier == "ro"
            ? "Interfața locală nu a putut porni. Închide și redeschide aplicația."
            : "The local interface could not start. Close and reopen the app."
    }

    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction,
                 decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url=navigationAction.request.url, let origin,
              url.scheme==origin.scheme, url.host==origin.host, url.port==origin.port,
              url.path.hasPrefix("/"+origin.deletingLastPathComponent().path.trimmingCharacters(in:CharacterSet(charactersIn:"/"))+"/") else {
            decisionHandler(.cancel);return
        }
        decisionHandler(.allow)
    }
    /// Reuse the common control's cancellation path; never mutate the game checkpoint here.
    func sceneActivityChanged(active:Bool) {
        sceneActive=active
        guard ready,!active else { return }
        webView.evaluateJavaScript("document.querySelector('.whist-auto input:checked')?.click();")
    }
    func refreshTypography() {
        let nativeScale=Double(UIFontMetrics(forTextStyle:.body).scaledValue(for:16,compatibleWith:webView.traitCollection))/16
        guard let scale=try? LocalInterfaceConfiguration.preferredTextScale(native:nativeScale,environment:ProcessInfo.processInfo.environment),
              let script=try? LocalInterfaceConfiguration.typographyScript(scale:scale) else { return }
        webView.evaluateJavaScript(script)
    }
    func reload() { ready=false;webView.reload() }
    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) { ready=false }
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) { refreshTypography();ready=true;sceneActivityChanged(active:sceneActive) }
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) { failure=problemText }
    func webViewWebContentProcessDidTerminate(_ webView: WKWebView) { reload() }
    deinit { host?.stop() }
}
