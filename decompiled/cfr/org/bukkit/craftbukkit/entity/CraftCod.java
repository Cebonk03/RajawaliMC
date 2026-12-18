/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperSchoolableFish;
import net.minecraft.world.entity.animal.fish.Cod;
import org.bukkit.craftbukkit.CraftServer;

public class CraftCod
extends PaperSchoolableFish
implements org.bukkit.entity.Cod {
    private static transient /* synthetic */ String EBkdsjyaya = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCod(CraftServer server, Cod entity) {
        super(server, entity);
    }

    @Override
    public Cod getHandle() {
        return (Cod)this.entity;
    }
}

