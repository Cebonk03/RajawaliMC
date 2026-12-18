// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import com.sun.org.slf4j.internal.LoggerFactory;
import com.sun.org.apache.xml.internal.security.Init;
import java.util.Set;
import javax.xml.crypto.OctetStreamData;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import javax.xml.crypto.NodeSetData;
import javax.xml.crypto.dsig.TransformException;
import java.io.OutputStream;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import java.security.InvalidAlgorithmParameterException;
import org.w3c.dom.Node;
import javax.xml.crypto.dom.DOMStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import java.security.spec.AlgorithmParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.slf4j.internal.Logger;
import javax.xml.crypto.dsig.TransformService;

public abstract class ApacheTransform extends TransformService
{
    private static final Logger LOG;
    private com.sun.org.apache.xml.internal.security.transforms.Transform transform;
    protected Document ownerDoc;
    protected Element transformElem;
    protected TransformParameterSpec params;
    
    @Override
    public final AlgorithmParameterSpec getParameterSpec() {
        return this.params;
    }
    
    @Override
    public void init(final XMLStructure parent, final XMLCryptoContext context) throws InvalidAlgorithmParameterException {
        if (context != null && !(context instanceof DOMCryptoContext)) {
            throw new ClassCastException("context must be of type DOMCryptoContext");
        }
        if (parent == null) {
            throw new NullPointerException();
        }
        if (!(parent instanceof DOMStructure)) {
            throw new ClassCastException("parent must be of type DOMStructure");
        }
        this.transformElem = (Element)((DOMStructure)parent).getNode();
        this.ownerDoc = DOMUtils.getOwnerDocument(this.transformElem);
    }
    
    @Override
    public void marshalParams(final XMLStructure parent, final XMLCryptoContext context) throws MarshalException {
        if (context != null && !(context instanceof DOMCryptoContext)) {
            throw new ClassCastException("context must be of type DOMCryptoContext");
        }
        if (parent == null) {
            throw new NullPointerException();
        }
        if (!(parent instanceof DOMStructure)) {
            throw new ClassCastException("parent must be of type DOMStructure");
        }
        this.transformElem = (Element)((DOMStructure)parent).getNode();
        this.ownerDoc = DOMUtils.getOwnerDocument(this.transformElem);
    }
    
    @Override
    public Data transform(final Data data, final XMLCryptoContext xc) throws TransformException {
        if (data == null) {
            throw new NullPointerException("data must not be null");
        }
        return this.transformIt(data, xc, null);
    }
    
    @Override
    public Data transform(final Data data, final XMLCryptoContext xc, final OutputStream os) throws TransformException {
        if (data == null) {
            throw new NullPointerException("data must not be null");
        }
        if (os == null) {
            throw new NullPointerException("output stream must not be null");
        }
        return this.transformIt(data, xc, os);
    }
    
    private Data transformIt(final Data data, final XMLCryptoContext xc, final OutputStream os) throws TransformException {
        if (this.ownerDoc == null) {
            throw new TransformException("transform must be marshalled");
        }
        if (this.transform == null) {
            try {
                (this.transform = new com.sun.org.apache.xml.internal.security.transforms.Transform(this.ownerDoc, this.getAlgorithm(), this.transformElem.getChildNodes())).setElement(this.transformElem, xc.getBaseURI());
                ApacheTransform.LOG.debug("Created transform for algorithm: {}", this.getAlgorithm());
            }
            catch (final Exception ex) {
                throw new TransformException("Couldn't find Transform for: " + this.getAlgorithm(), (Throwable)ex);
            }
        }
        if (Utils.secureValidation(xc)) {
            final String algorithm = this.getAlgorithm();
            if (Policy.restrictAlg(algorithm)) {
                throw new TransformException("Transform " + algorithm + " is forbidden when secure validation is enabled");
            }
        }
        XMLSignatureInput in;
        if (data instanceof ApacheData) {
            ApacheTransform.LOG.debug("ApacheData = true");
            in = ((ApacheData)data).getXMLSignatureInput();
        }
        else if (data instanceof NodeSetData) {
            ApacheTransform.LOG.debug("isNodeSet() = true");
            if (data instanceof DOMSubTreeData) {
                ApacheTransform.LOG.debug("DOMSubTreeData = true");
                final DOMSubTreeData subTree = (DOMSubTreeData)data;
                in = new XMLSignatureInput(subTree.getRoot());
                in.setExcludeComments(subTree.excludeComments());
            }
            else {
                final Set<Node> nodeSet = Utils.toNodeSet(((NodeSetData)data).iterator());
                in = new XMLSignatureInput(nodeSet);
            }
        }
        else {
            ApacheTransform.LOG.debug("isNodeSet() = false");
            try {
                in = new XMLSignatureInput(((OctetStreamData)data).getOctetStream());
            }
            catch (final Exception ex2) {
                throw new TransformException(ex2);
            }
        }
        final boolean secVal = Utils.secureValidation(xc);
        in.setSecureValidation(secVal);
        try {
            if (os != null) {
                in = this.transform.performTransform(in, os, secVal);
                if (!in.isNodeSet() && !in.isElement()) {
                    return null;
                }
            }
            else {
                in = this.transform.performTransform(in, secVal);
            }
            if (in.isOctetStream()) {
                return new ApacheOctetStreamData(in);
            }
            return new ApacheNodeSetData(in);
        }
        catch (final Exception ex3) {
            throw new TransformException(ex3);
        }
    }
    
    @Override
    public final boolean isFeatureSupported(final String feature) {
        if (feature == null) {
            throw new NullPointerException();
        }
        return false;
    }
    
    static {
        Init.init();
        LOG = LoggerFactory.getLogger(ApacheTransform.class);
    }
}
