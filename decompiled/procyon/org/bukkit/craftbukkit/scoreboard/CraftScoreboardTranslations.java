// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

import org.bukkit.scoreboard.RenderType;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.world.scores.DisplaySlot;

public final class CraftScoreboardTranslations
{
    private CraftScoreboardTranslations() {
    }
    
    public static org.bukkit.scoreboard.DisplaySlot toBukkitSlot(final DisplaySlot minecraft) {
        return org.bukkit.scoreboard.DisplaySlot.NAMES.value(minecraft.getSerializedName());
    }
    
    public static DisplaySlot fromBukkitSlot(final org.bukkit.scoreboard.DisplaySlot slot) {
        return DisplaySlot.CODEC.byName(slot.getId());
    }
    
    static RenderType toBukkitRender(final ObjectiveCriteria.RenderType display) {
        return RenderType.valueOf(display.name());
    }
    
    static ObjectiveCriteria.RenderType fromBukkitRender(final RenderType render) {
        return ObjectiveCriteria.RenderType.valueOf(render.name());
    }
}
