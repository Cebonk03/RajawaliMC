// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.util.context.ContextKeySet;
import com.google.common.collect.Maps;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.util.context.ContextMap;
import net.minecraft.server.level.ServerLevel;

public class LootParams
{
    private final ServerLevel level;
    private final ContextMap params;
    private final Map<Identifier, DynamicDrop> dynamicDrops;
    private final float luck;
    
    public LootParams(final ServerLevel level, final ContextMap params, final Map<Identifier, DynamicDrop> dynamicDrops, final float luck) {
        this.level = level;
        this.params = params;
        this.dynamicDrops = dynamicDrops;
        this.luck = luck;
    }
    
    public ServerLevel getLevel() {
        return this.level;
    }
    
    public ContextMap contextMap() {
        return this.params;
    }
    
    public void addDynamicDrops(final Identifier location, final Consumer<ItemStack> consumer) {
        final DynamicDrop dynamicDrop = this.dynamicDrops.get(location);
        if (dynamicDrop != null) {
            dynamicDrop.add(consumer);
        }
    }
    
    public float getLuck() {
        return this.luck;
    }
    
    public static class Builder
    {
        private final ServerLevel level;
        private final ContextMap.Builder params;
        private Map<Identifier, DynamicDrop> dynamicDrops;
        private float luck;
        
        public Builder(final ServerLevel level) {
            this.params = new ContextMap.Builder();
            this.level = level;
        }
        
        public ServerLevel getLevel() {
            return this.level;
        }
        
        public <T> Builder withParameter(final ContextKey<T> parameter, final T value) {
            this.params.withParameter(parameter, value);
            return this;
        }
        
        public <T> Builder withOptionalParameter(final ContextKey<T> parameter, final T value) {
            this.params.withOptionalParameter(parameter, value);
            return this;
        }
        
        public <T> T getParameter(final ContextKey<T> parameter) {
            return this.params.getParameter(parameter);
        }
        
        public <T> T getOptionalParameter(final ContextKey<T> parameter) {
            return this.params.getOptionalParameter(parameter);
        }
        
        public Builder withDynamicDrop(final Identifier name, final DynamicDrop dynamicDrop) {
            if (this.dynamicDrops == null) {
                this.dynamicDrops = (Map<Identifier, DynamicDrop>)Maps.newHashMap();
            }
            final DynamicDrop dynamicDrop2 = this.dynamicDrops.put(name, dynamicDrop);
            if (dynamicDrop2 != null) {
                throw new IllegalStateException("Duplicated dynamic drop '" + String.valueOf(this.dynamicDrops));
            }
            return this;
        }
        
        public Builder withLuck(final float luck) {
            this.luck = luck;
            return this;
        }
        
        public LootParams create(final ContextKeySet contextKeySet) {
            final ContextMap contextMap = this.params.create(contextKeySet);
            return new LootParams(this.level, contextMap, (this.dynamicDrops == null) ? Map.of() : this.dynamicDrops, this.luck);
        }
    }
    
    @FunctionalInterface
    public interface DynamicDrop
    {
        void add(final Consumer<ItemStack> p0);
    }
}
