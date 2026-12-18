// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import java.util.List;
import net.kyori.adventure.util.TriState;
import org.bukkit.block.BlockType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface Tool
{
    @Contract(value = "-> new", pure = true)
    default Builder tool() {
        return ItemComponentTypesBridge.bridge().tool();
    }
    
    default Rule rule(final RegistryKeySet<BlockType> blocks, final Float speed, final TriState correctForDrops) {
        return ItemComponentTypesBridge.bridge().rule(blocks, speed, correctForDrops);
    }
    
    @Contract(pure = true)
    float defaultMiningSpeed();
    
    @Contract(pure = true)
    int damagePerBlock();
    
    @Contract(pure = true)
    List<Rule> rules();
    
    @Contract(pure = true)
    boolean canDestroyBlocksInCreative();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<Tool>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder damagePerBlock(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder defaultMiningSpeed(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addRule(final Rule p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder canDestroyBlocksInCreative(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addRules(final Collection<Rule> p0);
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Rule
    {
        RegistryKeySet<BlockType> blocks();
        
        Float speed();
        
        TriState correctForDrops();
    }
}
