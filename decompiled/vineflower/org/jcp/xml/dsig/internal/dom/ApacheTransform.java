package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.slf4j.internal.Logger;
import com.sun.org.slf4j.internal.LoggerFactory;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Set;
import javax.xml.crypto.Data;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.NodeSetData;
import javax.xml.crypto.OctetStreamData;
import javax.xml.crypto.XMLCryptoContext;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.TransformException;
import javax.xml.crypto.dsig.TransformService;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public abstract class ApacheTransform extends TransformService {
   private static final Logger LOG = LoggerFactory.getLogger(ApacheTransform.class);
   private Transform transform;
   protected Document ownerDoc;
   protected Element transformElem;
   protected TransformParameterSpec params;

   @Override
   public final AlgorithmParameterSpec getParameterSpec() {
      return this.params;
   }

   @Override
   public void init(XMLStructure parent, XMLCryptoContext context) throws InvalidAlgorithmParameterException {
      if (context != null && !(context instanceof DOMCryptoContext)) {
         throw new ClassCastException("context must be of type DOMCryptoContext");
      }

      if (parent == null) {
         throw new NullPointerException();
      }

      if (!(parent instanceof javax.xml.crypto.dom.DOMStructure)) {
         throw new ClassCastException("parent must be of type DOMStructure");
      }

      this.transformElem = (Element)((javax.xml.crypto.dom.DOMStructure)parent).getNode();
      this.ownerDoc = DOMUtils.getOwnerDocument(this.transformElem);
   }

   @Override
   public void marshalParams(XMLStructure parent, XMLCryptoContext context) throws MarshalException {
      if (context != null && !(context instanceof DOMCryptoContext)) {
         throw new ClassCastException("context must be of type DOMCryptoContext");
      }

      if (parent == null) {
         throw new NullPointerException();
      }

      if (!(parent instanceof javax.xml.crypto.dom.DOMStructure)) {
         throw new ClassCastException("parent must be of type DOMStructure");
      }

      this.transformElem = (Element)((javax.xml.crypto.dom.DOMStructure)parent).getNode();
      this.ownerDoc = DOMUtils.getOwnerDocument(this.transformElem);
   }

   @Override
   public Data transform(Data data, XMLCryptoContext xc) throws TransformException {
      if (data == null) {
         throw new NullPointerException("data must not be null");
      } else {
         return this.transformIt(data, xc, null);
      }
   }

   @Override
   public Data transform(Data data, XMLCryptoContext xc, OutputStream os) throws TransformException {
      if (data == null) {
         throw new NullPointerException("data must not be null");
      } else if (os == null) {
         throw new NullPointerException("output stream must not be null");
      } else {
         return this.transformIt(data, xc, os);
      }
   }

   private Data transformIt(Data data, XMLCryptoContext xc, OutputStream os) throws TransformException {
      if (this.ownerDoc == null) {
         throw new TransformException("transform must be marshalled");
      }

      if (this.transform == null) {
         try {
            this.transform = new Transform(this.ownerDoc, this.getAlgorithm(), this.transformElem.getChildNodes());
            this.transform.setElement(this.transformElem, xc.getBaseURI());
            LOG.debug("Created transform for algorithm: {}", this.getAlgorithm());
         } catch (Exception ex) {
            throw new TransformException("Couldn't find Transform for: " + this.getAlgorithm(), ex);
         }
      }

      if (Utils.secureValidation(xc)) {
         String algorithm = this.getAlgorithm();
         if (Policy.restrictAlg(algorithm)) {
            throw new TransformException("Transform " + algorithm + " is forbidden when secure validation is enabled");
         }
      }

      XMLSignatureInput in;
      if (data instanceof ApacheData) {
         LOG.debug("ApacheData = true");
         in = ((ApacheData)data).getXMLSignatureInput();
      } else if (data instanceof NodeSetData) {
         LOG.debug("isNodeSet() = true");
         if (data instanceof DOMSubTreeData) {
            LOG.debug("DOMSubTreeData = true");
            DOMSubTreeData subTree = (DOMSubTreeData)data;
            in = new XMLSignatureInput(subTree.getRoot());
            in.setExcludeComments(subTree.excludeComments());
         } else {
            Set<Node> nodeSet = Utils.toNodeSet(((NodeSetData)data).iterator());
            in = new XMLSignatureInput(nodeSet);
         }
      } else {
         LOG.debug("isNodeSet() = false");

         try {
            in = new XMLSignatureInput(((OctetStreamData)data).getOctetStream());
         } catch (Exception ex) {
            throw new TransformException(ex);
         }
      }

      boolean secVal = Utils.secureValidation(xc);
      in.setSecureValidation(secVal);

      try {
         if (os != null) {
            in = this.transform.performTransform(in, os, secVal);
            if (!in.isNodeSet() && !in.isElement()) {
               return null;
            }
         } else {
            in = this.transform.performTransform(in, secVal);
         }

         return in.isOctetStream() ? new ApacheOctetStreamData(in) : new ApacheNodeSetData(in);
      } catch (Exception ex) {
         throw new TransformException(ex);
      }
   }

   @Override
   public final boolean isFeatureSupported(String feature) {
      if (feature == null) {
         throw new NullPointerException();
      } else {
         return false;
      }
   }

   static {
      Init.init();
   }
}
