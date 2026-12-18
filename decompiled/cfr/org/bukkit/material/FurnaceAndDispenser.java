/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.material.DirectionalContainer;

@Deprecated(since="1.13", forRemoval=true)
public class FurnaceAndDispenser
extends DirectionalContainer {
    private static transient /* synthetic */ String SHlbAJaphi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FurnaceAndDispenser(Material type) {
        super(type);
    }

    @Deprecated(since="1.6.2")
    public FurnaceAndDispenser(Material type, byte data) {
        super(type, data);
    }

    @Override
    public FurnaceAndDispenser clone() {
        return (FurnaceAndDispenser)super.clone();
    }
}

