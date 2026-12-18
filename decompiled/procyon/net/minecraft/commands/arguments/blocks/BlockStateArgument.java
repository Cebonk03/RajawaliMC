// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.blocks;

import java.util.Arrays;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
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

public class BlockStateArgument implements ArgumentType<BlockInput>
{
    private static final Collection<String> EXAMPLES;
    private final HolderLookup<Block> blocks;
    
    public BlockStateArgument(final CommandBuildContext buildContext) {
        this.blocks = (HolderLookup<Block>)buildContext.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BLOCK);
    }
    
    public static BlockStateArgument block(final CommandBuildContext buildContext) {
        return new BlockStateArgument(buildContext);
    }
    
    @Override
    public BlockInput parse(final StringReader reader) throws CommandSyntaxException {
        final BlockStateParser.BlockResult blockResult = BlockStateParser.parseForBlock(this.blocks, reader, true);
        return new BlockInput(blockResult.blockState(), blockResult.properties().keySet(), blockResult.nbt());
    }
    
    public static BlockInput getBlock(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, BlockInput.class);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return BlockStateParser.fillSuggestions(this.blocks, builder, false, true);
    }
    
    @Override
    public Collection<String> getExamples() {
        return BlockStateArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "foo{bar=baz}");
    }
}
