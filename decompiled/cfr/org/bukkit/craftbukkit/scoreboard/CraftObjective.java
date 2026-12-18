/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scoreboard;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.util.PaperScoreboardFormat;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.OfflinePlayer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.scoreboard.CraftCriteria;
import org.bukkit.craftbukkit.scoreboard.CraftScore;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboard;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboardComponent;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboardTranslations;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;

final class CraftObjective
extends CraftScoreboardComponent
implements org.bukkit.scoreboard.Objective {
    private final Objective objective;
    private final CraftCriteria criteria;
    private static transient /* synthetic */ String OoHNWTjmBF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftObjective(CraftScoreboard scoreboard, Objective objective) {
        super(scoreboard);
        this.objective = objective;
        this.criteria = CraftCriteria.getFromNMS(objective);
    }

    Objective getHandle() {
        return this.objective;
    }

    @Override
    public String getName() {
        this.checkState();
        return this.objective.getName();
    }

    @Override
    public Component displayName() throws IllegalStateException {
        this.checkState();
        return PaperAdventure.asAdventure(this.objective.getDisplayName());
    }

    @Override
    public void displayName(Component displayName) throws IllegalStateException, IllegalArgumentException {
        this.checkState();
        if (displayName == null) {
            displayName = Component.empty();
        }
        this.objective.setDisplayName(PaperAdventure.asVanilla(displayName));
    }

    @Override
    public String getDisplayName() {
        this.checkState();
        return CraftChatMessage.fromComponent(this.objective.getDisplayName());
    }

    @Override
    public void setDisplayName(String displayName) {
        Preconditions.checkArgument(displayName != null, "Display name cannot be null");
        this.checkState();
        this.objective.setDisplayName(CraftChatMessage.fromString(displayName)[0]);
    }

    @Override
    public String getCriteria() {
        this.checkState();
        return this.criteria.name;
    }

    @Override
    public Criteria getTrackedCriteria() {
        this.checkState();
        return this.criteria;
    }

    @Override
    public boolean isModifiable() {
        this.checkState();
        return !this.criteria.criteria.isReadOnly();
    }

    @Override
    public void setDisplaySlot(org.bukkit.scoreboard.DisplaySlot slot) {
        this.checkState();
        Scoreboard board = ((CraftScoreboard)this.getScoreboard()).getHandle();
        for (DisplaySlot displaySlot : DisplaySlot.values()) {
            if (board.getDisplayObjective(displaySlot) != this.objective) continue;
            board.setDisplayObjective(displaySlot, null);
        }
        if (slot != null) {
            DisplaySlot displaySlot = CraftScoreboardTranslations.fromBukkitSlot(slot);
            board.setDisplayObjective(displaySlot, this.getHandle());
        }
    }

    @Override
    public org.bukkit.scoreboard.DisplaySlot getDisplaySlot() {
        this.checkState();
        Scoreboard board = ((CraftScoreboard)this.getScoreboard()).getHandle();
        Objective objective = this.objective;
        for (DisplaySlot i : DisplaySlot.values()) {
            if (board.getDisplayObjective(i) != objective) continue;
            return CraftScoreboardTranslations.toBukkitSlot(i);
        }
        return null;
    }

    @Override
    public void setRenderType(RenderType renderType) {
        Preconditions.checkArgument(renderType != null, "RenderType cannot be null");
        this.checkState();
        this.objective.setRenderType(CraftScoreboardTranslations.fromBukkitRender(renderType));
    }

    @Override
    public RenderType getRenderType() {
        this.checkState();
        return CraftScoreboardTranslations.toBukkitRender(this.objective.getRenderType());
    }

    @Override
    public Score getScore(OfflinePlayer player) {
        this.checkState();
        return new CraftScore(this, CraftScoreboard.getScoreHolder(player));
    }

    @Override
    public Score getScore(String entry) {
        Preconditions.checkArgument(entry != null, "Entry cannot be null");
        Preconditions.checkArgument(entry.length() <= Short.MAX_VALUE, "Score '" + entry + "' is longer than the limit of 32767 characters");
        this.checkState();
        return new CraftScore(this, CraftScoreboard.getScoreHolder(entry));
    }

    @Override
    public Score getScoreFor(Entity entity) throws IllegalArgumentException, IllegalStateException {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.checkState();
        return new CraftScore(this, ((CraftEntity)entity).getHandle());
    }

    @Override
    public io.papermc.paper.scoreboard.numbers.NumberFormat numberFormat() {
        this.checkState();
        NumberFormat vanilla = this.objective.numberFormat();
        if (vanilla == null) {
            return null;
        }
        return PaperScoreboardFormat.asPaper(vanilla);
    }

    @Override
    public void numberFormat(io.papermc.paper.scoreboard.numbers.NumberFormat format) {
        this.checkState();
        if (format == null) {
            this.objective.setNumberFormat(null);
            return;
        }
        this.objective.setNumberFormat(PaperScoreboardFormat.asVanilla(format));
    }

    @Override
    public void unregister() {
        this.checkState();
        ((CraftScoreboard)this.getScoreboard()).getHandle().removeObjective(this.objective);
    }

    @Override
    public boolean willAutoUpdateDisplay() {
        this.checkState();
        return this.objective.displayAutoUpdate();
    }

    @Override
    public void setAutoUpdateDisplay(boolean autoUpdateDisplay) {
        this.checkState();
        this.objective.setDisplayAutoUpdate(autoUpdateDisplay);
    }

    @Override
    void checkState() {
        Preconditions.checkState(((CraftScoreboard)this.getScoreboard()).getHandle().getObjective(this.objective.getName()) != null, "Unregistered scoreboard component");
    }

    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (this.objective != null ? this.objective.hashCode() : 0);
        return hash;
    }

    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        CraftObjective other = (CraftObjective)obj;
        return Objects.equals(this.objective, other.objective);
    }
}

