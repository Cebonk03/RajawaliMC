/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.model.path;

import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.path.UrlNormalizer;

@Named
@Singleton
public class DefaultUrlNormalizer
implements UrlNormalizer {
    private static transient /* synthetic */ String tvpdPBaaSE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String normalize(String url) {
        String result = url;
        if (result != null) {
            int idx;
            while ((idx = result.indexOf("/../")) >= 0) {
                int parent;
                if (idx == 0) {
                    result = result.substring(3);
                    continue;
                }
                for (parent = idx - 1; parent >= 0 && result.charAt(parent) == '/'; --parent) {
                }
                if ((parent = result.lastIndexOf(47, parent)) < 0) {
                    result = result.substring(idx + 4);
                    continue;
                }
                result = result.substring(0, parent) + result.substring(idx + 3);
            }
        }
        return result;
    }
}

