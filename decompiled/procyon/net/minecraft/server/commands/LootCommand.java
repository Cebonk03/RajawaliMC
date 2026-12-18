// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.entity.player.Player;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.Iterator;
import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.List;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.world.item.ItemStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class LootCommand
{
    private static final DynamicCommandExceptionType ERROR_NO_HELD_ITEMS;
    private static final DynamicCommandExceptionType ERROR_NO_ENTITY_LOOT_TABLE;
    private static final DynamicCommandExceptionType ERROR_NO_BLOCK_LOOT_TABLE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register(addTargets(Commands.literal("loot").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)), (builder, dropConsumer) -> builder.then(Commands.literal("fish").then(Commands.argument("loot_table", (ArgumentType<Object>)ResourceOrIdArgument.lootTable(context)).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(commandContext -> dropFishingLoot(commandContext, ResourceOrIdArgument.getLootTable(commandContext, "loot_table"), BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), ItemStack.EMPTY, dropConsumer)).then(Commands.argument("tool", (ArgumentType<Object>)ItemArgument.item(context)).executes(commandContext -> dropFishingLoot(commandContext, ResourceOrIdArgument.getLootTable(commandContext, "loot_table"), BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), ItemArgument.getItem((CommandContext<Object>)commandContext, "tool").createItemStack(1, false), dropConsumer))).then(Commands.literal("mainhand").executes(context1 -> dropFishingLoot(context1, ResourceOrIdArgument.getLootTable(context1, "loot_table"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), getSourceHandItem(context1.getSource(), EquipmentSlot.MAINHAND), dropConsumer))).then(Commands.literal("offhand").executes(context1 -> dropFishingLoot(context1, ResourceOrIdArgument.getLootTable(context1, "loot_table"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), getSourceHandItem(context1.getSource(), EquipmentSlot.OFFHAND), dropConsumer)))))).then(Commands.literal("loot").then(Commands.argument("loot_table", (ArgumentType<Object>)ResourceOrIdArgument.lootTable(context)).executes(context1 -> dropChestLoot(context1, ResourceOrIdArgument.getLootTable(context1, "loot_table"), dropConsumer)))).then(Commands.literal("kill").then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.entity()).executes(context1 -> dropKillLoot(context1, EntityArgument.getEntity(context1, "target"), dropConsumer)))).then(Commands.literal("mine").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context1 -> dropBlockLoot(context1, BlockPosArgument.getLoadedBlockPos(context1, "pos"), ItemStack.EMPTY, dropConsumer)).then(Commands.argument("tool", (ArgumentType<Object>)ItemArgument.item(context)).executes(context1 -> dropBlockLoot(context1, BlockPosArgument.getLoadedBlockPos(context1, "pos"), ItemArgument.getItem((CommandContext<Object>)context1, "tool").createItemStack(1, false), dropConsumer))).then(Commands.literal("mainhand").executes(context1 -> dropBlockLoot(context1, BlockPosArgument.getLoadedBlockPos(context1, "pos"), getSourceHandItem(context1.getSource(), EquipmentSlot.MAINHAND), dropConsumer))).then(Commands.literal("offhand").executes(context1 -> dropBlockLoot(context1, BlockPosArgument.getLoadedBlockPos(context1, "pos"), getSourceHandItem(context1.getSource(), EquipmentSlot.OFFHAND), dropConsumer)))))));
    }
    
    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T addTargets(final T builder, final TailProvider tailProvider) {
        return ((ArgumentBuilder<CommandSourceStack, ArgumentBuilder<Object, ArgumentBuilder<Object, ArgumentBuilder<Object, T>>>>)builder).then(Commands.literal("replace").then(Commands.literal("entity").then(Commands.argument("entities", (ArgumentType<Object>)EntityArgument.entities()).then((ArgumentBuilder<CommandSourceStack, ?>)tailProvider.construct(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()), (context, items, callback) -> entityReplace(EntityArgument.getEntities(context, "entities"), SlotArgument.getSlot(context, "slot"), items.size(), items, callback)).then(tailProvider.construct(Commands.argument("count", (ArgumentType<Object>)IntegerArgumentType.integer(0)), (context, items, callback) -> entityReplace(EntityArgument.getEntities(context, "entities"), SlotArgument.getSlot(context, "slot"), IntegerArgumentType.getInteger(context, "count"), items, callback)))))).then(Commands.literal("block").then(Commands.argument("targetPos", (ArgumentType<Object>)BlockPosArgument.blockPos()).then((ArgumentBuilder<CommandSourceStack, ?>)tailProvider.construct(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()), (context, items, callback) -> blockReplace(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "targetPos"), SlotArgument.getSlot(context, "slot"), items.size(), items, callback)).then(tailProvider.construct(Commands.argument("count", (ArgumentType<Object>)IntegerArgumentType.integer(0)), (context, items, callback) -> blockReplace(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "targetPos"), IntegerArgumentType.getInteger(context, "slot"), IntegerArgumentType.getInteger(context, "count"), items, callback))))))).then(Commands.literal("insert").then(tailProvider.construct(Commands.argument("targetPos", (ArgumentType<Object>)BlockPosArgument.blockPos()), (context, items, callback) -> blockDistribute(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "targetPos"), items, callback)))).then(Commands.literal("give").then(tailProvider.construct(Commands.argument("players", (ArgumentType<Object>)EntityArgument.players()), (context, items, callback) -> playerGive(EntityArgument.getPlayers(context, "players"), items, callback)))).then(Commands.literal("spawn").then(tailProvider.construct(Commands.argument("targetPos", (ArgumentType<Object>)Vec3Argument.vec3()), (context, items, callback) -> dropInWorld(context.getSource(), Vec3Argument.getVec3(context, "targetPos"), items, callback))));
    }
    
    private static Container getContainer(final CommandSourceStack source, final BlockPos pos) throws CommandSyntaxException {
        final BlockEntity blockEntity = source.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof Container)) {
            throw ItemCommands.ERROR_TARGET_NOT_A_CONTAINER.create(pos.getX(), pos.getY(), pos.getZ());
        }
        return (Container)blockEntity;
    }
    
    private static int blockDistribute(final CommandSourceStack source, final BlockPos pos, final List<ItemStack> items, final Callback callback) throws CommandSyntaxException {
        final Container container = getContainer(source, pos);
        final List<ItemStack> list = (List<ItemStack>)Lists.newArrayListWithCapacity(items.size());
        for (final ItemStack itemStack : items) {
            if (distributeToContainer(container, itemStack.copy())) {
                container.setChanged();
                list.add(itemStack);
            }
        }
        callback.accept(list);
        return list.size();
    }
    
    private static boolean distributeToContainer(final Container container, final ItemStack item) {
        boolean flag = false;
        for (int i = 0; i < container.getContainerSize() && !item.isEmpty(); ++i) {
            final ItemStack item2 = container.getItem(i);
            if (container.canPlaceItem(i, item)) {
                if (item2.isEmpty()) {
                    container.setItem(i, item);
                    flag = true;
                    break;
                }
                if (canMergeItems(item2, item)) {
                    final int i2 = item.getMaxStackSize() - item2.getCount();
                    final int min = Math.min(item.getCount(), i2);
                    item.shrink(min);
                    item2.grow(min);
                    flag = true;
                }
            }
        }
        return flag;
    }
    
    private static int blockReplace(final CommandSourceStack source, final BlockPos pos, final int slot, final int numSlots, final List<ItemStack> items, final Callback callback) throws CommandSyntaxException {
        final Container container = getContainer(source, pos);
        final int containerSize = container.getContainerSize();
        if (slot >= 0 && slot < containerSize) {
            final List<ItemStack> list = (List<ItemStack>)Lists.newArrayListWithCapacity(items.size());
            for (int i = 0; i < numSlots; ++i) {
                final int i2 = slot + i;
                final ItemStack itemStack = (i < items.size()) ? items.get(i) : ItemStack.EMPTY;
                if (container.canPlaceItem(i2, itemStack)) {
                    container.setItem(i2, itemStack);
                    list.add(itemStack);
                }
            }
            callback.accept(list);
            return list.size();
        }
        throw ItemCommands.ERROR_TARGET_INAPPLICABLE_SLOT.create(slot);
    }
    
    private static boolean canMergeItems(final ItemStack first, final ItemStack second) {
        return first.getCount() <= first.getMaxStackSize() && ItemStack.isSameItemSameComponents(first, second);
    }
    
    private static int playerGive(final Collection<ServerPlayer> targets, final List<ItemStack> items, final Callback callback) throws CommandSyntaxException {
        final List<ItemStack> list = (List<ItemStack>)Lists.newArrayListWithCapacity(items.size());
        for (final ItemStack itemStack : items) {
            for (final ServerPlayer serverPlayer : targets) {
                if (serverPlayer.getInventory().add(itemStack.copy())) {
                    list.add(itemStack);
                }
            }
        }
        callback.accept(list);
        return list.size();
    }
    
    private static void setSlots(final Entity target, final List<ItemStack> items, final int startSlot, final int numSlots, final List<ItemStack> setItems) {
        for (int i = 0; i < numSlots; ++i) {
            final ItemStack itemStack = (i < items.size()) ? items.get(i) : ItemStack.EMPTY;
            final SlotAccess slot = target.getSlot(startSlot + i);
            if (slot != null && slot.set(itemStack.copy())) {
                setItems.add(itemStack);
            }
        }
    }
    
    private static int entityReplace(final Collection<? extends Entity> targets, final int startSlot, final int numSlots, final List<ItemStack> items, final Callback callback) throws CommandSyntaxException {
        final List<ItemStack> list = (List<ItemStack>)Lists.newArrayListWithCapacity(items.size());
        for (final Entity entity : targets) {
            if (entity instanceof final ServerPlayer serverPlayer) {
                setSlots(entity, items, startSlot, numSlots, list);
                serverPlayer.containerMenu.broadcastChanges();
            }
            else {
                setSlots(entity, items, startSlot, numSlots, list);
            }
        }
        callback.accept(list);
        return list.size();
    }
    
    private static int dropInWorld(final CommandSourceStack source, final Vec3 pos, final List<ItemStack> items, final Callback callback) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        items.forEach(itemStack -> {
            final ItemEntity itemEntity = new ItemEntity(level, pos.x, pos.y, pos.z, itemStack.copy());
            itemEntity.setDefaultPickUpDelay();
            level.addFreshEntity(itemEntity);
            return;
        });
        callback.accept(items);
        return items.size();
    }
    
    private static void callback(final CommandSourceStack source, final List<ItemStack> items) {
        if (items.size() == 1) {
            final ItemStack itemStack = items.get(0);
            source.sendSuccess(() -> Component.translatable("commands.drop.success.single", itemStack.getCount(), itemStack.getDisplayName()), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.drop.success.multiple", items.size()), false);
        }
    }
    
    private static void callback(final CommandSourceStack source, final List<ItemStack> items, final ResourceKey<LootTable> lootTable) {
        if (items.size() == 1) {
            final ItemStack itemStack = items.get(0);
            source.sendSuccess(() -> Component.translatable("commands.drop.success.single_with_table", itemStack.getCount(), itemStack.getDisplayName(), Component.translationArg(lootTable.identifier())), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.drop.success.multiple_with_table", items.size(), Component.translationArg(lootTable.identifier())), false);
        }
    }
    
    private static ItemStack getSourceHandItem(final CommandSourceStack source, final EquipmentSlot slot) throws CommandSyntaxException {
        final Entity entityOrException = source.getEntityOrException();
        if (entityOrException instanceof final LivingEntity livingEntity) {
            return livingEntity.getItemBySlot(slot);
        }
        throw LootCommand.ERROR_NO_HELD_ITEMS.create(entityOrException.getDisplayName());
    }
    
    private static int dropBlockLoot(final CommandContext<CommandSourceStack> context, final BlockPos pos, final ItemStack tool, final DropConsumer dropConsumer) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = context.getSource();
        final ServerLevel level = commandSourceStack.getLevel();
        final BlockState blockState = level.getBlockState(pos);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        final Optional<ResourceKey<LootTable>> lootTable = blockState.getBlock().getLootTable();
        if (lootTable.isEmpty()) {
            throw LootCommand.ERROR_NO_BLOCK_LOOT_TABLE.create(blockState.getBlock().getName());
        }
        final LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.BLOCK_STATE, blockState).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).withOptionalParameter(LootContextParams.THIS_ENTITY, commandSourceStack.getEntity()).withParameter(LootContextParams.TOOL, tool);
        final List<ItemStack> drops = blockState.getDrops(builder);
        return dropConsumer.accept(context, drops, items -> callback(commandSourceStack, items, lootTable.get()));
    }
    
    private static int dropKillLoot(final CommandContext<CommandSourceStack> context, final Entity entity, final DropConsumer dropConsumer) throws CommandSyntaxException {
        final Optional<ResourceKey<LootTable>> lootTable = entity.getLootTable();
        if (lootTable.isEmpty()) {
            throw LootCommand.ERROR_NO_ENTITY_LOOT_TABLE.create(entity.getDisplayName());
        }
        final CommandSourceStack commandSourceStack = context.getSource();
        final LootParams.Builder builder = new LootParams.Builder(commandSourceStack.getLevel());
        final Entity entity2 = commandSourceStack.getEntity();
        if (entity2 instanceof final Player player) {
            builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
        }
        builder.withParameter(LootContextParams.DAMAGE_SOURCE, entity.damageSources().magic());
        builder.withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, entity2);
        builder.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, entity2);
        builder.withParameter(LootContextParams.THIS_ENTITY, entity);
        builder.withParameter(LootContextParams.ORIGIN, commandSourceStack.getPosition());
        final LootParams lootParams = builder.create(LootContextParamSets.ENTITY);
        final LootTable lootTable2 = commandSourceStack.getServer().reloadableRegistries().getLootTable(lootTable.get());
        final List<ItemStack> randomItems = lootTable2.getRandomItems(lootParams);
        return dropConsumer.accept(context, randomItems, items -> callback(commandSourceStack, items, lootTable.get()));
    }
    
    private static int dropChestLoot(final CommandContext<CommandSourceStack> context, final Holder<LootTable> lootTable, final DropConsumer dropConsumer) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = context.getSource();
        final LootParams lootParams = new LootParams.Builder(commandSourceStack.getLevel()).withOptionalParameter(LootContextParams.THIS_ENTITY, commandSourceStack.getEntity()).withParameter(LootContextParams.ORIGIN, commandSourceStack.getPosition()).create(LootContextParamSets.CHEST);
        return drop(context, lootTable, lootParams, dropConsumer);
    }
    
    private static int dropFishingLoot(final CommandContext<CommandSourceStack> context, final Holder<LootTable> lootTable, final BlockPos pos, final ItemStack tool, final DropConsumer dropConsumer) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = context.getSource();
        final LootParams lootParams = new LootParams.Builder(commandSourceStack.getLevel()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, commandSourceStack.getEntity()).create(LootContextParamSets.FISHING);
        return drop(context, lootTable, lootParams, dropConsumer);
    }
    
    private static int drop(final CommandContext<CommandSourceStack> context, final Holder<LootTable> lootTable, final LootParams params, final DropConsumer dropConsumer) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = context.getSource();
        final List<ItemStack> randomItems = lootTable.value().getRandomItems(params);
        return dropConsumer.accept(context, randomItems, items -> callback(commandSourceStack, items));
    }
    
    static {
        ERROR_NO_HELD_ITEMS = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.drop.no_held_items", object));
        ERROR_NO_ENTITY_LOOT_TABLE = new DynamicCommandExceptionType(target -> Component.translatableEscape("commands.drop.no_loot_table.entity", target));
        ERROR_NO_BLOCK_LOOT_TABLE = new DynamicCommandExceptionType(target -> Component.translatableEscape("commands.drop.no_loot_table.block", target));
    }
    
    @FunctionalInterface
    interface TailProvider
    {
        ArgumentBuilder<CommandSourceStack, ?> construct(final ArgumentBuilder<CommandSourceStack, ?> p0, final DropConsumer p1);
    }
    
    @FunctionalInterface
    interface DropConsumer
    {
        int accept(final CommandContext<CommandSourceStack> p0, final List<ItemStack> p1, final Callback p2) throws CommandSyntaxException;
    }
    
    @FunctionalInterface
    interface Callback
    {
        void accept(final List<ItemStack> p0) throws CommandSyntaxException;
    }
}
