package org.jcp.xml.dsig.internal.dom;

import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.URIDereferencer;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Manifest;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignatureProperties;
import javax.xml.crypto.dsig.SignatureProperty;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.XMLObject;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.XMLValidateContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.DigestMethodParameterSpec;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.RIPEMD160;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA1;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA224;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA256;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA384;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA3_224;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA3_256;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA3_384;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA3_512;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.SHA512;
import org.jcp.xml.dsig.internal.dom.DOMDigestMethod.WHIRLPOOL;
import org.jcp.xml.dsig.internal.dom.DOMRSAPSSSignatureMethod.RSAPSS;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.EDDSA_ED25519;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.EDDSA_ED448;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.RIPEMD160withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.RIPEMD160withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.RIPEMD160withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA1withDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA1withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA1withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA1withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA224withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA224withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA224withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA256withDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA256withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA256withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA256withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA384withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA384withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA384withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_224withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_224withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_256withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_256withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_384withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_384withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_512withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA3_512withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA512withECDSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA512withRSA;
import org.jcp.xml.dsig.internal.dom.DOMSignatureMethod.SHA512withRSAandMGF1;
import org.jcp.xml.dsig.internal.dom.DOMXMLSignatureFactory.UnmarshalContext;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public final class DOMXMLSignatureFactory extends XMLSignatureFactory {
   @Override
   public XMLSignature newXMLSignature(SignedInfo si, KeyInfo ki) {
      return new DOMXMLSignature(si, ki, null, null, null);
   }

   @Override
   public XMLSignature newXMLSignature(SignedInfo si, KeyInfo ki, List objects, String id, String signatureValueId) {
      return new DOMXMLSignature(si, ki, objects, id, signatureValueId);
   }

   @Override
   public Reference newReference(String uri, DigestMethod dm) {
      return this.newReference(uri, dm, null, null, null);
   }

   @Override
   public Reference newReference(String uri, DigestMethod dm, List transforms, String type, String id) {
      return new DOMReference(uri, type, dm, transforms, id, this.getProvider());
   }

   @Override
   public Reference newReference(String uri, DigestMethod dm, List appliedTransforms, Data result, List transforms, String type, String id) {
      if (appliedTransforms == null) {
         throw new NullPointerException("appliedTransforms cannot be null");
      } else if (appliedTransforms.isEmpty()) {
         throw new NullPointerException("appliedTransforms cannot be empty");
      } else if (result == null) {
         throw new NullPointerException("result cannot be null");
      } else {
         return new DOMReference(uri, type, dm, appliedTransforms, result, transforms, id, this.getProvider());
      }
   }

   @Override
   public Reference newReference(String uri, DigestMethod dm, List transforms, String type, String id, byte[] digestValue) {
      if (digestValue == null) {
         throw new NullPointerException("digestValue cannot be null");
      } else {
         return new DOMReference(uri, type, dm, null, null, transforms, id, digestValue, this.getProvider());
      }
   }

   @Override
   public SignedInfo newSignedInfo(CanonicalizationMethod cm, SignatureMethod sm, List references) {
      return this.newSignedInfo(cm, sm, references, null);
   }

   @Override
   public SignedInfo newSignedInfo(CanonicalizationMethod cm, SignatureMethod sm, List references, String id) {
      return new DOMSignedInfo(cm, sm, references, id);
   }

   @Override
   public XMLObject newXMLObject(List content, String id, String mimeType, String encoding) {
      return new DOMXMLObject(content, id, mimeType, encoding);
   }

   @Override
   public Manifest newManifest(List references) {
      return this.newManifest(references, null);
   }

   @Override
   public Manifest newManifest(List references, String id) {
      return new DOMManifest(references, id);
   }

   @Override
   public SignatureProperties newSignatureProperties(List props, String id) {
      return new DOMSignatureProperties(props, id);
   }

   @Override
   public SignatureProperty newSignatureProperty(List info, String target, String id) {
      return new DOMSignatureProperty(info, target, id);
   }

   @Override
   public XMLSignature unmarshalXMLSignature(XMLValidateContext context) throws MarshalException {
      if (context == null) {
         throw new NullPointerException("context cannot be null");
      } else {
         return this.unmarshal(((DOMValidateContext)context).getNode(), context);
      }
   }

   @Override
   public XMLSignature unmarshalXMLSignature(XMLStructure xmlStructure) throws MarshalException {
      if (xmlStructure == null) {
         throw new NullPointerException("xmlStructure cannot be null");
      } else if (!(xmlStructure instanceof javax.xml.crypto.dom.DOMStructure)) {
         throw new ClassCastException("xmlStructure must be of type DOMStructure");
      } else {
         return this.unmarshal(((javax.xml.crypto.dom.DOMStructure)xmlStructure).getNode(), new UnmarshalContext());
      }
   }

   private XMLSignature unmarshal(Node node, XMLCryptoContext context) throws MarshalException {
      node.normalize();
      Element element = null;
      if (node.getNodeType() == 9) {
         element = ((Document)node).getDocumentElement();
      } else {
         if (node.getNodeType() != 1) {
            throw new MarshalException("Signature element is not a proper Node");
         }

         element = (Element)node;
      }

      String tag = element.getLocalName();
      String namespace = element.getNamespaceURI();
      if (tag == null || namespace == null) {
         throw new MarshalException("Document implementation must support DOM Level 2 and be namespace aware");
      }

      if ("Signature".equals(tag) && "http://www.w3.org/2000/09/xmldsig#".equals(namespace)) {
         try {
            return new DOMXMLSignature(element, context, this.getProvider());
         } catch (MarshalException me) {
            throw me;
         } catch (Exception e) {
            throw new MarshalException(e);
         }
      } else {
         throw new MarshalException("Invalid Signature tag: " + namespace + ":" + tag);
      }
   }

   @Override
   public boolean isFeatureSupported(String feature) {
      if (feature == null) {
         throw new NullPointerException();
      } else {
         return false;
      }
   }

   @Override
   public DigestMethod newDigestMethod(String algorithm, DigestMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      if (algorithm == null) {
         throw new NullPointerException();
      } else if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#sha1")) {
         return new SHA1(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#sha224")) {
         return new SHA224(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#sha256")) {
         return new SHA256(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#sha384")) {
         return new SHA384(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#sha512")) {
         return new SHA512(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmlenc#ripemd160")) {
         return new RIPEMD160(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#whirlpool")) {
         return new WHIRLPOOL(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-224")) {
         return new SHA3_224(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-256")) {
         return new SHA3_256(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-384")) {
         return new SHA3_384(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-512")) {
         return new SHA3_512(params);
      } else {
         throw new NoSuchAlgorithmException("unsupported algorithm");
      }
   }

   @Override
   public SignatureMethod newSignatureMethod(String algorithm, SignatureMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      if (algorithm == null) {
         throw new NullPointerException();
      } else if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#rsa-sha1")) {
         return new SHA1withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha224")) {
         return new SHA224withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256")) {
         return new SHA256withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha384")) {
         return new SHA384withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-sha512")) {
         return new SHA512withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#rsa-ripemd160")) {
         return new RIPEMD160withRSA(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha1-rsa-MGF1")) {
         return new SHA1withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha224-rsa-MGF1")) {
         return new SHA224withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha256-rsa-MGF1")) {
         return new SHA256withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha384-rsa-MGF1")) {
         return new SHA384withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha512-rsa-MGF1")) {
         return new SHA512withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-224-rsa-MGF1")) {
         return new SHA3_224withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-256-rsa-MGF1")) {
         return new SHA3_256withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-384-rsa-MGF1")) {
         return new SHA3_384withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#sha3-512-rsa-MGF1")) {
         return new SHA3_512withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#rsa-pss")) {
         return new RSAPSS(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#ripemd160-rsa-MGF1")) {
         return new RIPEMD160withRSAandMGF1(params);
      } else if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#dsa-sha1")) {
         return new SHA1withDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2009/xmldsig11#dsa-sha256")) {
         return new SHA256withDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2000/09/xmldsig#hmac-sha1")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.SHA1(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha224")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.SHA224(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha256")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.SHA256(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha384")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.SHA384(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-sha512")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.SHA512(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#hmac-ripemd160")) {
         return new org.jcp.xml.dsig.internal.dom.DOMHMACSignatureMethod.RIPEMD160(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha1")) {
         return new SHA1withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha224")) {
         return new SHA224withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha256")) {
         return new SHA256withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha384")) {
         return new SHA384withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha512")) {
         return new SHA512withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-224")) {
         return new SHA3_224withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-256")) {
         return new SHA3_256withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-384")) {
         return new SHA3_384withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#ecdsa-sha3-512")) {
         return new SHA3_512withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2007/05/xmldsig-more#ecdsa-ripemd160")) {
         return new RIPEMD160withECDSA(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#eddsa-ed25519")) {
         return new EDDSA_ED25519(params);
      } else if (algorithm.equals("http://www.w3.org/2021/04/xmldsig-more#eddsa-ed448")) {
         return new EDDSA_ED448(params);
      } else {
         throw new NoSuchAlgorithmException("unsupported algorithm");
      }
   }

   @Override
   public Transform newTransform(String algorithm, TransformParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      TransformService spi;
      if (this.getProvider() == null) {
         spi = TransformService.getInstance(algorithm, "DOM");
      } else {
         try {
            spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
         } catch (NoSuchAlgorithmException nsae) {
            spi = TransformService.getInstance(algorithm, "DOM");
         }
      }

      spi.init(params);
      return new DOMTransform(spi);
   }

   @Override
   public Transform newTransform(String algorithm, XMLStructure params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      TransformService spi;
      if (this.getProvider() == null) {
         spi = TransformService.getInstance(algorithm, "DOM");
      } else {
         try {
            spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
         } catch (NoSuchAlgorithmException nsae) {
            spi = TransformService.getInstance(algorithm, "DOM");
         }
      }

      if (params == null) {
         spi.init(null);
      } else {
         spi.init(params, null);
      }

      return new DOMTransform(spi);
   }

   @Override
   public CanonicalizationMethod newCanonicalizationMethod(String algorithm, C14NMethodParameterSpec params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      TransformService spi;
      if (this.getProvider() == null) {
         spi = TransformService.getInstance(algorithm, "DOM");
      } else {
         try {
            spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
         } catch (NoSuchAlgorithmException nsae) {
            spi = TransformService.getInstance(algorithm, "DOM");
         }
      }

      spi.init(params);
      return new DOMCanonicalizationMethod(spi);
   }

   @Override
   public CanonicalizationMethod newCanonicalizationMethod(String algorithm, XMLStructure params) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
      TransformService spi;
      if (this.getProvider() == null) {
         spi = TransformService.getInstance(algorithm, "DOM");
      } else {
         try {
            spi = TransformService.getInstance(algorithm, "DOM", this.getProvider());
         } catch (NoSuchAlgorithmException nsae) {
            spi = TransformService.getInstance(algorithm, "DOM");
         }
      }

      if (params == null) {
         spi.init(null);
      } else {
         spi.init(params, null);
      }

      return new DOMCanonicalizationMethod(spi);
   }

   @Override
   public URIDereferencer getURIDereferencer() {
      return DOMURIDereferencer.INSTANCE;
   }
}
