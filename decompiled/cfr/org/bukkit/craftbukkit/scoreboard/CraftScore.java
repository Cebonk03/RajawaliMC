/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scoreboard;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.util.PaperScoreboardFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.craftbukkit.scoreboard.CraftObjective;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboard;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;

final class CraftScore
implements Score {
    private final ScoreHolder entry;
    private final CraftObjective objective;
    private static transient /* synthetic */ String jAPhIDkDQz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftScore(CraftObjective objective, ScoreHolder entry) {
        this.objective = objective;
        this.entry = entry;
    }

    @Override
    public OfflinePlayer getPlayer() {
        return Bukkit.getOfflinePlayer(this.entry.getScoreboardName());
    }

    @Override
    public String getEntry() {
        return this.entry.getScoreboardName();
    }

    @Override
    public Objective getObjective() {
        return this.objective;
    }

    @Override
    public int getScore() {
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        ReadOnlyScoreInfo score = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (score != null) {
            return score.value();
        }
        return 0;
    }

    @Override
    public void setScore(int score) {
        this.objective.checkState();
        ((CraftScoreboard)this.objective.getScoreboard()).getHandle().getOrCreatePlayerScore(this.entry, this.objective.getHandle()).set(score);
    }

    @Override
    public io.papermc.paper.scoreboard.numbers.NumberFormat numberFormat() {
        this.objective.checkState();
        ReadOnlyScoreInfo scoreInfo = ((CraftScoreboard)this.objective.getScoreboard()).getHandle().getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (scoreInfo == null) {
            return null;
        }
        NumberFormat vanilla = scoreInfo.numberFormat();
        if (vanilla == null) {
            return null;
        }
        return PaperScoreboardFormat.asPaper(vanilla);
    }

    @Override
    public void numberFormat(io.papermc.paper.scoreboard.numbers.NumberFormat format) {
        this.objective.checkState();
        ScoreAccess access = ((CraftScoreboard)this.objective.getScoreboard()).getHandle().getOrCreatePlayerScore(this.entry, this.objective.getHandle());
        if (format == null) {
            access.numberFormatOverride(null);
            return;
        }
        access.numberFormatOverride(PaperScoreboardFormat.asVanilla(format));
    }

    @Override
    public boolean isScoreSet() {
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        return board.getPlayerScoreInfo(this.entry, this.objective.getHandle()) != null;
    }

    @Override
    public CraftScoreboard getScoreboard() {
        return this.objective.getScoreboard();
    }

    @Override
    public void resetScore() {
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        board.resetSinglePlayerScore(this.entry, this.objective.getHandle());
    }

    @Override
    public boolean isTriggerable() {
        this.objective.checkState();
        if (this.objective.getTrackedCriteria() != Criteria.TRIGGER) {
            return false;
        }
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        ReadOnlyScoreInfo scoreInfo = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        return scoreInfo != null && !scoreInfo.isLocked();
    }

    @Override
    public void setTriggerable(boolean triggerable) {
        Preconditions.checkArgument(this.objective.getTrackedCriteria() == Criteria.TRIGGER, "the criteria isn't 'trigger'");
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        if (triggerable) {
            board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).unlock();
        } else {
            board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).lock();
        }
    }

    @Override
    public net.kyori.adventure.text.Component customName() {
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        ReadOnlyScoreInfo scoreInfo = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (scoreInfo == null) {
            return null;
        }
        Component display = board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).display();
        return display == null ? null : PaperAdventure.asAdventure(display);
    }

    @Override
    public void customName(net.kyori.adventure.text.Component customName) {
        this.objective.checkState();
        Scoreboard board = ((CraftScoreboard)this.objective.getScoreboard()).getHandle();
        board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).display(PaperAdventure.asVanilla(customName));
    }
}

