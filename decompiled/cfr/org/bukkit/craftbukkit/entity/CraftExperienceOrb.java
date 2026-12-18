/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import java.util.UUID;
import net.minecraft.world.entity.ExperienceOrb;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.ExperienceOrb;

public class CraftExperienceOrb
extends CraftEntity
implements org.bukkit.entity.ExperienceOrb {
    private static transient /* synthetic */ String LemQFMrWhl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftExperienceOrb(CraftServer server, ExperienceOrb entity) {
        super(server, entity);
    }

    @Override
    public ExperienceOrb getHandle() {
        return (ExperienceOrb)this.entity;
    }

    @Override
    public int getExperience() {
        return this.getHandle().getValue();
    }

    @Override
    public void setExperience(int value) {
        this.getHandle().setValue(value);
    }

    @Override
    public int getCount() {
        return this.getHandle().count;
    }

    @Override
    public void setCount(int count) {
        this.getHandle().count = count;
    }

    @Override
    public UUID getTriggerEntityId() {
        return this.getHandle().triggerEntityId;
    }

    @Override
    public UUID getSourceEntityId() {
        return this.getHandle().sourceEntityId;
    }

    @Override
    public ExperienceOrb.SpawnReason getSpawnReason() {
        return this.getHandle().spawnReason;
    }
}

