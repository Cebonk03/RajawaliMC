// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import javax.xml.crypto.MarshalException;
import java.util.Iterator;
import java.util.Set;
import java.util.Map;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Attr;
import java.util.HashMap;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.XPathFilterParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

public final class DOMXPathTransform extends ApacheTransform
{
    @Override
    public void init(final TransformParameterSpec params) throws InvalidAlgorithmParameterException {
        if (params == null) {
            throw new InvalidAlgorithmParameterException("params are required");
        }
        if (!(params instanceof XPathFilterParameterSpec)) {
            throw new InvalidAlgorithmParameterException("params must be of type XPathFilterParameterSpec");
        }
        this.params = params;
    }
    
    @Override
    public void init(final XMLStructure parent, final XMLCryptoContext context) throws InvalidAlgorithmParameterException {
        super.init(parent, context);
        this.unmarshalParams(DOMUtils.getFirstChildElement(this.transformElem));
    }
    
    private void unmarshalParams(final Element paramsElem) {
        final String xPath = paramsElem.getFirstChild().getNodeValue();
        final NamedNodeMap attributes = paramsElem.getAttributes();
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
            this.params = new XPathFilterParameterSpec(xPath, namespaceMap);
        }
        else {
            this.params = new XPathFilterParameterSpec(xPath);
        }
    }
    
    @Override
    public void marshalParams(final XMLStructure parent, final XMLCryptoContext context) throws MarshalException {
        super.marshalParams(parent, context);
        final XPathFilterParameterSpec xp = (XPathFilterParameterSpec)this.getParameterSpec();
        final Element xpathElem = DOMUtils.createElement(this.ownerDoc, "XPath", "http://www.w3.org/2000/09/xmldsig#", DOMUtils.getSignaturePrefix(context));
        xpathElem.appendChild(this.ownerDoc.createTextNode(xp.getXPath()));
        final Set<Map.Entry<String, String>> entries = xp.getNamespaceMap().entrySet();
        for (Map.Entry<String, String> entry : entries) {
            xpathElem.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:" + (String)entry.getKey(), (String)entry.getValue());
        }
        this.transformElem.appendChild(xpathElem);
    }
}
