/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import org.bukkit.Location;
import org.bukkit.generator.structure.Structure;
import org.bukkit.util.StructureSearchResult;

public record CraftStructureSearchResult(Structure structure, Location location) implements StructureSearchResult
{
    private static transient /* synthetic */ String hztxvfXoSM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Structure getStructure() {
        return this.structure;
    }

    @Override
    public Location getLocation() {
        return this.location;
    }
}

