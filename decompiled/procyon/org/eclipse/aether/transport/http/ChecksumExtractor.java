// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transport.http;

import java.util.Map;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpResponseException;
import org.apache.http.client.methods.HttpUriRequest;

public abstract class ChecksumExtractor
{
    public void prepareRequest(final HttpUriRequest request) {
    }
    
    public boolean retryWithoutExtractor(final HttpResponseException exception) {
        return false;
    }
    
    public abstract Map<String, String> extractChecksums(final HttpResponse p0);
}
