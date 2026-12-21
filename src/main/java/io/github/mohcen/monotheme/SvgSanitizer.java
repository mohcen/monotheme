package io.github.mohcen.monotheme;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.Locale;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

final class SvgSanitizer {

    static final int MAX_LENGTH = 50_000;

    private static final String SVG = "http://www.w3.org/2000/svg";

    private static final Set<String> ELEMENTS = Set.of(
            "svg", "g", "defs", "title", "desc", "path", "rect", "circle", "ellipse", "line", "polyline", "polygon",
            "text", "tspan", "linearGradient", "radialGradient", "stop", "clipPath", "mask");

    private static final Set<String> ATTRIBUTES = Set.of(
            "id", "viewBox", "width", "height", "x", "y", "x1", "y1", "x2", "y2", "cx", "cy", "r", "rx", "ry", "fx", "fy",
            "d", "points", "transform", "preserveAspectRatio", "fill", "fill-rule", "fill-opacity", "clip-rule",
            "clip-path", "mask", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "stroke-miterlimit",
            "stroke-dasharray", "stroke-dashoffset", "stroke-opacity", "opacity", "offset", "stop-color", "stop-opacity",
            "gradientUnits", "gradientTransform", "spreadMethod", "clipPathUnits", "maskUnits", "maskContentUnits",
            "font-family", "font-size", "font-weight", "font-style", "text-anchor", "letter-spacing", "dx", "dy");

    private SvgSanitizer() {
    }

    static String clean(String svg) {
        if (svg.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("svg too large");
        }
        try {
            Document document = parser().parse(new InputSource(new StringReader(svg.strip())));
            Element root = document.getDocumentElement();
            if (!"svg".equals(root.getLocalName()) || !SVG.equals(root.getNamespaceURI())) {
                throw new IllegalArgumentException("not an svg");
            }
            clean(root);
            return write(root);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("svg cannot be parsed", e);
        }
    }

    private static void clean(Element element) {
        NamedNodeMap attributes = element.getAttributes();
        for (int i = attributes.getLength() - 1; i >= 0; i--) {
            Node attribute = attributes.item(i);
            if (!allowed(attribute)) {
                element.removeAttributeNode((org.w3c.dom.Attr) attribute);
            }
        }
        NodeList children = element.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                if (SVG.equals(nested.getNamespaceURI()) && ELEMENTS.contains(nested.getLocalName())) {
                    clean(nested);
                } else {
                    element.removeChild(nested);
                }
            } else if (child.getNodeType() != Node.TEXT_NODE) {
                element.removeChild(child);
            }
        }
    }

    private static boolean allowed(Node attribute) {
        String name = attribute.getNodeName();
        String value = attribute.getNodeValue().toLowerCase(Locale.ROOT).replaceAll("\\s", "");
        if ("xmlns".equals(name)) {
            return true;
        }
        if (!ATTRIBUTES.contains(name) || value.contains("\\") || value.contains("javascript:")) {
            return false;
        }
        return !value.contains("url(") || value.matches("url\\(#[a-z0-9_.-]+\\)");
    }

    private static DocumentBuilder parser() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setExpandEntityReferences(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(null);
        return builder;
    }

    private static String write(Element root) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        StringWriter out = new StringWriter();
        transformer.transform(new DOMSource(root), new StreamResult(out));
        return out.toString();
    }
}
