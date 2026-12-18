// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.properties;

import java.security.GeneralSecurityException;
import java.security.SignatureException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.security.PublicKey;
import javax.annotation.Nullable;
import com.google.gson.annotations.SerializedName;

record Property(@SerializedName("name") String name, @SerializedName("value") String value, @Nullable @SerializedName("signature") String signature) {
    public Property(final String name, final String value) {
        this(name, value, null);
    }
    
    public boolean hasSignature() {
        return this.signature != null;
    }
    
    @Deprecated
    public boolean isSignatureValid(final PublicKey publicKey) {
        try {
            final Signature signature = Signature.getInstance("SHA1withRSA");
            signature.initVerify(publicKey);
            signature.update(this.value.getBytes(StandardCharsets.US_ASCII));
            return signature.verify(Base64.getDecoder().decode(this.signature));
        }
        catch (final NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @SerializedName("name")
    public String name() {
        return this.name;
    }
    
    @SerializedName("value")
    public String value() {
        return this.value;
    }
    
    @SerializedName("signature")
    @Nullable
    public String signature() {
        return this.signature;
    }
}
