// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import javax.xml.crypto.dsig.TransformException;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.List;
import java.util.ArrayList;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import javax.xml.crypto.dsig.spec.ExcC14NParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

public final class DOMExcC14NMethod extends ApacheCanonicalizer
{
    @Override
    public void init(final TransformParameterSpec params) throws InvalidAlgorithmParameterException {
        if (params != null) {
            if (!(params instanceof ExcC14NParameterSpec)) {
                throw new InvalidAlgorithmParameterException("params must be of type ExcC14NParameterSpec");
            }
            this.params = (C14NMethodParameterSpec)params;
        }
    }
    
    @Override
    public void init(final XMLStructure parent, final XMLCryptoContext context) throws InvalidAlgorithmParameterException {
        super.init(parent, context);
        final Element paramsElem = DOMUtils.getFirstChildElement(this.transformElem);
        if (paramsElem == null) {
            this.params = null;
            this.inclusiveNamespaces = null;
            return;
        }
        this.unmarshalParams(paramsElem);
    }
    
    private void unmarshalParams(final Element paramsElem) {
        final String prefixListAttr = paramsElem.getAttributeNS(null, "PrefixList");
        this.inclusiveNamespaces = prefixListAttr;
        int begin = 0;
        int end = prefixListAttr.indexOf(32);
        final List<String> prefixList = new ArrayList<String>();
        while (end != -1) {
            prefixList.add(prefixListAttr.substring(begin, end));
            begin = end + 1;
            end = prefixListAttr.indexOf(32, begin);
        }
        if (begin <= prefixListAttr.length()) {
            prefixList.add(prefixListAttr.substring(begin));
        }
        this.params = new ExcC14NParameterSpec(prefixList);
    }
    
    public List<String> getParameterSpecPrefixList(final ExcC14NParameterSpec paramSpec) {
        return paramSpec.getPrefixList();
    }
    
    @Override
    public void marshalParams(final XMLStructure parent, final XMLCryptoContext context) throws MarshalException {
        super.marshalParams(parent, context);
        final AlgorithmParameterSpec spec = this.getParameterSpec();
        if (spec == null) {
            return;
        }
        final String prefix = DOMUtils.getNSPrefix(context, "http://www.w3.org/2001/10/xml-exc-c14n#");
        final Element eElem = DOMUtils.createElement(this.ownerDoc, "InclusiveNamespaces", "http://www.w3.org/2001/10/xml-exc-c14n#", prefix);
        if (prefix == null || prefix.length() == 0) {
            eElem.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns", "http://www.w3.org/2001/10/xml-exc-c14n#");
        }
        else {
            eElem.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:" + prefix, "http://www.w3.org/2001/10/xml-exc-c14n#");
        }
        final ExcC14NParameterSpec params = (ExcC14NParameterSpec)spec;
        final StringBuilder prefixListAttr = new StringBuilder("");
        final List<String> prefixList = this.getParameterSpecPrefixList(params);
        for (int i = 0, size = prefixList.size(); i < size; ++i) {
            prefixListAttr.append(prefixList.get(i));
            if (i < size - 1) {
                prefixListAttr.append(' ');
            }
        }
        DOMUtils.setAttribute(eElem, "PrefixList", prefixListAttr.toString());
        this.inclusiveNamespaces = prefixListAttr.toString();
        this.transformElem.appendChild(eElem);
    }
    
    public String getParamsNSURI() {
        return "http://www.w3.org/2001/10/xml-exc-c14n#";
    }
    
    @Override
    public Data transform(final Data data, final XMLCryptoContext xc) throws TransformException {
        if (data instanceof final DOMSubTreeData subTree) {
            if (subTree.excludeComments()) {
                try {
                    this.canonicalizer = Canonicalizer.getInstance("http://www.w3.org/2001/10/xml-exc-c14n#");
                }
                catch (final InvalidCanonicalizerException ice) {
                    throw new TransformException("Couldn't find Canonicalizer for: http://www.w3.org/2001/10/xml-exc-c14n#: " + ice.getMessage(), (Throwable)ice);
                }
            }
        }
        return this.canonicalize(data, xc);
    }
}
