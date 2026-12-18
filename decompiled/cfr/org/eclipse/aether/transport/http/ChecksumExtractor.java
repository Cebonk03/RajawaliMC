/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transport.http;

import java.util.Map;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpResponseException;
import org.apache.http.client.methods.HttpUriRequest;

public abstract class ChecksumExtractor {
    public void prepareRequest(HttpUriRequest request) {
    }

    public boolean retryWithoutExtractor(HttpResponseException exception) {
        return false;
    }

    public abstract Map<String, String> extractChecksums(HttpResponse var1);
}

