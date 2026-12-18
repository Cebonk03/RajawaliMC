// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world;

import com.mojang.serialization.DataResult;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.GameRule;
import org.bukkit.command.CommandSender;
import org.bukkit.World;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperWorldGameRuleChangeEvent extends WorldGameRuleChangeEvent
{
    public PaperWorldGameRuleChangeEvent(final World world, final CommandSender commandSender, final GameRule<?> gameRule, final String value) {
        super(world, commandSender, gameRule, value);
    }
    
    @Override
    public void setValue(final String value) {
        ((net.minecraft.world.level.gamerules.GameRule)((CraftGameRule)this.gameRule).getHandle()).deserialize(value).ifError(error -> {
            throw CraftGameRule.INVALID_VALUE.apply(value, error);
        });
        super.setValue(value);
    }
}
