/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scoreboard;

import org.bukkit.craftbukkit.scoreboard.CraftScoreboard;

abstract class CraftScoreboardComponent {
    private final CraftScoreboard scoreboard;

    CraftScoreboardComponent(CraftScoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    public CraftScoreboard getScoreboard() {
        return this.scoreboard;
    }

    abstract void checkState();

    abstract void unregister();
}

