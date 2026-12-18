// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation;

import io.papermc.paper.configuration.Configurations;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;

public final class Transformations
{
    private Transformations() {
    }
    
    public static void moveFromRoot(final ConfigurationTransformation.Builder builder, final String key, final String... parents) {
        moveFromRootAndRename(builder, key, key, parents);
    }
    
    public static void moveFromRootAndRename(final ConfigurationTransformation.Builder builder, final String oldKey, final String newKey, final String... parents) {
        moveFromRootAndRename(builder, NodePath.path(new Object[] { oldKey }), newKey, parents);
    }
    
    public static void moveFromRootAndRename(final ConfigurationTransformation.Builder builder, final NodePath oldKey, final String newKey, final String... parents) {
        builder.addAction(oldKey, (path, value) -> {
            final Object[] newPath = new Object[parents.length + 1];
            newPath[parents.length] = newKey;
            System.arraycopy(parents, 0, newPath, 0, parents.length);
            return newPath;
        });
    }
    
    public static ConfigurationTransformation.VersionedBuilder versionedBuilder() {
        return ConfigurationTransformation.versionedBuilder().versionKey(new Object[] { "_version" });
    }
    
    @FunctionalInterface
    public interface DefaultsAware
    {
        void apply(final ConfigurationTransformation.Builder p0, final Configurations.ContextMap p1, final ConfigurationNode p2);
    }
}
