/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import java.io.File;
import java.util.Map;
import java.util.Properties;

public interface TrackingFileManager {
    public Properties read(File var1);

    public Properties update(File var1, Map<String, String> var2);
}

