/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transport.http;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.eclipse.aether.transport.http.ChecksumExtractor;

@Singleton
@Named(value="x-checksum")
public class XChecksumChecksumExtractor
extends ChecksumExtractor {
    public static final String NAME = "x-checksum";
    private static transient /* synthetic */ String BwmQMcegxS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Map<String, String> extractChecksums(HttpResponse response) {
        HashMap<String, String> result = new HashMap<String, String>();
        String value = this.extractChecksum(response, "x-checksum-sha1");
        if (value != null) {
            result.put("SHA-1", value);
        }
        if ((value = this.extractChecksum(response, "x-checksum-md5")) != null) {
            result.put("MD5", value);
        }
        if (!result.isEmpty()) {
            return result;
        }
        value = this.extractChecksum(response, "x-goog-meta-checksum-sha1");
        if (value != null) {
            result.put("SHA-1", value);
        }
        if ((value = this.extractChecksum(response, "x-goog-meta-checksum-md5")) != null) {
            result.put("MD5", value);
        }
        return result.isEmpty() ? null : result;
    }

    private String extractChecksum(HttpResponse response, String name) {
        Header header = response.getFirstHeader(name);
        return header != null ? header.getValue() : null;
    }
}

