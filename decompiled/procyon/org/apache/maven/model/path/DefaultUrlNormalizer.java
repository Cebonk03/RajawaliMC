// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultUrlNormalizer implements UrlNormalizer
{
    @Override
    public String normalize(final String url) {
        String result = url;
        if (result != null) {
            while (true) {
                final int idx = result.indexOf("/../");
                if (idx < 0) {
                    break;
                }
                if (idx == 0) {
                    result = result.substring(3);
                }
                else {
                    int parent;
                    for (parent = idx - 1; parent >= 0 && result.charAt(parent) == '/'; --parent) {}
                    parent = result.lastIndexOf(47, parent);
                    if (parent < 0) {
                        result = result.substring(idx + 4);
                    }
                    else {
                        result = result.substring(0, parent) + result.substring(idx + 3);
                    }
                }
            }
        }
        return result;
    }
}
