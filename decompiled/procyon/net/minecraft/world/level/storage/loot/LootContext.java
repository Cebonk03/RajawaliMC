// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.MinecraftServer;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.RandomSource;

public class LootContext
{
    private final LootParams params;
    private final RandomSource random;
    private final HolderGetter.Provider lootDataResolver;
    private final Set<VisitedEntry<?>> visitedElements;
    
    LootContext(final LootParams params, final RandomSource random, final HolderGetter.Provider lootDataResolver) {
        this.visitedElements = (Set<VisitedEntry<?>>)Sets.newHashSet();
        this.params = params;
        this.random = random;
        this.lootDataResolver = lootDataResolver;
    }
    
    public boolean hasParameter(final ContextKey<?> parameter) {
        return this.params.contextMap().has(parameter);
    }
    
    public <T> T getParameter(final ContextKey<T> parameter) {
        return this.params.contextMap().getOrThrow(parameter);
    }
    
    public <T> T getOptionalParameter(final ContextKey<T> parameter) {
        return this.params.contextMap().getOptional(parameter);
    }
    
    public void addDynamicDrops(final Identifier name, final Consumer<ItemStack> consumer) {
        this.params.addDynamicDrops(name, consumer);
    }
    
    public boolean hasVisitedElement(final VisitedEntry<?> element) {
        return this.visitedElements.contains(element);
    }
    
    public boolean pushVisitedElement(final VisitedEntry<?> element) {
        return this.visitedElements.add(element);
    }
    
    public void popVisitedElement(final VisitedEntry<?> element) {
        this.visitedElements.remove(element);
    }
    
    public HolderGetter.Provider getResolver() {
        return this.lootDataResolver;
    }
    
    public RandomSource getRandom() {
        return this.random;
    }
    
    public float getLuck() {
        return this.params.getLuck();
    }
    
    public ServerLevel getLevel() {
        return this.params.getLevel();
    }
    
    public static VisitedEntry<LootTable> createVisitedEntry(final LootTable lootTable) {
        return new VisitedEntry<LootTable>(LootDataType.TABLE, lootTable);
    }
    
    public static VisitedEntry<LootItemCondition> createVisitedEntry(final LootItemCondition predicate) {
        return new VisitedEntry<LootItemCondition>(LootDataType.PREDICATE, predicate);
    }
    
    public static VisitedEntry<LootItemFunction> createVisitedEntry(final LootItemFunction modifier) {
        return new VisitedEntry<LootItemFunction>(LootDataType.MODIFIER, modifier);
    }
    
    public enum BlockEntityTarget implements StringRepresentable, LootContextArg.SimpleGetter<BlockEntity>
    {
        BLOCK_ENTITY("block_entity", (ContextKey<? extends BlockEntity>)LootContextParams.BLOCK_ENTITY);
        
        private final String name;
        private final ContextKey<? extends BlockEntity> param;
        
        private BlockEntityTarget(final String name, final ContextKey<? extends BlockEntity> param) {
            this.name = name;
            this.param = param;
        }
        
        @Override
        public ContextKey<? extends BlockEntity> contextParam() {
            return this.param;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
    
    public static class Builder
    {
        private final LootParams params;
        private RandomSource random;
        
        public Builder(final LootParams params) {
            this.params = params;
        }
        
        public Builder withOptionalRandomSeed(final long seed) {
            if (seed != 0L) {
                this.random = RandomSource.create(seed);
            }
            return this;
        }
        
        public Builder withOptionalRandomSource(final RandomSource random) {
            this.random = random;
            return this;
        }
        
        public ServerLevel getLevel() {
            return this.params.getLevel();
        }
        
        public LootContext create(final Optional<Identifier> sequence) {
            final ServerLevel level = this.getLevel();
            final MinecraftServer server = level.getServer();
            final Optional<RandomSource> or = Optional.ofNullable(this.random).or(() -> {
                Objects.requireNonNull(level);
                return sequence.map(level::getRandomSequence);
            });
            final ServerLevel obj = level;
            Objects.requireNonNull(obj);
            final RandomSource randomSource = or.orElseGet(obj::getRandom);
            return new LootContext(this.params, randomSource, server.reloadableRegistries().lookup());
        }
    }
    
    public enum EntityTarget implements StringRepresentable, LootContextArg.SimpleGetter<Entity>
    {
        THIS("this", (ContextKey<? extends Entity>)LootContextParams.THIS_ENTITY), 
        ATTACKER("attacker", (ContextKey<? extends Entity>)LootContextParams.ATTACKING_ENTITY), 
        DIRECT_ATTACKER("direct_attacker", (ContextKey<? extends Entity>)LootContextParams.DIRECT_ATTACKING_ENTITY), 
        ATTACKING_PLAYER("attacking_player", (ContextKey<? extends Entity>)LootContextParams.LAST_DAMAGE_PLAYER), 
        TARGET_ENTITY("target_entity", (ContextKey<? extends Entity>)LootContextParams.TARGET_ENTITY), 
        INTERACTING_ENTITY("interacting_entity", (ContextKey<? extends Entity>)LootContextParams.INTERACTING_ENTITY);
        
        public static final EnumCodec<EntityTarget> CODEC;
        private final String name;
        private final ContextKey<? extends Entity> param;
        
        private EntityTarget(final String name, final ContextKey<? extends Entity> param) {
            this.name = name;
            this.param = param;
        }
        
        @Override
        public ContextKey<? extends Entity> contextParam() {
            return this.param;
        }
        
        public static EntityTarget getByName(final String name) {
            final EntityTarget entityTarget = EntityTarget.CODEC.byName(name);
            if (entityTarget != null) {
                return entityTarget;
            }
            throw new IllegalArgumentException("Invalid entity target " + name);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(EntityTarget::values);
        }
    }
    
    public enum ItemStackTarget implements StringRepresentable, LootContextArg.SimpleGetter<ItemStack>
    {
        TOOL("tool", (ContextKey<? extends ItemStack>)LootContextParams.TOOL);
        
        private final String name;
        private final ContextKey<? extends ItemStack> param;
        
        private ItemStackTarget(final String name, final ContextKey<? extends ItemStack> param) {
            this.name = name;
            this.param = param;
        }
        
        @Override
        public ContextKey<? extends ItemStack> contextParam() {
            return this.param;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
    
    record VisitedEntry<T>(LootDataType<T> type, T value) {}
}
