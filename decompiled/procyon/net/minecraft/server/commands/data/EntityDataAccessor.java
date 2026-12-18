// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands.data;

import com.mojang.brigadier.Message;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import java.util.Locale;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.advancements.criterion.NbtPredicate;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import java.util.function.Function;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import org.slf4j.Logger;

public class EntityDataAccessor implements DataAccessor
{
    private static final Logger LOGGER;
    private static final SimpleCommandExceptionType ERROR_NO_PLAYERS;
    public static final Function<String, DataCommands.DataProvider> PROVIDER;
    private final Entity entity;
    
    public EntityDataAccessor(final Entity entity) {
        this.entity = entity;
    }
    
    @Override
    public void setData(final CompoundTag other) throws CommandSyntaxException {
        if (this.entity instanceof Player) {
            throw EntityDataAccessor.ERROR_NO_PLAYERS.create();
        }
        final UUID uuid = this.entity.getUUID();
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.entity.problemPath(), EntityDataAccessor.LOGGER)) {
            this.entity.load(TagValueInput.create(scopedCollector, this.entity.registryAccess(), other));
            this.entity.setUUID(uuid);
        }
    }
    
    @Override
    public CompoundTag getData() {
        return NbtPredicate.getEntityTagToCompare(this.entity);
    }
    
    @Override
    public Component getModifiedSuccess() {
        return Component.translatable("commands.data.entity.modified", this.entity.getDisplayName());
    }
    
    @Override
    public Component getPrintSuccess(final Tag tag) {
        return Component.translatable("commands.data.entity.query", this.entity.getDisplayName(), NbtUtils.toPrettyComponent(tag));
    }
    
    @Override
    public Component getPrintSuccess(final NbtPathArgument.NbtPath path, final double scale, final int value) {
        return Component.translatable("commands.data.entity.get", path.asString(), this.entity.getDisplayName(), String.format(Locale.ROOT, "%.2f", scale), value);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_NO_PLAYERS = new SimpleCommandExceptionType(Component.translatable("commands.data.entity.invalid"));
        PROVIDER = (argumentName -> new DataCommands.DataProvider() {
            final /* synthetic */ String val$argumentName;
            
            @Override
            public DataAccessor access(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                return new EntityDataAccessor(EntityArgument.getEntity(context, argumentName));
            }
            
            @Override
            public ArgumentBuilder<CommandSourceStack, ?> wrap(final ArgumentBuilder<CommandSourceStack, ?> builder, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> action) {
                return (ArgumentBuilder<CommandSourceStack, ?>)builder.then(Commands.literal("entity").then((ArgumentBuilder<CommandSourceStack, ?>)action.apply(Commands.argument(argumentName, (ArgumentType<Object>)EntityArgument.entity()))));
            }
        });
    }
}
