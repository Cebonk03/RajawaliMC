// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import com.google.common.base.Preconditions;
import org.bukkit.scoreboard.Criteria;
import net.minecraft.world.scores.ScoreAccess;
import io.papermc.paper.util.PaperScoreboardFormat;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.scoreboard.Objective;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import net.minecraft.world.scores.ScoreHolder;
import org.bukkit.scoreboard.Score;

final class CraftScore implements Score
{
    private final ScoreHolder entry;
    private final CraftObjective objective;
    
    CraftScore(final CraftObjective objective, final ScoreHolder entry) {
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
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        final ReadOnlyScoreInfo score = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (score != null) {
            return score.value();
        }
        return 0;
    }
    
    @Override
    public void setScore(final int score) {
        this.objective.checkState();
        this.objective.getScoreboard().getHandle().getOrCreatePlayerScore(this.entry, this.objective.getHandle()).set(score);
    }
    
    @Override
    public NumberFormat numberFormat() {
        this.objective.checkState();
        final ReadOnlyScoreInfo scoreInfo = this.objective.getScoreboard().getHandle().getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (scoreInfo == null) {
            return null;
        }
        final net.minecraft.network.chat.numbers.NumberFormat vanilla = scoreInfo.numberFormat();
        if (vanilla == null) {
            return null;
        }
        return PaperScoreboardFormat.asPaper(vanilla);
    }
    
    @Override
    public void numberFormat(final NumberFormat format) {
        this.objective.checkState();
        final ScoreAccess access = this.objective.getScoreboard().getHandle().getOrCreatePlayerScore(this.entry, this.objective.getHandle());
        if (format == null) {
            access.numberFormatOverride(null);
            return;
        }
        access.numberFormatOverride(PaperScoreboardFormat.asVanilla(format));
    }
    
    @Override
    public boolean isScoreSet() {
        this.objective.checkState();
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        return board.getPlayerScoreInfo(this.entry, this.objective.getHandle()) != null;
    }
    
    @Override
    public CraftScoreboard getScoreboard() {
        return this.objective.getScoreboard();
    }
    
    @Override
    public void resetScore() {
        this.objective.checkState();
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        board.resetSinglePlayerScore(this.entry, this.objective.getHandle());
    }
    
    @Override
    public boolean isTriggerable() {
        this.objective.checkState();
        if (this.objective.getTrackedCriteria() != Criteria.TRIGGER) {
            return false;
        }
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        final ReadOnlyScoreInfo scoreInfo = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        return scoreInfo != null && !scoreInfo.isLocked();
    }
    
    @Override
    public void setTriggerable(final boolean triggerable) {
        Preconditions.checkArgument(this.objective.getTrackedCriteria() == Criteria.TRIGGER, (Object)"the criteria isn't 'trigger'");
        this.objective.checkState();
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        if (triggerable) {
            board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).unlock();
        }
        else {
            board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).lock();
        }
    }
    
    @Override
    public Component customName() {
        this.objective.checkState();
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        final ReadOnlyScoreInfo scoreInfo = board.getPlayerScoreInfo(this.entry, this.objective.getHandle());
        if (scoreInfo == null) {
            return null;
        }
        final net.minecraft.network.chat.Component display = board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).display();
        return (display == null) ? null : PaperAdventure.asAdventure(display);
    }
    
    @Override
    public void customName(final Component customName) {
        this.objective.checkState();
        final Scoreboard board = this.objective.getScoreboard().getHandle();
        board.getOrCreatePlayerScore(this.entry, this.objective.getHandle()).display(PaperAdventure.asVanilla(customName));
    }
}
