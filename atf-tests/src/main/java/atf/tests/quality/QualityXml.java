package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.xml.sax.helpers.DefaultHandler;

/** Local XML only: native reports reject DTDs; Checkstyle configuration may declare its inert DTD. */
final class QualityXml {
    private QualityXml() { }

    static Element read(Path path, boolean configuration) throws IOException {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", !configuration);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            var parser = factory.newDocumentBuilder();
            parser.setErrorHandler(new DefaultHandler());
            return parser.parse(path.toFile()).getDocumentElement();
        } catch (Exception invalid) {
            throw new IOException("QUALITY-XML: restore well-formed local XML: " + path.getFileName(), invalid);
        }
    }

    static List<Element> children(Element parent, String name) {
        var result = new ArrayList<Element>();
        if (parent != null) {
            for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (node instanceof Element element && name.equals(element.getLocalName())) {
                    result.add(element);
                }
            }
        }
        return List.copyOf(result);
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
        var result = new ArrayList<Element>();
        var nodes = root.getElementsByTagNameNS("*", name);
        for (int index = 0; index < nodes.getLength(); index++) {
            var child = (Element) nodes.item(index);
            if (!java.util.Objects.equals(root.getNamespaceURI(), child.getNamespaceURI())) {
                throw new IOException("QUALITY-XML: foreign observation namespace for " + name);
            }
            result.add(child);
        }
        return List.copyOf(result);
    }
}
