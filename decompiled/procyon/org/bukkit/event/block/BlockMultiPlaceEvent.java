// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import java.util.Collection;
import com.google.common.collect.ImmutableList;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockState;
import java.util.List;

public class BlockMultiPlaceEvent extends BlockPlaceEvent
{
    private final List<BlockState> states;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public BlockMultiPlaceEvent(@NotNull final List<BlockState> states, @NotNull final Block clicked, @NotNull final ItemStack itemInHand, @NotNull final Player thePlayer, final boolean canBuild) {
        this(states, clicked, itemInHand, thePlayer, canBuild, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public BlockMultiPlaceEvent(@NotNull final List<BlockState> states, @NotNull final Block clicked, @NotNull final ItemStack itemInHand, @NotNull final Player thePlayer, final boolean canBuild, @NotNull final EquipmentSlot hand) {
        super(states.get(0).getBlock(), states.get(0), clicked, itemInHand, thePlayer, canBuild, hand);
        this.states = (List<BlockState>)ImmutableList.copyOf((Collection<?>)states);
    }
    
    @NotNull
    public List<BlockState> getReplacedBlockStates() {
        return this.states;
    }
}
