/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import java.util.UUID;
import net.minecraft.world.entity.Interaction;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Interaction;

public class CraftInteraction
extends CraftEntity
implements org.bukkit.entity.Interaction {
    private static transient /* synthetic */ String ZfgrIZKLlM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftInteraction(CraftServer server, Interaction entity) {
        super(server, entity);
    }

    @Override
    public Interaction getHandle() {
        return (Interaction)this.entity;
    }

    @Override
    public float getInteractionWidth() {
        return this.getHandle().getWidth();
    }

    @Override
    public void setInteractionWidth(float width) {
        this.getHandle().setWidth(width);
    }

    @Override
    public float getInteractionHeight() {
        return this.getHandle().getHeight();
    }

    @Override
    public void setInteractionHeight(float height) {
        this.getHandle().setHeight(height);
    }

    @Override
    public boolean isResponsive() {
        return this.getHandle().getResponse();
    }

    @Override
    public void setResponsive(boolean response) {
        this.getHandle().setResponse(response);
    }

    @Override
    public Interaction.PreviousInteraction getLastAttack() {
        Interaction.PlayerAction last = this.getHandle().attack;
        return last != null ? new CraftPreviousInteraction(last.player(), last.timestamp()) : null;
    }

    @Override
    public Interaction.PreviousInteraction getLastInteraction() {
        Interaction.PlayerAction last = this.getHandle().interaction;
        return last != null ? new CraftPreviousInteraction(last.player(), last.timestamp()) : null;
    }

    private static class CraftPreviousInteraction
    implements Interaction.PreviousInteraction {
        private final UUID uuid;
        private final long timestamp;
        private static transient /* synthetic */ String FyyIreViJI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public CraftPreviousInteraction(UUID uuid, long timestamp) {
            this.uuid = uuid;
            this.timestamp = timestamp;
        }

        @Override
        public OfflinePlayer getPlayer() {
            return Bukkit.getOfflinePlayer(this.uuid);
        }

        @Override
        public long getTimestamp() {
            return this.timestamp;
        }
    }
}

