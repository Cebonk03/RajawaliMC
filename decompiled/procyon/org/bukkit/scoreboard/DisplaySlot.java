// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scoreboard;

import java.util.function.Function;
import net.kyori.adventure.util.Index;
import org.jspecify.annotations.NullMarked;

@NullMarked
public enum DisplaySlot
{
    PLAYER_LIST("list"), 
    SIDEBAR("sidebar"), 
    BELOW_NAME("below_name"), 
    SIDEBAR_TEAM_BLACK("sidebar.team.black"), 
    SIDEBAR_TEAM_DARK_BLUE("sidebar.team.dark_blue"), 
    SIDEBAR_TEAM_DARK_GREEN("sidebar.team.dark_green"), 
    SIDEBAR_TEAM_DARK_AQUA("sidebar.team.dark_aqua"), 
    SIDEBAR_TEAM_DARK_RED("sidebar.team.dark_red"), 
    SIDEBAR_TEAM_DARK_PURPLE("sidebar.team.dark_purple"), 
    SIDEBAR_TEAM_GOLD("sidebar.team.gold"), 
    SIDEBAR_TEAM_GRAY("sidebar.team.gray"), 
    SIDEBAR_TEAM_DARK_GRAY("sidebar.team.dark_gray"), 
    SIDEBAR_TEAM_BLUE("sidebar.team.blue"), 
    SIDEBAR_TEAM_GREEN("sidebar.team.green"), 
    SIDEBAR_TEAM_AQUA("sidebar.team.aqua"), 
    SIDEBAR_TEAM_RED("sidebar.team.red"), 
    SIDEBAR_TEAM_LIGHT_PURPLE("sidebar.team.light_purple"), 
    SIDEBAR_TEAM_YELLOW("sidebar.team.yellow"), 
    SIDEBAR_TEAM_WHITE("sidebar.team.white");
    
    public static final Index<String, DisplaySlot> NAMES;
    private final String id;
    
    private DisplaySlot(final String id) {
        this.id = id;
    }
    
    public String getId() {
        return this.id;
    }
    
    @Override
    public String toString() {
        return this.id;
    }
    
    static {
        NAMES = Index.create(DisplaySlot.class, (Function<? super DisplaySlot, ? extends String>)DisplaySlot::getId);
    }
}
