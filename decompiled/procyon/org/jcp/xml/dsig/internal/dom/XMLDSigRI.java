// 
// Decompiled by Procyon v0.6.0
// 

package org.jcp.xml.dsig.internal.dom;

import java.security.ProviderException;
import java.security.NoSuchAlgorithmException;
import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.List;
import java.security.AccessController;
import java.util.Map;
import java.util.HashMap;
import java.security.PrivilegedAction;
import java.security.Provider;

public final class XMLDSigRI extends Provider
{
    static final long serialVersionUID = -5049765099299494554L;
    private static final String INFO = "XMLDSig (DOM XMLSignatureFactory; DOM KeyInfoFactory; C14N 1.0, C14N 1.1, Exclusive C14N, Base64, Enveloped, XPath, XPath2, XSLT TransformServices)";
    private static final String VER;
    
    public XMLDSigRI() {
        super("XMLDSig", XMLDSigRI.VER, "XMLDSig (DOM XMLSignatureFactory; DOM KeyInfoFactory; C14N 1.0, C14N 1.1, Exclusive C14N, Base64, Enveloped, XPath, XPath2, XSLT TransformServices)");
        final Provider p = this;
        AccessController.doPrivileged((PrivilegedAction<Object>)new PrivilegedAction<Void>() {
            @Override
            public Void run() {
                final Map<String, String> MECH_TYPE = new HashMap<String, String>();
                MECH_TYPE.put("MechanismType", "DOM");
                Provider.this.putService(new ProviderService(p, "XMLSignatureFactory", "DOM", "org.jcp.xml.dsig.internal.dom.DOMXMLSignatureFactory"));
                Provider.this.putService(new ProviderService(p, "KeyInfoFactory", "DOM", "org.jcp.xml.dsig.internal.dom.DOMKeyInfoFactory"));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/TR/2001/REC-xml-c14n-20010315", "org.jcp.xml.dsig.internal.dom.DOMCanonicalXMLC14NMethod", new String[] { "INCLUSIVE" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments", "org.jcp.xml.dsig.internal.dom.DOMCanonicalXMLC14NMethod", new String[] { "INCLUSIVE_WITH_COMMENTS" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2006/12/xml-c14n11", "org.jcp.xml.dsig.internal.dom.DOMCanonicalXMLC14N11Method", (String[])null, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2006/12/xml-c14n11#WithComments", "org.jcp.xml.dsig.internal.dom.DOMCanonicalXMLC14N11Method", (String[])null, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2001/10/xml-exc-c14n#", "org.jcp.xml.dsig.internal.dom.DOMExcC14NMethod", new String[] { "EXCLUSIVE" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2001/10/xml-exc-c14n#WithComments", "org.jcp.xml.dsig.internal.dom.DOMExcC14NMethod", new String[] { "EXCLUSIVE_WITH_COMMENTS" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2000/09/xmldsig#base64", "org.jcp.xml.dsig.internal.dom.DOMBase64Transform", new String[] { "BASE64" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2000/09/xmldsig#enveloped-signature", "org.jcp.xml.dsig.internal.dom.DOMEnvelopedTransform", new String[] { "ENVELOPED" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/2002/06/xmldsig-filter2", "org.jcp.xml.dsig.internal.dom.DOMXPathFilter2Transform", new String[] { "XPATH2" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/TR/1999/REC-xpath-19991116", "org.jcp.xml.dsig.internal.dom.DOMXPathTransform", new String[] { "XPATH" }, MECH_TYPE));
                Provider.this.putService(new ProviderService(p, "TransformService", "http://www.w3.org/TR/1999/REC-xslt-19991116", "org.jcp.xml.dsig.internal.dom.DOMXSLTTransform", new String[] { "XSLT" }, MECH_TYPE));
                return null;
            }
        });
    }
    
    static {
        VER = AccessController.doPrivileged((PrivilegedAction<String>)new PrivilegedAction<String>() {
            @Override
            public String run() {
                return System.getProperty("java.specification.version");
            }
        });
    }
    
    private static final class ProviderService extends Service
    {
        ProviderService(final Provider p, final String type, final String algo, final String cn) {
            super(p, type, algo, cn, null, null);
        }
        
        ProviderService(final Provider p, final String type, final String algo, final String cn, final String[] aliases) {
            super(p, type, algo, cn, (aliases == null) ? null : Arrays.asList(aliases), null);
        }
        
        ProviderService(final Provider p, final String type, final String algo, final String cn, final String[] aliases, final Map<String, String> attrs) {
            super(p, type, algo, cn, (aliases == null) ? null : Arrays.asList(aliases), attrs);
        }
        
        @Override
        public Object newInstance(final Object ctrParamObj) throws NoSuchAlgorithmException {
            final String type = this.getType();
            if (ctrParamObj != null) {
                throw new InvalidParameterException("constructorParameter not used with " + type + " engines");
            }
            final String algo = this.getAlgorithm();
            try {
                if ("XMLSignatureFactory".equals(type)) {
                    if ("DOM".equals(algo)) {
                        return new DOMXMLSignatureFactory();
                    }
                }
                else if ("KeyInfoFactory".equals(type)) {
                    if ("DOM".equals(algo)) {
                        return new DOMKeyInfoFactory();
                    }
                }
                else if ("TransformService".equals(type)) {
                    if (algo.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315") || algo.equals("http://www.w3.org/TR/2001/REC-xml-c14n-20010315#WithComments")) {
                        return new DOMCanonicalXMLC14NMethod();
                    }
                    if ("http://www.w3.org/2006/12/xml-c14n11".equals(algo) || "http://www.w3.org/2006/12/xml-c14n11#WithComments".equals(algo)) {
                        return new DOMCanonicalXMLC14N11Method();
                    }
                    if (algo.equals("http://www.w3.org/2001/10/xml-exc-c14n#") || algo.equals("http://www.w3.org/2001/10/xml-exc-c14n#WithComments")) {
                        return new DOMExcC14NMethod();
                    }
                    if (algo.equals("http://www.w3.org/2000/09/xmldsig#base64")) {
                        return new DOMBase64Transform();
                    }
                    if (algo.equals("http://www.w3.org/2000/09/xmldsig#enveloped-signature")) {
                        return new DOMEnvelopedTransform();
                    }
                    if (algo.equals("http://www.w3.org/2002/06/xmldsig-filter2")) {
                        return new DOMXPathFilter2Transform();
                    }
                    if (algo.equals("http://www.w3.org/TR/1999/REC-xpath-19991116")) {
                        return new DOMXPathTransform();
                    }
                    if (algo.equals("http://www.w3.org/TR/1999/REC-xslt-19991116")) {
                        return new DOMXSLTTransform();
                    }
                }
            }
            catch (final Exception ex) {
                throw new NoSuchAlgorithmException("Error constructing " + type + " for " + algo + " using XMLDSig", (Throwable)ex);
            }
            throw new ProviderException("No impl for " + algo + " " + type);
        }
    }
}
