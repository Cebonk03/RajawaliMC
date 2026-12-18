/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.model.interpolation;

import java.util.Properties;
import org.apache.maven.model.building.ModelBuildingRequest;

public interface ModelVersionProcessor {
    public boolean isValidProperty(String var1);

    public void overwriteModelProperties(Properties var1, ModelBuildingRequest var2);
}

