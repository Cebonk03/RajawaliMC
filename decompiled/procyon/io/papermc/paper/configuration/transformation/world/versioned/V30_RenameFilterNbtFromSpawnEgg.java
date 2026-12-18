// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.transformation.world.versioned;

import org.spongepowered.configurate.transformation.TransformAction;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.NodePath;

public final class V30_RenameFilterNbtFromSpawnEgg
{
    private static final int VERSION = 30;
    private static final NodePath OLD_PATH;
    private static final String NEW_PATH = "filter-bad-tile-entity-nbt-from-falling-blocks";
    
    private V30_RenameFilterNbtFromSpawnEgg() {
    }
    
    public static void apply(final ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(30, ConfigurationTransformation.builder().addAction(V30_RenameFilterNbtFromSpawnEgg.OLD_PATH, TransformAction.rename((Object)"filter-bad-tile-entity-nbt-from-falling-blocks")).build());
    }
    
    static {
        OLD_PATH = NodePath.path(new Object[] { "entities", "spawning", "filter-nbt-data-from-spawn-eggs-and-related" });
    }
}
