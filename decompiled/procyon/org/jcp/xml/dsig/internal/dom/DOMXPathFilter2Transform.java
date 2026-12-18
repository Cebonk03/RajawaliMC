// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import java.util.Set;
import java.util.Iterator;
import java.util.Map;
import org.w3c.dom.NamedNodeMap;
import java.util.List;
import org.w3c.dom.Attr;
import java.util.HashMap;
import javax.xml.crypto.dsig.spec.XPathType;
import java.util.ArrayList;
import org.w3c.dom.Element;
import javax.xml.crypto.MarshalException;
import org.w3c.dom.Node;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.XPathFilter2ParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

public final class DOMXPathFilter2Transform extends ApacheTransform
{
    @Override
    public void init(final TransformParameterSpec params) throws InvalidAlgorithmParameterException {
        if (params == null) {
            throw new InvalidAlgorithmParameterException("params are required");
        }
        if (!(params instanceof XPathFilter2ParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type XPathFilter2ParameterSpec");
        }
        this.params = params;
    }
    
    @Override
    public void init(final XMLStructure parent, final XMLCryptoContext context) throws InvalidAlgorithmParameterException {
        super.init(parent, context);
        try {
            this.unmarshalParams(DOMUtils.getFirstChildElement(this.transformElem));
        }
        catch (final MarshalException me) {
            throw new InvalidAlgorithmParameterException(me);
        }
    }
    
    private void unmarshalParams(final Element curXPathElem) throws MarshalException {
        final List<XPathType> list = new ArrayList<XPathType>();
        for (Element currentElement = curXPathElem; currentElement != null; currentElement = DOMUtils.getNextSiblingElement(currentElement)) {
            final String xPath = currentElement.getFirstChild().getNodeValue();
            final String filterVal = DOMUtils.getAttributeValue(currentElement, "Filter");
            if (filterVal == null) {
                throw new MarshalException("filter cannot be null");
            }
            XPathType.Filter filter = null;
            if ("intersect".equals(filterVal)) {
                filter = XPathType.Filter.INTERSECT;
            }
            else if ("subtract".equals(filterVal)) {
                filter = XPathType.Filter.SUBTRACT;
            }
            else {
                if (!"union".equals(filterVal)) {
                    throw new MarshalException("Unknown XPathType filter type" + filterVal);
                }
                filter = XPathType.Filter.UNION;
            }
            final NamedNodeMap attributes = currentElement.getAttributes();
            if (attributes != null) {
                final int length = attributes.getLength();
                final Map<String, String> namespaceMap = new HashMap<String, String>((int)Math.ceil(length / 0.75));
                for (int i = 0; i < length; ++i) {
                    final Attr attr = (Attr)attributes.item(i);
                    final String prefix = attr.getPrefix();
                    if (prefix != null && "xmlns".equals(prefix)) {
                        namespaceMap.put(attr.getLocalName(), attr.getValue());
                    }
                }
                list.add(new XPathType(xPath, filter, namespaceMap));
            }
            else {
                list.add(new XPathType(xPath, filter));
            }
        }
        this.params = new XPathFilter2ParameterSpec(list);
    }
    
    @Override
    public void marshalParams(final XMLStructure parent, final XMLCryptoContext context) throws MarshalException {
        super.marshalParams(parent, context);
        final XPathFilter2ParameterSpec xp = (XPathFilter2ParameterSpec)this.getParameterSpec();
        final String prefix = DOMUtils.getNSPrefix(context, "http://www.w3.org/2002/06/xmldsig-filter2");
        final String qname = (prefix == null || prefix.length() == 0) ? "xmlns" : ("xmlns:" + prefix);
        final List<XPathType> xpathList = xp.getXPathList();
        for (XPathType xpathType : xpathList) {
            final Element elem = DOMUtils.createElement(this.ownerDoc, "XPath", "http://www.w3.org/2002/06/xmldsig-filter2", prefix);
            elem.appendChild(this.ownerDoc.createTextNode(xpathType.getExpression()));
            DOMUtils.setAttribute(elem, "Filter", xpathType.getFilter().toString());
            elem.setAttributeNS("http://www.w3.org/2000/xmlns/", qname, "http://www.w3.org/2002/06/xmldsig-filter2");
            final Set<Map.Entry<String, String>> entries = xpathType.getNamespaceMap().entrySet();
            for (Map.Entry<String, String> entry : entries) {
                elem.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:" + (String)entry.getKey(), (String)entry.getValue());
            }
            this.transformElem.appendChild(elem);
        }
    }
}
