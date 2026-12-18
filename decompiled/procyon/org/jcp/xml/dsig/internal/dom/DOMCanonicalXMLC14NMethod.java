// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import javax.xml.crypto.dsig.TransformException;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.Data;
import java.security.InvalidAlgorithmParameterException;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

public final class DOMCanonicalXMLC14NMethod extends ApacheCanonicalizer
{
    @Override
    public void init(final TransformParameterSpec params) throws InvalidAlgorithmParameterException {
        if (params != null) {
            throw new InvalidAlgorithmParameterException("no parameters should be specified for Canonical XML C14N algorithm");
        }
    }
    
    @Override
    public Data transform(final Data data, final XMLCryptoContext xc) throws TransformException {
        if (data instanceof final DOMSubTreeData subTree) {
            if (subTree.excludeComments()) {
                try {
                    this.canonicalizer = Canonicalizer.getInstance("http://www.w3.org/TR/2001/REC-xml-c14n-20010315");
                }
                catch (final InvalidCanonicalizerException ice) {
                    throw new TransformException("Couldn't find Canonicalizer for: http://www.w3.org/TR/2001/REC-xml-c14n-20010315: " + ice.getMessage(), (Throwable)ice);
                }
            }
        }
        return this.canonicalize(data, xc);
    }
}
