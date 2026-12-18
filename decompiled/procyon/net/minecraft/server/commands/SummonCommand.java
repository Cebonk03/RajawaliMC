// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.Mob;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.synchronization.SuggestionProviders;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class SummonCommand
{
    private static final SimpleCommandExceptionType ERROR_FAILED;
    private static final SimpleCommandExceptionType ERROR_FAILED_PEACEFUL;
    private static final SimpleCommandExceptionType ERROR_DUPLICATE_UUID;
    private static final SimpleCommandExceptionType INVALID_POSITION;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("summon").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("entity", (ArgumentType<Object>)ResourceArgument.resource(context, (ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE)).suggests(SuggestionProviders.cast(SuggestionProviders.SUMMONABLE_ENTITIES)).executes(commandContext -> spawnEntity(commandContext.getSource(), ResourceArgument.getSummonableEntityType(commandContext, "entity"), commandContext.getSource().getPosition(), new CompoundTag(), true)).then(Commands.argument("pos", (ArgumentType<Object>)Vec3Argument.vec3()).executes(context1 -> spawnEntity(context1.getSource(), ResourceArgument.getSummonableEntityType(context1, "entity"), Vec3Argument.getVec3(context1, "pos"), new CompoundTag(), true)).then(Commands.argument("nbt", (ArgumentType<Object>)CompoundTagArgument.compoundTag()).executes(context1 -> spawnEntity(context1.getSource(), ResourceArgument.getSummonableEntityType(context1, "entity"), Vec3Argument.getVec3(context1, "pos"), CompoundTagArgument.getCompoundTag((CommandContext<Object>)context1, "nbt"), false))))));
    }
    
    public static Entity createEntity(final CommandSourceStack source, final Holder.Reference<EntityType<?>> type, final Vec3 pos, final CompoundTag tag, final boolean randomizeProperties) throws CommandSyntaxException {
        final BlockPos blockPos = BlockPos.containing(pos);
        if (!Level.isInSpawnableBounds(blockPos)) {
            throw SummonCommand.INVALID_POSITION.create();
        }
        if (source.getLevel().getDifficulty() == Difficulty.PEACEFUL && !type.value().isAllowedInPeaceful(tag)) {
            throw SummonCommand.ERROR_FAILED_PEACEFUL.create();
        }
        final CompoundTag compoundTag = tag.copy();
        compoundTag.putString("id", type.key().identifier().toString());
        final ServerLevel level = source.getLevel();
        final Entity entity = EntityType.loadEntityRecursive(compoundTag, level, EntitySpawnReason.COMMAND, entity1 -> {
            entity1.snapTo(pos.x, pos.y, pos.z, entity1.getYRot(), entity1.getXRot());
            entity1.spawnReason = CreatureSpawnEvent.SpawnReason.COMMAND;
            return entity1;
        });
        if (entity == null) {
            throw SummonCommand.ERROR_FAILED.create();
        }
        if (randomizeProperties && entity instanceof Mob) {
            final Mob mob = (Mob)entity;
            mob.finalizeSpawn(source.getLevel(), source.getLevel().getCurrentDifficultyAt(entity.blockPosition()), EntitySpawnReason.COMMAND, null);
        }
        if (!level.tryAddFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.COMMAND)) {
            throw SummonCommand.ERROR_DUPLICATE_UUID.create();
        }
        return entity;
    }
    
    private static int spawnEntity(final CommandSourceStack source, final Holder.Reference<EntityType<?>> type, final Vec3 pos, final CompoundTag tag, final boolean randomizeProperties) throws CommandSyntaxException {
        final Entity entity = createEntity(source, type, pos, tag, randomizeProperties);
        source.sendSuccess(() -> Component.translatable("commands.summon.success", entity.getDisplayName()), true);
        return 1;
    }
    
    static {
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed"));
        ERROR_FAILED_PEACEFUL = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed.peaceful"));
        ERROR_DUPLICATE_UUID = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed.uuid"));
        INVALID_POSITION = new SimpleCommandExceptionType(Component.translatable("commands.summon.invalidPosition"));
    }
}
