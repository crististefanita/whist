package atf.tests.quality;

import atf.governance.reports.NativeXmlReports;
import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.w3c.dom.Element;

/** Whist selects report/configuration policy; the shared library owns secure XML and namespace mechanics. */
final class QualityXml {
    private QualityXml() { }

    static Element read(Path path, boolean configuration) throws IOException {
        try {
            return XmlDocuments.parse(path, configuration ? XmlDocuments.DtdPolicy.INERT : XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
        } catch (IOException invalid) {
            throw new IOException("QUALITY-XML: restore well-formed local XML: " + path.getFileName(), invalid);
        }
    }

    static List<Element> children(Element parent, String name) {
        return XmlDocuments.children(parent, name);
    }

    static Element child(Element parent, String name) {
        var matches = children(parent, name);
        return matches.size() == 1 ? matches.getFirst() : null;
    }

    static String text(Element parent, String name) {
        var element = child(parent, name);
        return element == null ? "" : element.getTextContent().strip();
    }

    static List<Element> descendants(Element root, String name) throws IOException {
        try { return NativeXmlReports.descendants(root, name); }
        catch (IOException invalid) { throw new IOException("QUALITY-XML: foreign observation namespace for " + name, invalid); }
    }
}
