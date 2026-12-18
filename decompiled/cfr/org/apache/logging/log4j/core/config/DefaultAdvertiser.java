/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.config;

import java.util.Map;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.net.Advertiser;

@Plugin(name="Default", category="Core", elementType="advertiser", printObject=false)
public class DefaultAdvertiser
implements Advertiser {
    private static transient /* synthetic */ String ItlEuYYuOg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Object advertise(Map<String, String> properties) {
        return null;
    }

    @Override
    public void unadvertise(Object advertisedObject) {
    }
}

