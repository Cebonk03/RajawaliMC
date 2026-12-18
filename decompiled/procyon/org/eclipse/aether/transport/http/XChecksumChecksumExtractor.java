// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transport.http;

import org.apache.http.Header;
import java.util.HashMap;
import java.util.Map;
import org.apache.http.HttpResponse;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named("x-checksum")
public class XChecksumChecksumExtractor extends ChecksumExtractor
{
    public static final String NAME = "x-checksum";
    
    @Override
    public Map<String, String> extractChecksums(final HttpResponse response) {
        final HashMap<String, String> result = new HashMap<String, String>();
        String value = this.extractChecksum(response, "x-checksum-sha1");
        if (value != null) {
            result.put("SHA-1", value);
        }
        value = this.extractChecksum(response, "x-checksum-md5");
        if (value != null) {
            result.put("MD5", value);
        }
        if (!result.isEmpty()) {
            return result;
        }
        value = this.extractChecksum(response, "x-goog-meta-checksum-sha1");
        if (value != null) {
            result.put("SHA-1", value);
        }
        value = this.extractChecksum(response, "x-goog-meta-checksum-md5");
        if (value != null) {
            result.put("MD5", value);
        }
        return result.isEmpty() ? null : result;
    }
    
    private String extractChecksum(final HttpResponse response, final String name) {
        final Header header = response.getFirstHeader(name);
        return (header != null) ? header.getValue() : null;
    }
}
