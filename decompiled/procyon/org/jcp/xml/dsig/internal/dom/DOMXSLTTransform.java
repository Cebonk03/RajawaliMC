// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dom.DOMStructure;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.spec.XSLTTransformParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

public final class DOMXSLTTransform extends ApacheTransform
{
    @Override
    public void init(final TransformParameterSpec params) throws InvalidAlgorithmParameterException {
        if (params == null) {
            throw new InvalidAlgorithmParameterException("params are required");
        }
        if (!(params instanceof XSLTTransformParameterSpec)) {
            throw new InvalidAlgorithmParameterException("unrecognized params");
        }
        this.params = params;
    }
    
    @Override
    public void init(final XMLStructure parent, final XMLCryptoContext context) throws InvalidAlgorithmParameterException {
        super.init(parent, context);
        this.unmarshalParams(DOMUtils.getFirstChildElement(this.transformElem));
    }
    
    private void unmarshalParams(final Element sheet) {
        this.params = new XSLTTransformParameterSpec(new DOMStructure(sheet));
    }
    
    @Override
    public void marshalParams(final XMLStructure parent, final XMLCryptoContext context) throws MarshalException {
        super.marshalParams(parent, context);
        final XSLTTransformParameterSpec xp = (XSLTTransformParameterSpec)this.getParameterSpec();
        final Node xsltElem = ((DOMStructure)xp.getStylesheet()).getNode();
        DOMUtils.appendChild(this.transformElem, xsltElem);
    }
}
