// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.security.NoSuchAlgorithmException;
import java.security.MessageDigest;
import java.util.Objects;
import org.apache.logging.log4j.util.Strings;

public final class NameUtil
{
    private NameUtil() {
    }
    
    public static String getSubName(final String name) {
        if (Strings.isEmpty(name)) {
            return null;
        }
        final int i = name.lastIndexOf(46);
        return (i > 0) ? name.substring(0, i) : "";
    }
    
    @Deprecated
    @SuppressFBWarnings(value = { "WEAK_MESSAGE_DIGEST_MD5" }, justification = "Used to create unique identifiers.")
    public static String md5(final String input) {
        Objects.requireNonNull(input, "input");
        try {
            final byte[] inputBytes = input.getBytes();
            final MessageDigest digest = MessageDigest.getInstance("MD5");
            final byte[] bytes = digest.digest(inputBytes);
            final StringBuilder md5 = new StringBuilder(bytes.length * 2);
            for (final byte b : bytes) {
                md5.append(Character.forDigit((0xFF & b) >> 4, 16));
                md5.append(Character.forDigit(0xF & b, 16));
            }
            return md5.toString();
        }
        catch (final NoSuchAlgorithmException error) {
            throw new RuntimeException(error);
        }
    }
}
