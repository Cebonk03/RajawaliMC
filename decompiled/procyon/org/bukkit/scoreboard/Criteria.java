// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import org.bukkit.entity.EntityType;
import org.bukkit.Bukkit;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.jetbrains.annotations.NotNull;

public interface Criteria
{
    public static final Criteria DUMMY = Bukkit.getScoreboardCriteria("dummy");
    public static final Criteria TRIGGER = Bukkit.getScoreboardCriteria("trigger");
    public static final Criteria DEATH_COUNT = Bukkit.getScoreboardCriteria("deathCount");
    public static final Criteria PLAYER_KILL_COUNT = Bukkit.getScoreboardCriteria("playerKillCount");
    public static final Criteria TOTAL_KILL_COUNT = Bukkit.getScoreboardCriteria("totalKillCount");
    public static final Criteria HEALTH = Bukkit.getScoreboardCriteria("health");
    public static final Criteria FOOD = Bukkit.getScoreboardCriteria("food");
    public static final Criteria AIR = Bukkit.getScoreboardCriteria("air");
    public static final Criteria ARMOR = Bukkit.getScoreboardCriteria("armor");
    public static final Criteria XP = Bukkit.getScoreboardCriteria("xp");
    public static final Criteria LEVEL = Bukkit.getScoreboardCriteria("level");
    public static final Criteria TEAM_KILL_BLACK = Bukkit.getScoreboardCriteria("teamkill.black");
    public static final Criteria TEAM_KILL_DARK_BLUE = Bukkit.getScoreboardCriteria("teamkill.dark_blue");
    public static final Criteria TEAM_KILL_DARK_GREEN = Bukkit.getScoreboardCriteria("teamkill.dark_green");
    public static final Criteria TEAM_KILL_DARK_AQUA = Bukkit.getScoreboardCriteria("teamkill.dark_aqua");
    public static final Criteria TEAM_KILL_DARK_RED = Bukkit.getScoreboardCriteria("teamkill.dark_red");
    public static final Criteria TEAM_KILL_DARK_PURPLE = Bukkit.getScoreboardCriteria("teamkill.dark_purple");
    public static final Criteria TEAM_KILL_GOLD = Bukkit.getScoreboardCriteria("teamkill.gold");
    public static final Criteria TEAM_KILL_GRAY = Bukkit.getScoreboardCriteria("teamkill.gray");
    public static final Criteria TEAM_KILL_DARK_GRAY = Bukkit.getScoreboardCriteria("teamkill.dark_gray");
    public static final Criteria TEAM_KILL_BLUE = Bukkit.getScoreboardCriteria("teamkill.blue");
    public static final Criteria TEAM_KILL_GREEN = Bukkit.getScoreboardCriteria("teamkill.green");
    public static final Criteria TEAM_KILL_AQUA = Bukkit.getScoreboardCriteria("teamkill.aqua");
    public static final Criteria TEAM_KILL_RED = Bukkit.getScoreboardCriteria("teamkill.red");
    public static final Criteria TEAM_KILL_LIGHT_PURPLE = Bukkit.getScoreboardCriteria("teamkill.light_purple");
    public static final Criteria TEAM_KILL_YELLOW = Bukkit.getScoreboardCriteria("teamkill.yellow");
    public static final Criteria TEAM_KILL_WHITE = Bukkit.getScoreboardCriteria("teamkill.white");
    public static final Criteria KILLED_BY_TEAM_BLACK = Bukkit.getScoreboardCriteria("killedByTeam.black");
    public static final Criteria KILLED_BY_TEAM_DARK_BLUE = Bukkit.getScoreboardCriteria("killedByTeam.dark_blue");
    public static final Criteria KILLED_BY_TEAM_DARK_GREEN = Bukkit.getScoreboardCriteria("killedByTeam.dark_green");
    public static final Criteria KILLED_BY_TEAM_DARK_AQUA = Bukkit.getScoreboardCriteria("killedByTeam.dark_aqua");
    public static final Criteria KILLED_BY_TEAM_DARK_RED = Bukkit.getScoreboardCriteria("killedByTeam.dark_red");
    public static final Criteria KILLED_BY_TEAM_DARK_PURPLE = Bukkit.getScoreboardCriteria("killedByTeam.dark_purple");
    public static final Criteria KILLED_BY_TEAM_GOLD = Bukkit.getScoreboardCriteria("killedByTeam.gold");
    public static final Criteria KILLED_BY_TEAM_GRAY = Bukkit.getScoreboardCriteria("killedByTeam.gray");
    public static final Criteria KILLED_BY_TEAM_DARK_GRAY = Bukkit.getScoreboardCriteria("killedByTeam.dark_gray");
    public static final Criteria KILLED_BY_TEAM_BLUE = Bukkit.getScoreboardCriteria("killedByTeam.blue");
    public static final Criteria KILLED_BY_TEAM_GREEN = Bukkit.getScoreboardCriteria("killedByTeam.green");
    public static final Criteria KILLED_BY_TEAM_AQUA = Bukkit.getScoreboardCriteria("killedByTeam.aqua");
    public static final Criteria KILLED_BY_TEAM_RED = Bukkit.getScoreboardCriteria("killedByTeam.red");
    public static final Criteria KILLED_BY_TEAM_LIGHT_PURPLE = Bukkit.getScoreboardCriteria("killedByTeam.light_purple");
    public static final Criteria KILLED_BY_TEAM_YELLOW = Bukkit.getScoreboardCriteria("killedByTeam.yellow");
    public static final Criteria KILLED_BY_TEAM_WHITE = Bukkit.getScoreboardCriteria("killedByTeam.white");
    
    @NotNull
    String getName();
    
    boolean isReadOnly();
    
    @NotNull
    RenderType getDefaultRenderType();
    
    @NotNull
    default Criteria statistic(@NotNull final Statistic statistic, @NotNull final Material material) {
        Preconditions.checkArgument(statistic != null, (Object)"statistic must not be null");
        Preconditions.checkArgument(material != null, (Object)"material must not be null");
        final Statistic.Type type = statistic.getType();
        Preconditions.checkArgument(type == Statistic.Type.BLOCK || type == Statistic.Type.ITEM, "statistic type must be either BLOCK or ITEM, given %s", type);
        Preconditions.checkArgument(type != Statistic.Type.BLOCK || material.isBlock(), "statistic type is BLOCK but got non-block Material, %s", material);
        Preconditions.checkArgument(type != Statistic.Type.ITEM || material.isItem(), "statistic type is ITEM but got non-item Material, %s", material);
        if (type == Statistic.Type.BLOCK) {
            switch (statistic) {
                case MINE_BLOCK: {
                    return Bukkit.getScoreboardCriteria("minecraft.mined:minecraft." + material.getKey().getKey());
                }
            }
        }
        else if (type == Statistic.Type.ITEM) {
            switch (statistic) {
                case BREAK_ITEM: {
                    return Bukkit.getScoreboardCriteria("minecraft.broken:minecraft." + material.getKey().getKey());
                }
                case CRAFT_ITEM: {
                    return Bukkit.getScoreboardCriteria("minecraft.crafted:minecraft." + material.getKey().getKey());
                }
                case USE_ITEM: {
                    return Bukkit.getScoreboardCriteria("minecraft.used:minecraft." + material.getKey().getKey());
                }
                case PICKUP: {
                    return Bukkit.getScoreboardCriteria("minecraft.picked_up:minecraft." + material.getKey().getKey());
                }
                case DROP: {
                    return Bukkit.getScoreboardCriteria("minecraft.dropped:minecraft." + material.getKey().getKey());
                }
            }
        }
        return statistic(statistic);
    }
    
    @NotNull
    default Criteria statistic(@NotNull final Statistic statistic, @NotNull final EntityType entityType) {
        Preconditions.checkArgument(statistic != null, (Object)"statistic must not be null");
        Preconditions.checkArgument(entityType != null, (Object)"entityType must not be null");
        Preconditions.checkArgument(statistic.getType() == Statistic.Type.ENTITY, "statistic type must be ENTITY, given %s", statistic.getType());
        switch (statistic) {
            case KILL_ENTITY: {
                return Bukkit.getScoreboardCriteria("minecraft.killed:minecraft." + entityType.getKey().getKey());
            }
            case ENTITY_KILLED_BY: {
                return Bukkit.getScoreboardCriteria("minecraft.killed_by:minecraft." + entityType.getKey().getKey());
            }
            default: {
                return statistic(statistic);
            }
        }
    }
    
    @NotNull
    default Criteria statistic(@NotNull final Statistic statistic) {
        Preconditions.checkArgument(statistic != null, (Object)"statistic must not be null");
        return Bukkit.getScoreboardCriteria(Bukkit.getUnsafe().getStatisticCriteriaKey(statistic));
    }
    
    @NotNull
    default Criteria create(@NotNull final String name) {
        return Bukkit.getScoreboardCriteria(name);
    }
}
