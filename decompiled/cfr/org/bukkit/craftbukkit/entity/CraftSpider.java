/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.spider.Spider;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftMonster;

public class CraftSpider
extends CraftMonster
implements org.bukkit.entity.Spider {
    private static transient /* synthetic */ String viJupvFvTG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSpider(CraftServer server, Spider entity) {
        super(server, entity);
    }

    @Override
    public Spider getHandle() {
        return (Spider)this.entity;
    }
}

