// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands.data;

import com.mojang.brigadier.Message;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import java.util.Locale;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.Function;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import org.slf4j.Logger;

public class BlockDataAccessor implements DataAccessor
{
    private static final Logger LOGGER;
    static final SimpleCommandExceptionType ERROR_NOT_A_BLOCK_ENTITY;
    public static final Function<String, DataCommands.DataProvider> PROVIDER;
    private final BlockEntity entity;
    private final BlockPos pos;
    
    public BlockDataAccessor(final BlockEntity entity, final BlockPos pos) {
        this.entity = entity;
        this.pos = pos;
    }
    
    @Override
    public void setData(final CompoundTag other) {
        final BlockState blockState = this.entity.getLevel().getBlockState(this.pos);
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.entity.problemPath(), BlockDataAccessor.LOGGER)) {
            this.entity.loadWithComponents(TagValueInput.create(scopedCollector, this.entity.getLevel().registryAccess(), other));
            this.entity.setChanged();
            this.entity.getLevel().sendBlockUpdated(this.pos, blockState, blockState, 3);
        }
    }
    
    @Override
    public CompoundTag getData() {
        return this.entity.saveWithFullMetadata(this.entity.getLevel().registryAccess());
    }
    
    @Override
    public Component getModifiedSuccess() {
        return Component.translatable("commands.data.block.modified", this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }
    
    @Override
    public Component getPrintSuccess(final Tag tag) {
        return Component.translatable("commands.data.block.query", this.pos.getX(), this.pos.getY(), this.pos.getZ(), NbtUtils.toPrettyComponent(tag));
    }
    
    @Override
    public Component getPrintSuccess(final NbtPathArgument.NbtPath path, final double scale, final int value) {
        return Component.translatable("commands.data.block.get", path.asString(), this.pos.getX(), this.pos.getY(), this.pos.getZ(), String.format(Locale.ROOT, "%.2f", scale), value);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_NOT_A_BLOCK_ENTITY = new SimpleCommandExceptionType(Component.translatable("commands.data.block.invalid"));
        PROVIDER = (argumentName -> new DataCommands.DataProvider() {
            final /* synthetic */ String val$argumentName;
            
            @Override
            public DataAccessor access(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                final BlockPos loadedBlockPos = BlockPosArgument.getLoadedBlockPos(context, argumentName + "Pos");
                final BlockEntity blockEntity = context.getSource().getLevel().getBlockEntity(loadedBlockPos);
                if (blockEntity == null) {
                    throw BlockDataAccessor.ERROR_NOT_A_BLOCK_ENTITY.create();
                }
                return new BlockDataAccessor(blockEntity, loadedBlockPos);
            }
            
            @Override
            public ArgumentBuilder<CommandSourceStack, ?> wrap(final ArgumentBuilder<CommandSourceStack, ?> builder, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> action) {
                return (ArgumentBuilder<CommandSourceStack, ?>)builder.then(Commands.literal("block").then((ArgumentBuilder<CommandSourceStack, ?>)action.apply(Commands.argument(argumentName + "Pos", (ArgumentType<Object>)BlockPosArgument.blockPos()))));
            }
        });
    }
}
