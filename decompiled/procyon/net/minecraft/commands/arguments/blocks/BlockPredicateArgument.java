// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.blocks;

import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Arrays;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderLookup;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class BlockPredicateArgument implements ArgumentType<Result>
{
    private static final Collection<String> EXAMPLES;
    private final HolderLookup<Block> blocks;
    
    public BlockPredicateArgument(final CommandBuildContext context) {
        this.blocks = (HolderLookup<Block>)context.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BLOCK);
    }
    
    public static BlockPredicateArgument blockPredicate(final CommandBuildContext context) {
        return new BlockPredicateArgument(context);
    }
    
    @Override
    public Result parse(final StringReader reader) throws CommandSyntaxException {
        return parse(this.blocks, reader);
    }
    
    public static Result parse(final HolderLookup<Block> lookup, final StringReader reader) throws CommandSyntaxException {
        return BlockStateParser.parseForTesting(lookup, reader, true).map(blockResult -> new BlockPredicate(blockResult.blockState(), blockResult.properties().keySet(), blockResult.nbt()), tagResult -> new TagPredicate(tagResult.tag(), tagResult.vagueProperties(), tagResult.nbt()));
    }
    
    public static Predicate<BlockInWorld> getBlockPredicate(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, Result.class);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return BlockStateParser.fillSuggestions(this.blocks, builder, true, true);
    }
    
    @Override
    public Collection<String> getExamples() {
        return BlockPredicateArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "#stone", "#stone[foo=bar]{baz=nbt}");
    }
    
    static class BlockPredicate implements Result
    {
        private final BlockState state;
        private final Set<Property<?>> properties;
        private final CompoundTag nbt;
        
        public BlockPredicate(final BlockState state, final Set<Property<?>> properties, final CompoundTag nbt) {
            this.state = state;
            this.properties = properties;
            this.nbt = nbt;
        }
        
        @Override
        public boolean test(final BlockInWorld block) {
            final BlockState state = block.getState();
            if (!state.is(this.state.getBlock())) {
                return false;
            }
            for (final Property<?> property : this.properties) {
                if (state.getValue(property) != this.state.getValue(property)) {
                    return false;
                }
            }
            if (this.nbt == null) {
                return true;
            }
            final BlockEntity entity = block.getEntity();
            return entity != null && NbtUtils.compareNbt(this.nbt, entity.saveWithFullMetadata(block.getLevel().registryAccess()), true);
        }
        
        @Override
        public boolean requiresNbt() {
            return this.nbt != null;
        }
    }
    
    static class TagPredicate implements Result
    {
        private final HolderSet<Block> tag;
        private final CompoundTag nbt;
        private final Map<String, String> vagueProperties;
        
        TagPredicate(final HolderSet<Block> tag, final Map<String, String> vagueProperties, final CompoundTag nbt) {
            this.tag = tag;
            this.vagueProperties = vagueProperties;
            this.nbt = nbt;
        }
        
        @Override
        public boolean test(final BlockInWorld block) {
            final BlockState state = block.getState();
            if (!state.is(this.tag)) {
                return false;
            }
            for (final Map.Entry<String, String> entry : this.vagueProperties.entrySet()) {
                final Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());
                if (property == null) {
                    return false;
                }
                final Comparable<?> comparable = (Comparable<?>)property.getValue(entry.getValue()).orElse(null);
                if (comparable == null) {
                    return false;
                }
                if (state.getValue(property) != comparable) {
                    return false;
                }
            }
            if (this.nbt == null) {
                return true;
            }
            final BlockEntity entity = block.getEntity();
            return entity != null && NbtUtils.compareNbt(this.nbt, entity.saveWithFullMetadata(block.getLevel().registryAccess()), true);
        }
        
        @Override
        public boolean requiresNbt() {
            return this.nbt != null;
        }
    }
    
    public interface Result extends Predicate<BlockInWorld>
    {
        boolean requiresNbt();
    }
}
