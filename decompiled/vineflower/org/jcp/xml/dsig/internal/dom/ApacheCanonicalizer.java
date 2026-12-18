package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.Init;
import com.sun.org.apache.xml.internal.security.c14n.Canonicalizer;
import com.sun.org.apache.xml.internal.security.c14n.InvalidCanonicalizerException;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.transforms.Transform;
import com.sun.org.slf4j.internal.Logger;
import com.sun.org.slf4j.internal.LoggerFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public abstract class ApacheCanonicalizer extends TransformService {
   private static final Logger LOG = LoggerFactory.getLogger(ApacheCanonicalizer.class);
   protected Canonicalizer canonicalizer;
   private Transform apacheTransform;
   protected String inclusiveNamespaces;
   protected C14NMethodParameterSpec params;
   protected Document ownerDoc;
   protected Element transformElem;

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

   public Data canonicalize(Data data, XMLCryptoContext xc) throws TransformException {
      return this.canonicalize(data, xc, null);
   }

   public Data canonicalize(Data data, XMLCryptoContext xc, OutputStream os) throws TransformException {
      if (this.canonicalizer == null) {
         try {
            this.canonicalizer = Canonicalizer.getInstance(this.getAlgorithm());
            LOG.debug("Created canonicalizer for algorithm: {}", this.getAlgorithm());
         } catch (InvalidCanonicalizerException ice) {
            throw new TransformException("Couldn't find Canonicalizer for: " + this.getAlgorithm() + ": " + ice.getMessage(), ice);
         }
      }

      boolean isByteArrayOutputStream = os == null;
      OutputStream writer = isByteArrayOutputStream ? new ByteArrayOutputStream() : os;

      try {
         boolean secVal = Utils.secureValidation(xc);
         Set<Node> nodeSet = null;
         if (data instanceof ApacheData) {
            XMLSignatureInput in = ((ApacheData)data).getXMLSignatureInput();
            if (in.isElement()) {
               if (this.inclusiveNamespaces != null) {
                  this.canonicalizer.canonicalizeSubtree(in.getSubNode(), this.inclusiveNamespaces, writer);
                  return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
               }

               this.canonicalizer.canonicalizeSubtree(in.getSubNode(), writer);
               return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }

            if (!in.isNodeSet()) {
               this.canonicalizer.canonicalize(Utils.readBytesFromStream(in.getOctetStream()), writer, secVal);
               return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }

            nodeSet = in.getNodeSet();
         } else {
            if (data instanceof DOMSubTreeData subTree) {
               if (this.inclusiveNamespaces != null) {
                  this.canonicalizer.canonicalizeSubtree(subTree.getRoot(), this.inclusiveNamespaces, writer);
                  return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
               }

               this.canonicalizer.canonicalizeSubtree(subTree.getRoot(), writer);
               return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }

            if (!(data instanceof NodeSetData<?> nsd)) {
               this.canonicalizer.canonicalize(Utils.readBytesFromStream(((OctetStreamData)data).getOctetStream()), writer, secVal);
               return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
            }

            nodeSet = Utils.toNodeSet(nsd.iterator());
            LOG.debug("Canonicalizing {} nodes", nodeSet.size());
         }

         if (this.inclusiveNamespaces != null) {
            this.canonicalizer.canonicalizeXPathNodeSet(nodeSet, this.inclusiveNamespaces, writer);
            return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
         } else {
            this.canonicalizer.canonicalizeXPathNodeSet(nodeSet, writer);
            return new OctetStreamData(new ByteArrayInputStream(this.getC14nBytes(writer, isByteArrayOutputStream)));
         }
      } catch (Exception e) {
         throw new TransformException(e);
      }
   }

   private byte[] getC14nBytes(OutputStream outputStream, boolean isByteArrayOutputStream) {
      return isByteArrayOutputStream ? ((ByteArrayOutputStream)outputStream).toByteArray() : null;
   }

   @Override
   public Data transform(Data data, XMLCryptoContext xc, OutputStream os) throws TransformException {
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
            this.apacheTransform = new Transform(this.ownerDoc, this.getAlgorithm(), this.transformElem.getChildNodes());
            this.apacheTransform.setElement(this.transformElem, xc.getBaseURI());
            LOG.debug("Created transform for algorithm: {}", this.getAlgorithm());
         } catch (Exception ex) {
            throw new TransformException("Couldn't find Transform for: " + this.getAlgorithm(), ex);
         }
      }

      XMLSignatureInput in;
      if (data instanceof ApacheData) {
         LOG.debug("ApacheData = true");
         in = ((ApacheData)data).getXMLSignatureInput();
      } else if (data instanceof NodeSetData) {
         LOG.debug("isNodeSet() = true");
         if (data instanceof DOMSubTreeData subTree) {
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
         in = this.apacheTransform.performTransform(in, os, secVal);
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
