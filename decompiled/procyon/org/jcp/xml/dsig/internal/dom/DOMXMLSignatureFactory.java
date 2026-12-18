// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import javax.xml.crypto.dsig.spec.DigestMethodParameterSpec;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import javax.xml.crypto.dom.DOMStructure;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.SignatureProperty;
import javax.xml.crypto.dsig.SignatureProperties;
import javax.xml.crypto.dsig.Manifest;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.Data;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.XMLObject;
import java.util.List;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.XMLSignatureFactory;

public final class DOMXMLSignatureFactory extends XMLSignatureFactory
{
    @Override
    public XMLSignature newXMLSignature(final SignedInfo si, final KeyInfo ki) {
        return new DOMXMLSignature(si, ki, null, null, null);
    }
    
    @Override
    public XMLSignature newXMLSignature(final SignedInfo si, final KeyInfo ki, final List objects, final String id, final String signatureValueId) {
        return new DOMXMLSignature(si, ki, objects, id, signatureValueId);
    }
    
    @Override
    public Reference newReference(final String uri, final DigestMethod dm) {
        return this.newReference(uri, dm, null, null, null);
    }
    
    @Override
    public Reference newReference(final String uri, final DigestMethod dm, final List transforms, final String type, final String id) {
        return new DOMReference(uri, type, dm, transforms, id, this.getProvider());
    }
    
    @Override
    public Reference newReference(final String uri, final DigestMethod dm, final List appliedTransforms, final Data result, final List transforms, final String type, final String id) {
        if (appliedTransforms == null) {
            throw new NullPointerException("appliedTransforms cannot be null");
        }
        if (appliedTransforms.isEmpty()) {
            throw new NullPointerException("appliedTransforms cannot be empty");
        }
        if (result == null) {
            throw new NullPointerException("result cannot be null");
        }
        return new DOMReference(uri, type, dm, appliedTransforms, result, transforms, id, this.getProvider());
    }
    
    @Override
    public Reference newReference(final String uri, final DigestMethod dm, final List transforms, final String type, final String id, final byte[] digestValue) {
        if (digestValue == null) {
            throw new NullPointerException("digestValue cannot be null");
        }
        return new DOMReference(uri, type, dm, null, null, transforms, id, digestValue, this.getProvider());
    }
    
    @Override
    public SignedInfo newSignedInfo(final CanonicalizationMethod cm, final SignatureMethod sm, final List references) {
        return this.newSignedInfo(cm, sm, references, null);
    }
    
    @Override
    public SignedInfo newSignedInfo(final CanonicalizationMethod cm, final SignatureMethod sm, final List references, final String id) {
        return new DOMSignedInfo(cm, sm, references, id);
    }
    
    @Override
    public XMLObject newXMLObject(final List content, final String id, final String mimeType, final String encoding) {
        return new DOMXMLObject(content, id, mimeType, encoding);
    }
    
    @Override
    public Manifest newManifest(final List references) {
        return this.newManifest(references, null);
    }
    
    @Override
    public Manifest newManifest(final List references, final String id) {
        return new DOMManifest(references, id);
    }
    
    @Override
    public SignatureProperties newSignatureProperties(final List props, final String id) {
        return new DOMSignatureProperties(props, id);
    }
    
    @Override
    public SignatureProperty newSignatureProperty(final List info, final String target, final String id) {
        return new DOMSignatureProperty(info, target, id);
    }
    
    @Override
    public XMLSignature unmarshalXMLSignature(final XMLValidateContext context) throws MarshalException {
        if (context == null) {
            throw new NullPointerException("context cannot be null");
        }
        return this.unmarshal(((DOMValidateContext)context).getNode(), context);
    }
    
    @Override
    public XMLSignature unmarshalXMLSignature(final XMLStructure xmlStructure) throws MarshalException {
        if (xmlStructure == null) {
            throw new NullPointerException("xmlStructure cannot be null");
        }
        if (!(xmlStructure instanceof DOMStructure)) {
            throw new ClassCastException("xmlStructure must be of type DOMStructure");
        }
        return this.unmarshal(((DOMStructure)xmlStructure).getNode(), new UnmarshalContext());
    }
    
    private XMLSignature unmarshal(final Node node, final XMLCryptoContext context) throws MarshalException {
        node.normalize();
        Element element = null;
        if (node.getNodeType() == 9) {
            element = ((Document)node).getDocumentElement();
        }
        else {
            if (node.getNodeType() != 1) {
                throw new MarshalException("Signature element is not a proper Node");
            }
            element = (Element)node;
        }
        final String tag = element.getLocalName();
        final String namespace = element.getNamespaceURI();
        if (tag == null || namespace == null) {
            throw new MarshalException("Document implementation must support DOM Level 2 and be namespace aware");
        }
        if ("Signature".equals(tag) && "http://www.w3.org/2000/09/xmldsig#".equals(namespace)) {
            try {
                return new DOMXMLSignature(element, context, this.getProvider());
            }
            catch (final MarshalException me) {
                throw me;
            }
            catch (final Exception e) {
                throw new MarshalException(e);
            }
        }
        throw new MarshalException("Invalid Signature tag: " + namespace + ":" + tag);
    }
    
    @Override
    public boolean isFeatureSupported(final String feature) {
        if (feature == null) {
            throw new NullPointerException();
        }
        return false;
    }
    
    @Override
    public DigestMethod newDigestMethod(final String algorithm, final DigestMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        if (algorithm == null) {
            throw new NullPointerException();
        }
        if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#sha1")) {
            return new DOMDigestMethod.SHA1(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#sha224")) {
            return new DOMDigestMethod.SHA224(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#sha256")) {
            return new DOMDigestMethod.SHA256(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#sha384")) {
            return new DOMDigestMethod.SHA384(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#sha512")) {
            return new DOMDigestMethod.SHA512(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#ripemd160")) {
            return new DOMDigestMethod.RIPEMD160(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#whirlpool")) {
            return new DOMDigestMethod.WHIRLPOOL(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-224")) {
            return new DOMDigestMethod.SHA3_224(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-256")) {
            return new DOMDigestMethod.SHA3_256(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-384")) {
            return new DOMDigestMethod.SHA3_384(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-512")) {
            return new DOMDigestMethod.SHA3_512(params);
        }
        throw new NoSuchAlgorithmException("unsupported algorithm");
    }
    
    @Override
    public SignatureMethod newSignatureMethod(final String algorithm, final SignatureMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        if (algorithm == null) {
            throw new NullPointerException();
        }
        if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#rsa-sha1")) {
            return new DOMSignatureMethod.SHA1withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha224")) {
            return new DOMSignatureMethod.SHA224withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256")) {
            return new DOMSignatureMethod.SHA256withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha384")) {
            return new DOMSignatureMethod.SHA384withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha512")) {
            return new DOMSignatureMethod.SHA512withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-ripemd160")) {
            return new DOMSignatureMethod.RIPEMD160withRSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha1-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA1withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha224-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA224withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha256-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA256withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha384-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA384withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha512-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA512withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-224-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA3_224withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-256-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA3_256withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-384-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA3_384withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-512-rsa-MGF1")) {
            return new DOMSignatureMethod.SHA3_512withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#rsa-pss")) {
            return new DOMRSAPSSSignatureMethod.RSAPSS(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#ripemd160-rsa-MGF1")) {
            return new DOMSignatureMethod.RIPEMD160withRSAandMGF1(params);
        }
        if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1")) {
            return new DOMSignatureMethod.SHA1withDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2009/xmldsig11#dsa-sha256")) {
            return new DOMSignatureMethod.SHA256withDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#hmac-sha1")) {
            return new DOMHMACSignatureMethod.SHA1(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha224")) {
            return new DOMHMACSignatureMethod.SHA224(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha256")) {
            return new DOMHMACSignatureMethod.SHA256(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha384")) {
            return new DOMHMACSignatureMethod.SHA384(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha512")) {
            return new DOMHMACSignatureMethod.SHA512(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-ripemd160")) {
            return new DOMHMACSignatureMethod.RIPEMD160(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha1")) {
            return new DOMSignatureMethod.SHA1withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha224")) {
            return new DOMSignatureMethod.SHA224withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha256")) {
            return new DOMSignatureMethod.SHA256withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha384")) {
            return new DOMSignatureMethod.SHA384withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha512")) {
            return new DOMSignatureMethod.SHA512withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-224")) {
            return new DOMSignatureMethod.SHA3_224withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-256")) {
            return new DOMSignatureMethod.SHA3_256withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-384")) {
            return new DOMSignatureMethod.SHA3_384withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-512")) {
            return new DOMSignatureMethod.SHA3_512withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#ecdsa-ripemd160")) {
            return new DOMSignatureMethod.RIPEMD160withECDSA(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#eddsa-ed25519")) {
            return new DOMSignatureMethod.EDDSA_ED25519(params);
        }
        if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#eddsa-ed448")) {
            return new DOMSignatureMethod.EDDSA_ED448(params);
        }
        throw new NoSuchAlgorithmException("unsupported algorithm");
    }
    
    @Override
    public Transform newTransform(final String algorithm, final TransformParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService spi;
        if (this.getProvider() == null) {
            spi = TransformService.getInstance(algorithm, "DOM");
        }
        else {
            try {
                spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
            }
            catch (final NoSuchAlgorithmException nsae) {
                spi = TransformService.getInstance(algorithm, "DOM");
            }
        }
        spi.init(params);
        return new DOMTransform(spi);
    }
    
    @Override
    public Transform newTransform(final String algorithm, final XMLStructure params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService spi;
        if (this.getProvider() == null) {
            spi = TransformService.getInstance(algorithm, "DOM");
        }
        else {
            try {
                spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
            }
            catch (final NoSuchAlgorithmException nsae) {
                spi = TransformService.getInstance(algorithm, "DOM");
            }
        }
        if (params == null) {
            spi.init(null);
        }
        else {
            spi.init(params, null);
        }
        return new DOMTransform(spi);
    }
    
    @Override
    public CanonicalizationMethod newCanonicalizationMethod(final String algorithm, final C14NMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService spi;
        if (this.getProvider() == null) {
            spi = TransformService.getInstance(algorithm, "DOM");
        }
        else {
            try {
                spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
            }
            catch (final NoSuchAlgorithmException nsae) {
                spi = TransformService.getInstance(algorithm, "DOM");
            }
        }
        spi.init(params);
        return new DOMCanonicalizationMethod(spi);
    }
    
    @Override
    public CanonicalizationMethod newCanonicalizationMethod(final String algorithm, final XMLStructure params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        TransformService spi;
        if (this.getProvider() == null) {
            spi = TransformService.getInstance(algorithm, "DOM");
        }
        else {
            try {
                spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
            }
            catch (final NoSuchAlgorithmException nsae) {
                spi = TransformService.getInstance(algorithm, "DOM");
            }
        }
        if (params == null) {
            spi.init(null);
        }
        else {
            spi.init(params, null);
        }
        return new DOMCanonicalizationMethod(spi);
    }
    
    @Override
    public URIDereferencer getURIDereferencer() {
        return DOMURIDereferencer.INSTANCE;
    }
    
    private static class UnmarshalContext extends DOMCryptoContext
    {
        UnmarshalContext() {
        }
    }
}
