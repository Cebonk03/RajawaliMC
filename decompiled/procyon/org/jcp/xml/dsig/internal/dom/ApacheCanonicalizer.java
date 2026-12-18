// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import com.sun.org.slf4j.internal.LoggerFactory;
import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import java.util.Set;
import javax.xml.crypto.NodeSetData;
import java.io.InputStream;
import javax.xml.crypto.OctetStreamData;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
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
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.slf4j.internal.Logger;
import javax.xml.crypto.dsig.TransformService;

public abstract class ApacheCanonicalizer extends TransformService
{
    private static final Logger LOG;
    protected Canonicalizer canonicalizer;
    private com.sun.org.apache.xml.internal.security.transforms.Transform apacheTransform;
    protected String inclusiveNamespaces;
    protected C14NMethodParameterSpec params;
    protected Document ownerDoc;
    protected Element transformElem;
    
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
    
    public Data canonicalize(final Data data, final XMLCryptoContext xc) throws TransformException {
        return this.canonicalize(data, xc, null);
    }
    
    public Data canonicalize(final Data data, final XMLCryptoContext xc, final OutputStream os) throws TransformException {
        if (this.canonicalizer == null) {
            try {
                this.canonicalizer = Canonicalizer.getInstance(this.getAlgorithm());
                ApacheCanonicalizer.LOG.debug("Created canonicalizer for algorithm: {}", this.getAlgorithm());
            }
            catch (final InvalidCanonicalizerException ice) {
                throw new TransformException("Couldn't find Canonicalizer for: " + this.getAlgorithm() + ": " + ice.getMessage(), (Throwable)ice);
            }
        }
        final boolean isByteArrayOutputStream = os == null;
        final OutputStream writer = isByteArrayOutputStream ? new ByteArrayOutputStream() : os;
        try {
            final boolean secVal = Utils.secureValidation(xc);
            Set<Node> nodeSet = null;
            if (data instanceof final ApacheData apacheData) {
                final XMLSignatureInput in = apacheData.getXMLSignatureInput();
                if (in.isElement()) {
                    if (this.inclusiveNamespaces != null) {
                        this.canonicalizer.canonicalizeSubtree(in.getSubNode(), this.inclusiveNamespaces, writer);
                        return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
                    }
                    this.canonicalizer.canonicalizeSubtree(in.getSubNode(), writer);
                    return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
                }
                else {
                    if (!in.isNodeSet()) {
                        this.canonicalizer.canonicalize(Utils.readBytesFromStream(in.getOctetStream()), writer, secVal);
                        return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
                    }
                    nodeSet = in.getNodeSet();
                }
            }
            else if (data instanceof final DOMSubTreeData subTree) {
                if (this.inclusiveNamespaces != null) {
                    this.canonicalizer.canonicalizeSubtree(subTree.getRoot(), this.inclusiveNamespaces, writer);
                    return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
                }
                this.canonicalizer.canonicalizeSubtree(subTree.getRoot(), writer);
                return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }
            else {
                if (!(data instanceof NodeSetData)) {
                    this.canonicalizer.canonicalize(Utils.readBytesFromStream(((OctetStreamData)data).getOctetStream()), writer, secVal);
                    return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
                }
                final NodeSetData<?> nsd = (NodeSetData<?>)data;
                nodeSet = Utils.toNodeSet(nsd.iterator());
                ApacheCanonicalizer.LOG.debug("Canonicalizing {} nodes", nodeSet.size());
            }
            if (this.inclusiveNamespaces != null) {
                this.canonicalizer.canonicalizeXPathNodeSet(nodeSet, this.inclusiveNamespaces, writer);
                return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }
            this.canonicalizer.canonicalizeXPathNodeSet(nodeSet, writer);
            return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
        }
        catch (final Exception e) {
            throw new TransformException(e);
        }
    }
    
    private byte[] getC14nBytes(final OutputStream outputStream, final boolean isByteArrayOutputStream) {
        if (isByteArrayOutputStream) {
            return ((ByteArrayOutputStream)outputStream).toByteArray();
        }
        return null;
    }
    
    @Override
    public Data transform(final Data data, final XMLCryptoContext xc, final OutputStream os) throws TransformException {
        if (data == null) {
            throw new NullPointerException("data must not be null");
        }
        if (os == null) {
            throw new NullPointerException("output stream must not be null");
        }
        if (this.ownerDoc == null) {
            throw new TransformException("transform must be marshalled");
        }
        if (this.apacheTransform == null) {
            try {
                (this.apacheTransform = new com.sun.org.apache.xml.internal.security.transforms.Transform(this.ownerDoc, this.getAlgorithm(), this.transformElem.getChildNodes())).setElement(this.transformElem, xc.getBaseURI());
                ApacheCanonicalizer.LOG.debug("Created transform for algorithm: {}", this.getAlgorithm());
            }
            catch (final Exception ex) {
                throw new TransformException("Couldn't find Transform for: " + this.getAlgorithm(), (Throwable)ex);
            }
        }
        XMLSignatureInput in;
        if (data instanceof ApacheData) {
            ApacheCanonicalizer.LOG.debug("ApacheData = true");
            in = ((ApacheData)data).getXMLSignatureInput();
        }
        else if (data instanceof NodeSetData) {
            ApacheCanonicalizer.LOG.debug("isNodeSet() = true");
            if (data instanceof final DOMSubTreeData subTree) {
                in = new XMLSignatureInput(subTree.getRoot());
                in.setExcludeComments(subTree.excludeComments());
            }
            else {
                final Set<Node> nodeSet = Utils.toNodeSet(((NodeSetData)data).iterator());
                in = new XMLSignatureInput(nodeSet);
            }
        }
        else {
            ApacheCanonicalizer.LOG.debug("isNodeSet() = false");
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
            in = this.apacheTransform.performTransform(in, os, secVal);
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
        LOG = LoggerFactory.getLogger(ApacheCanonicalizer.class);
    }
}
