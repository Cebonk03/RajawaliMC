/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.transformation.world.versioned;

import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.spongepowered.configurate.transformation.TransformAction;

public final class V30_RenameFilterNbtFromSpawnEgg {
    private static final int VERSION = 30;
    private static final NodePath OLD_PATH = NodePath.path("entities", "spawning", "filter-nbt-data-from-spawn-eggs-and-related");
    private static final String NEW_PATH = "filter-bad-tile-entity-nbt-from-falling-blocks";
    private static transient /* synthetic */ String fFAnGnOpdY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V30_RenameFilterNbtFromSpawnEgg() {
    }

    public static void apply(ConfigurationTransformation.VersionedBuilder builder) {
        builder.addVersion(30, ConfigurationTransformation.builder().addAction(OLD_PATH, TransformAction.rename(NEW_PATH)).build());
    }
}

