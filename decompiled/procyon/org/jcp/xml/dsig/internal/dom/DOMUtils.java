// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMStructure;
import java.util.List;
import javax.xml.crypto.dsig.spec.XPathType;
import javax.xml.crypto.dsig.spec.XSLTTransformParameterSpec;
import javax.xml.crypto.dsig.spec.XPathFilterParameterSpec;
import javax.xml.crypto.dsig.spec.ExcC14NParameterSpec;
import javax.xml.crypto.dsig.spec.XPathFilter2ParameterSpec;
import java.security.spec.AlgorithmParameterSpec;
import javax.xml.crypto.XMLCryptoContext;
import org.w3c.dom.Attr;
import javax.xml.crypto.MarshalException;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

public final class DOMUtils
{
    private DOMUtils() {
    }
    
    public static Document getOwnerDocument(final Node node) {
        if (node.getNodeType() == 9) {
            return (Document)node;
        }
        return node.getOwnerDocument();
    }
    
    public static String getQNameString(final String prefix, final String localName) {
        final String qName = (prefix == null || prefix.length() == 0) ? localName : (prefix + ":" + localName);
        return qName;
    }
    
    public static Element createElement(final Document doc, final String tag, final String nsURI, final String prefix) {
        final String qName = (prefix == null || prefix.length() == 0) ? tag : (prefix + ":" + tag);
        return doc.createElementNS(nsURI, qName);
    }
    
    public static void setAttribute(final Element elem, final String name, final String value) {
        if (value == null) {
            return;
        }
        elem.setAttributeNS(null, name, value);
    }
    
    public static void setAttributeID(final Element elem, final String name, final String value) {
        if (value == null) {
            return;
        }
        elem.setAttributeNS(null, name, value);
        elem.setIdAttributeNS(null, name, true);
    }
    
    public static Element getFirstChildElement(final Node node) {
        Node child;
        for (child = node.getFirstChild(); child != null && child.getNodeType() != 1; child = child.getNextSibling()) {}
        return (Element)child;
    }
    
    public static Element getFirstChildElement(final Node node, final String localName, final String namespaceURI) throws MarshalException {
        return verifyElement(getFirstChildElement(node), localName, namespaceURI);
    }
    
    private static Element verifyElement(final Element elem, final String localName, final String namespaceURI) throws MarshalException {
        if (elem == null) {
            throw new MarshalException("Missing " + localName + " element");
        }
        final String name = elem.getLocalName();
        final String namespace = elem.getNamespaceURI();
        if (!name.equals(localName) || (namespace == null && namespaceURI != null) || (namespace != null && !namespace.equals(namespaceURI))) {
            throw new MarshalException("Invalid element name: " + namespace + ":" + name + ", expected " + namespaceURI + ":" + localName);
        }
        return elem;
    }
    
    public static Element getLastChildElement(final Node node) {
        Node child;
        for (child = node.getLastChild(); child != null && child.getNodeType() != 1; child = child.getPreviousSibling()) {}
        return (Element)child;
    }
    
    public static Element getNextSiblingElement(final Node node) {
        Node sibling;
        for (sibling = node.getNextSibling(); sibling != null && sibling.getNodeType() != 1; sibling = sibling.getNextSibling()) {}
        return (Element)sibling;
    }
    
    public static Element getNextSiblingElement(final Node node, final String localName, final String namespaceURI) throws MarshalException {
        return verifyElement(getNextSiblingElement(node), localName, namespaceURI);
    }
    
    public static String getAttributeValue(final Element elem, final String name) {
        final Attr attr = elem.getAttributeNodeNS(null, name);
        return (attr == null) ? null : attr.getValue();
    }
    
    public static <N> String getIdAttributeValue(final Element elem, final String name) {
        final Attr attr = elem.getAttributeNodeNS(null, name);
        if (attr != null && !attr.isId()) {
            elem.setIdAttributeNode(attr, true);
        }
        return (attr == null) ? null : attr.getValue();
    }
    
    public static String getNSPrefix(final XMLCryptoContext context, final String nsURI) {
        if (context != null) {
            return context.getNamespacePrefix(nsURI, context.getDefaultNamespacePrefix());
        }
        return null;
    }
    
    public static String getSignaturePrefix(final XMLCryptoContext context) {
        return getNSPrefix(context, "http://www.w3.org/2000/09/xmldsig#");
    }
    
    public static void removeAllChildren(final Node node) {
        Node firstChild = node.getFirstChild();
        while (firstChild != null) {
            final Node nodeToRemove = firstChild;
            firstChild = firstChild.getNextSibling();
            node.removeChild(nodeToRemove);
        }
    }
    
    public static boolean nodesEqual(final Node thisNode, final Node otherNode) {
        return thisNode.isEqualNode(otherNode);
    }
    
    public static void appendChild(final Node parent, final Node child) {
        final Document ownerDoc = getOwnerDocument(parent);
        if (child.getOwnerDocument() != ownerDoc) {
            parent.appendChild(ownerDoc.importNode(child, true));
        }
        else {
            parent.appendChild(child);
        }
    }
    
    public static boolean paramsEqual(final AlgorithmParameterSpec spec1, final AlgorithmParameterSpec spec2) {
        if (spec1 == spec2) {
            return true;
        }
        if (spec1 instanceof XPathFilter2ParameterSpec && spec2 instanceof XPathFilter2ParameterSpec) {
            return paramsEqual((XPathFilter2ParameterSpec)spec1, (XPathFilter2ParameterSpec)spec2);
        }
        if (spec1 instanceof ExcC14NParameterSpec && spec2 instanceof ExcC14NParameterSpec) {
            return paramsEqual((ExcC14NParameterSpec)spec1, (ExcC14NParameterSpec)spec2);
        }
        if (spec1 instanceof XPathFilterParameterSpec && spec2 instanceof XPathFilterParameterSpec) {
            return paramsEqual((XPathFilterParameterSpec)spec1, (XPathFilterParameterSpec)spec2);
        }
        return spec1 instanceof XSLTTransformParameterSpec && spec2 instanceof XSLTTransformParameterSpec && paramsEqual((XSLTTransformParameterSpec)spec1, (XSLTTransformParameterSpec)spec2);
    }
    
    private static boolean paramsEqual(final XPathFilter2ParameterSpec spec1, final XPathFilter2ParameterSpec spec2) {
        final List<XPathType> types = spec1.getXPathList();
        final List<XPathType> otypes = spec2.getXPathList();
        final int size = types.size();
        if (size != otypes.size()) {
            return false;
        }
        for (int i = 0; i < size; ++i) {
            final XPathType type = types.get(i);
            final XPathType otype = otypes.get(i);
            if (!type.getExpression().equals(otype.getExpression()) || !type.getNamespaceMap().equals(otype.getNamespaceMap()) || type.getFilter() != otype.getFilter()) {
                return false;
            }
        }
        return true;
    }
    
    private static boolean paramsEqual(final ExcC14NParameterSpec spec1, final ExcC14NParameterSpec spec2) {
        return spec1.getPrefixList().equals(spec2.getPrefixList());
    }
    
    private static boolean paramsEqual(final XPathFilterParameterSpec spec1, final XPathFilterParameterSpec spec2) {
        return spec1.getXPath().equals(spec2.getXPath()) && spec1.getNamespaceMap().equals(spec2.getNamespaceMap());
    }
    
    private static boolean paramsEqual(final XSLTTransformParameterSpec spec1, final XSLTTransformParameterSpec spec2) {
        final XMLStructure ostylesheet = spec2.getStylesheet();
        if (!(ostylesheet instanceof DOMStructure)) {
            return false;
        }
        final Node ostylesheetElem = ((DOMStructure)ostylesheet).getNode();
        final XMLStructure stylesheet = spec1.getStylesheet();
        final Node stylesheetElem = ((DOMStructure)stylesheet).getNode();
        return nodesEqual(stylesheetElem, ostylesheetElem);
    }
    
    public static boolean isNamespace(final Node node) {
        if (2 == node.getNodeType()) {
            final String namespaceURI = node.getNamespaceURI();
            return "http://www.w3.org/2000/xmlns/".equals(namespaceURI);
        }
        return false;
    }
}
