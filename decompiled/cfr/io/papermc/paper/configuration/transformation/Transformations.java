/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.transformation;

import io.papermc.paper.configuration.Configurations;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;

public final class Transformations {
    private static transient /* synthetic */ String sMakzIkVrT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Transformations() {
    }

    public static void moveFromRoot(ConfigurationTransformation.Builder builder, String key, String ... parents) {
        Transformations.moveFromRootAndRename(builder, key, key, parents);
    }

    public static void moveFromRootAndRename(ConfigurationTransformation.Builder builder, String oldKey, String newKey, String ... parents) {
        Transformations.moveFromRootAndRename(builder, NodePath.path(oldKey), newKey, parents);
    }

    public static void moveFromRootAndRename(ConfigurationTransformation.Builder builder, NodePath oldKey, String newKey, String ... parents) {
        builder.addAction(oldKey, (path, value) -> {
            Object[] newPath = new Object[parents.length + 1];
            newPath[parents.length] = newKey;
            System.arraycopy(parents, 0, newPath, 0, parents.length);
            return newPath;
        });
    }

    public static ConfigurationTransformation.VersionedBuilder versionedBuilder() {
        return ConfigurationTransformation.versionedBuilder().versionKey("_version");
    }

    @FunctionalInterface
    public static interface DefaultsAware {
        public void apply(ConfigurationTransformation.Builder var1, Configurations.ContextMap var2, ConfigurationNode var3);
    }
}

