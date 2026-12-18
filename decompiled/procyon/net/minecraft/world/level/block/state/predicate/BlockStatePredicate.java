// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.predicate;

import java.util.Iterator;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;

public class BlockStatePredicate implements Predicate<BlockState>
{
    public static final Predicate<BlockState> ANY;
    private final StateDefinition<Block, BlockState> definition;
    private final Map<Property<?>, Predicate<Object>> properties;
    
    private BlockStatePredicate(final StateDefinition<Block, BlockState> definition) {
        this.properties = (Map<Property<?>, Predicate<Object>>)Maps.newHashMap();
        this.definition = definition;
    }
    
    public static BlockStatePredicate forBlock(final Block block) {
        return new BlockStatePredicate(block.getStateDefinition());
    }
    
    @Override
    public boolean test(final BlockState state) {
        if (state == null || !state.getBlock().equals(this.definition.getOwner())) {
            return false;
        }
        if (this.properties.isEmpty()) {
            return true;
        }
        for (final Map.Entry<Property<?>, Predicate<Object>> entry : this.properties.entrySet()) {
            if (!this.applies(state, entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }
    
    protected <T extends Comparable<T>> boolean applies(final BlockState state, final Property<T> property, final Predicate<Object> valuePredicate) {
        final T value = state.getValue(property);
        return valuePredicate.test(value);
    }
    
    public <V extends Comparable<V>> BlockStatePredicate where(final Property<V> property, final Predicate<Object> valuePredicate) {
        if (!this.definition.getProperties().contains(property)) {
            throw new IllegalArgumentException(String.valueOf(this.definition) + " cannot support property " + String.valueOf(property));
        }
        this.properties.put(property, valuePredicate);
        return this;
    }
    
    static {
        ANY = (state -> true);
    }
}
