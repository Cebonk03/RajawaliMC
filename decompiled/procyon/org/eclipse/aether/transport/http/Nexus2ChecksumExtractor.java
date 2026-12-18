// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transport.http;

import org.apache.http.Header;
import java.util.Collections;
import java.util.Map;
import org.apache.http.HttpResponse;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named("nexus2")
public class Nexus2ChecksumExtractor extends ChecksumExtractor
{
    public static final String NAME = "nexus2";
    
    @Override
    public Map<String, String> extractChecksums(final HttpResponse response) {
        final Header header = response.getFirstHeader("ETag");
        final String etag = (header != null) ? header.getValue() : null;
        if (etag != null) {
            final int start = etag.indexOf("SHA1{");
            final int end = etag.indexOf("}", start + 5);
            if (start >= 0 && end > start) {
                return Collections.singletonMap("SHA-1", etag.substring(start + 5, end));
            }
        }
        return null;
    }
}
