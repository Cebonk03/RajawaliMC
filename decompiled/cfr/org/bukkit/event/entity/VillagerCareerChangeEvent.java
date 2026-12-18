/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Villager;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class VillagerCareerChangeEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private Villager.Profession profession;
    private final ChangeReason reason;
    private boolean cancelled;
    private static transient /* synthetic */ String EwrRmwfiik = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public VillagerCareerChangeEvent(@NotNull Villager villager, @NotNull Villager.Profession profession, @NotNull ChangeReason reason) {
        super(villager);
        this.profession = profession;
        this.reason = reason;
    }

    @Override
    @NotNull
    public Villager getEntity() {
        return (Villager)this.entity;
    }

    @NotNull
    public Villager.Profession getProfession() {
        return this.profession;
    }

    public void setProfession(@NotNull Villager.Profession profession) {
        this.profession = profession;
    }

    @NotNull
    public ChangeReason getReason() {
        return this.reason;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public static enum ChangeReason {
        LOSING_JOB,
        EMPLOYED;

    }
}

