// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village.poi;

import java.util.Collection;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Set;

record PoiType(Set<BlockState> matchingStates, int maxTickets, int validRange) {
    public static final Predicate<Holder<PoiType>> NONE;
    
    public PoiType {
        matchingStates = Set.copyOf((Collection<? extends BlockState>)matchingStates);
    }
    
    public boolean is(final BlockState state) {
        return this.matchingStates.contains(state);
    }
    
    static {
        NONE = (holder -> false);
    }
}
