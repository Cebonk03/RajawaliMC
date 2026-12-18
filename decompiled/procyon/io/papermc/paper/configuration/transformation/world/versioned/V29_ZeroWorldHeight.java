// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.world.versioned;

import org.spongepowered.configurate.ConfigurateException;
import io.papermc.paper.configuration.type.number.IntOr;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;

public final class V29_ZeroWorldHeight implements TransformAction
{
    private static final int VERSION = 29;
    private static final String FIXES_KEY = "fixes";
    private static final String FALLING_BLOCK_HEIGHT_NERF_KEY = "falling-block-height-nerf";
    private static final String TNT_ENTITY_HEIGHT_NERF_KEY = "tnt-entity-height-nerf";
    private static final String ENVIRONMENT_KEY = "environment";
    private static final String NETHER_CEILING_VOID_DAMAGE_HEIGHT_KEY = "nether-ceiling-void-damage-height";
    private static final V29_ZeroWorldHeight INSTANCE;
    
    private V29_ZeroWorldHeight() {
    }
    
    public static void apply(final ConfigurationTransformation.VersionedBuilder builder) {
        final ConfigurationTransformation transformation = ConfigurationTransformation.builder().addAction(NodePath.path(new Object[] { "fixes", "falling-block-height-nerf" }), (TransformAction)V29_ZeroWorldHeight.INSTANCE).addAction(NodePath.path(new Object[] { "fixes", "tnt-entity-height-nerf" }), (TransformAction)V29_ZeroWorldHeight.INSTANCE).addAction(NodePath.path(new Object[] { "environment", "nether-ceiling-void-damage-height" }), (TransformAction)V29_ZeroWorldHeight.INSTANCE).build();
        builder.addVersion(29, transformation);
    }
    
    public Object[] visitPath(final NodePath path, final ConfigurationNode value) throws ConfigurateException {
        if (value.getInt() == 0) {
            value.set((Object)IntOr.Disabled.DISABLED);
        }
        return null;
    }
    
    static {
        INSTANCE = new V29_ZeroWorldHeight();
    }
}
