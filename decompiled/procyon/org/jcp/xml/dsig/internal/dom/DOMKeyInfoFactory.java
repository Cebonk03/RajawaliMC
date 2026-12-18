// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import javax.xml.crypto.dom.DOMCryptoContext;
import org.w3c.dom.Node;
import javax.xml.crypto.XMLCryptoContext;
import org.w3c.dom.Element;
import javax.xml.crypto.MarshalException;
import org.w3c.dom.Document;
import javax.xml.crypto.dom.DOMStructure;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.dsig.keyinfo.X509IssuerSerial;
import java.math.BigInteger;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.keyinfo.RetrievalMethod;
import javax.xml.crypto.dsig.keyinfo.PGPData;
import java.security.KeyException;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.interfaces.DSAPublicKey;
import javax.xml.crypto.dsig.keyinfo.KeyValue;
import java.security.PublicKey;
import javax.xml.crypto.dsig.keyinfo.KeyName;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import java.util.List;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;

public final class DOMKeyInfoFactory extends KeyInfoFactory
{
    @Override
    public KeyInfo newKeyInfo(final List content) {
        return this.newKeyInfo(content, null);
    }
    
    @Override
    public KeyInfo newKeyInfo(final List content, final String id) {
        return new DOMKeyInfo(content, id);
    }
    
    @Override
    public KeyName newKeyName(final String name) {
        return new DOMKeyName(name);
    }
    
    @Override
    public KeyValue newKeyValue(final PublicKey key) throws KeyException {
        final String algorithm = key.getAlgorithm();
        if ("DSA".equals(algorithm)) {
            return new DOMKeyValue.DSA((DSAPublicKey)key);
        }
        if ("RSA".equals(algorithm) || "RSASSA-PSS".equals(algorithm)) {
            return new DOMKeyValue.RSA((RSAPublicKey)key);
        }
        if ("EC".equals(algorithm)) {
            return new DOMKeyValue.EC((ECPublicKey)key);
        }
        throw new KeyException("unsupported key algorithm: " + algorithm);
    }
    
    @Override
    public PGPData newPGPData(final byte[] keyId) {
        return this.newPGPData(keyId, null, null);
    }
    
    @Override
    public PGPData newPGPData(final byte[] keyId, final byte[] keyPacket, final List other) {
        return new DOMPGPData(keyId, keyPacket, other);
    }
    
    @Override
    public PGPData newPGPData(final byte[] keyPacket, final List other) {
        return new DOMPGPData(keyPacket, other);
    }
    
    @Override
    public RetrievalMethod newRetrievalMethod(final String uri) {
        return this.newRetrievalMethod(uri, null, null);
    }
    
    @Override
    public RetrievalMethod newRetrievalMethod(final String uri, final String type, final List transforms) {
        if (uri == null) {
            throw new NullPointerException("uri must not be null");
        }
        return new DOMRetrievalMethod(uri, type, transforms);
    }
    
    @Override
    public X509Data newX509Data(final List content) {
        return new DOMX509Data(content);
    }
    
    @Override
    public X509IssuerSerial newX509IssuerSerial(final String issuerName, final BigInteger serialNumber) {
        return new DOMX509IssuerSerial(issuerName, serialNumber);
    }
    
    @Override
    public boolean isFeatureSupported(final String feature) {
        if (feature == null) {
            throw new NullPointerException();
        }
        return false;
    }
    
    @Override
    public URIDereferencer getURIDereferencer() {
        return DOMURIDereferencer.INSTANCE;
    }
    
    @Override
    public KeyInfo unmarshalKeyInfo(final XMLStructure xmlStructure) throws MarshalException {
        if (xmlStructure == null) {
            throw new NullPointerException("xmlStructure cannot be null");
        }
        if (!(xmlStructure instanceof DOMStructure)) {
            throw new ClassCastException("xmlStructure must be of type DOMStructure");
        }
        final Node node = ((DOMStructure)xmlStructure).getNode();
        node.normalize();
        Element element = null;
        if (node.getNodeType() == 9) {
            element = ((Document)node).getDocumentElement();
        }
        else {
            if (node.getNodeType() != 1) {
                throw new MarshalException("xmlStructure does not contain a proper Node");
            }
            element = (Element)node;
        }
        final String tag = element.getLocalName();
        final String namespace = element.getNamespaceURI();
        if (tag == null || namespace == null) {
            throw new MarshalException("Document implementation must support DOM Level 2 and be namespace aware");
        }
        if ("KeyInfo".equals(tag) && "http://www.w3.org/2000/09/xmldsig#".equals(namespace)) {
            try {
                return new DOMKeyInfo(element, new UnmarshalContext(), this.getProvider());
            }
            catch (final MarshalException me) {
                throw me;
            }
            catch (final Exception e) {
                throw new MarshalException(e);
            }
        }
        throw new MarshalException("Invalid KeyInfo tag: " + namespace + ":" + tag);
    }
    
    private static class UnmarshalContext extends DOMCryptoContext
    {
        UnmarshalContext() {
        }
    }
}
