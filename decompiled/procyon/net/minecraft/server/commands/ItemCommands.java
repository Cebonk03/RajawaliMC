// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.entity.SlotProvider;
import java.util.List;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.SlotAccess;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.Maps;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.SlotArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;

public class ItemCommands
{
    static final Dynamic3CommandExceptionType ERROR_TARGET_NOT_A_CONTAINER;
    static final Dynamic3CommandExceptionType ERROR_SOURCE_NOT_A_CONTAINER;
    static final DynamicCommandExceptionType ERROR_TARGET_INAPPLICABLE_SLOT;
    private static final DynamicCommandExceptionType ERROR_SOURCE_INAPPLICABLE_SLOT;
    private static final DynamicCommandExceptionType ERROR_TARGET_NO_CHANGES;
    private static final Dynamic2CommandExceptionType ERROR_TARGET_NO_CHANGES_KNOWN_ITEM;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("item").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("replace").then(Commands.literal("block").then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()).then(Commands.literal("with").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("item", (ArgumentType<Object>)ItemArgument.item(context)).executes(context1 -> setBlockItem(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"), ItemArgument.getItem((CommandContext<Object>)context1, "item").createItemStack(1, false))).then(Commands.argument("count", (ArgumentType<Object>)IntegerArgumentType.integer(1, 99)).executes(context1 -> setBlockItem(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"), ItemArgument.getItem((CommandContext<Object>)context1, "item").createItemStack(IntegerArgumentType.getInteger(context1, "count"), true)))))).then(Commands.literal("from").then(Commands.literal("block").then(Commands.argument("source", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("sourceSlot", (ArgumentType<Object>)SlotArgument.slot()).executes(context1 -> blockToBlock(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"))).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> blockToBlock(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier"))))))).then(Commands.literal("entity").then(Commands.argument("source", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.argument("sourceSlot", (ArgumentType<Object>)SlotArgument.slot()).executes(context1 -> entityToBlock(context1.getSource(), EntityArgument.getEntity(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"))).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> entityToBlock(context1.getSource(), EntityArgument.getEntity(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier"))))))))))).then(Commands.literal("entity").then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).then(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()).then(Commands.literal("with").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("item", (ArgumentType<Object>)ItemArgument.item(context)).executes(context1 -> setEntityItem(context1.getSource(), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"), ItemArgument.getItem((CommandContext<Object>)context1, "item").createItemStack(1, false))).then(Commands.argument("count", (ArgumentType<Object>)IntegerArgumentType.integer(1, 99)).executes(context1 -> setEntityItem(context1.getSource(), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"), ItemArgument.getItem((CommandContext<Object>)context1, "item").createItemStack(IntegerArgumentType.getInteger(context1, "count"), true)))))).then(Commands.literal("from").then(Commands.literal("block").then(Commands.argument("source", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("sourceSlot", (ArgumentType<Object>)SlotArgument.slot()).executes(context1 -> blockToEntities(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"))).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> blockToEntities(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier"))))))).then(Commands.literal("entity").then(Commands.argument("source", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.argument("sourceSlot", (ArgumentType<Object>)SlotArgument.slot()).executes(context1 -> entityToEntities(context1.getSource(), EntityArgument.getEntity(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"))).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> entityToEntities(context1.getSource(), EntityArgument.getEntity(context1, "source"), SlotArgument.getSlot(context1, "sourceSlot"), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier")))))))))))).then(Commands.literal("modify").then(Commands.literal("block").then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> modifyBlockItem(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "pos"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier"))))))).then(Commands.literal("entity").then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).then(Commands.argument("slot", (ArgumentType<Object>)SlotArgument.slot()).then(Commands.argument("modifier", (ArgumentType<Object>)ResourceOrIdArgument.lootModifier(context)).executes(context1 -> modifyEntityItem(context1.getSource(), EntityArgument.getEntities(context1, "targets"), SlotArgument.getSlot(context1, "slot"), ResourceOrIdArgument.getLootModifier(context1, "modifier")))))))));
    }
    
    private static int modifyBlockItem(final CommandSourceStack source, final BlockPos pos, final int slot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        final Container container = getContainer(source, pos, ItemCommands.ERROR_TARGET_NOT_A_CONTAINER);
        if (slot >= 0 && slot < container.getContainerSize()) {
            final ItemStack itemStack = applyModifier(source, modifier, container.getItem(slot));
            container.setItem(slot, itemStack);
            source.sendSuccess(() -> Component.translatable("commands.item.block.set.success", pos.getX(), pos.getY(), pos.getZ(), itemStack.getDisplayName()), true);
            return 1;
        }
        throw ItemCommands.ERROR_TARGET_INAPPLICABLE_SLOT.create(slot);
    }
    
    private static int modifyEntityItem(final CommandSourceStack source, final Collection<? extends Entity> targets, final int sourceSlot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        final Map<Entity, ItemStack> map = (Map<Entity, ItemStack>)Maps.newHashMapWithExpectedSize(targets.size());
        for (final Entity entity : targets) {
            final SlotAccess slot = entity.getSlot(sourceSlot);
            if (slot != null) {
                final ItemStack itemStack = applyModifier(source, modifier, slot.get().copy());
                if (!slot.set(itemStack)) {
                    continue;
                }
                map.put(entity, itemStack);
                if (!(entity instanceof ServerPlayer)) {
                    continue;
                }
                final ServerPlayer serverPlayer = (ServerPlayer)entity;
                serverPlayer.containerMenu.broadcastChanges();
            }
        }
        if (map.isEmpty()) {
            throw ItemCommands.ERROR_TARGET_NO_CHANGES.create(sourceSlot);
        }
        if (map.size() == 1) {
            final Map.Entry<Entity, ItemStack> entry = map.entrySet().iterator().next();
            source.sendSuccess(() -> Component.translatable("commands.item.entity.set.success.single", entry.getKey().getDisplayName(), entry.getValue().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.item.entity.set.success.multiple", map.size()), true);
        }
        return map.size();
    }
    
    private static int setBlockItem(final CommandSourceStack source, final BlockPos pos, final int slot, final ItemStack item) throws CommandSyntaxException {
        final Container container = getContainer(source, pos, ItemCommands.ERROR_TARGET_NOT_A_CONTAINER);
        if (slot >= 0 && slot < container.getContainerSize()) {
            container.setItem(slot, item);
            source.sendSuccess(() -> Component.translatable("commands.item.block.set.success", pos.getX(), pos.getY(), pos.getZ(), item.getDisplayName()), true);
            return 1;
        }
        throw ItemCommands.ERROR_TARGET_INAPPLICABLE_SLOT.create(slot);
    }
    
    static Container getContainer(final CommandSourceStack source, final BlockPos pos, final Dynamic3CommandExceptionType exception) throws CommandSyntaxException {
        final BlockEntity blockEntity = source.getLevel().getBlockEntity(pos);
        if (blockEntity instanceof final Container container) {
            return container;
        }
        throw exception.create(pos.getX(), pos.getY(), pos.getZ());
    }
    
    private static int setEntityItem(final CommandSourceStack source, final Collection<? extends Entity> targets, final int slot, final ItemStack item) throws CommandSyntaxException {
        final List<Entity> list = (List<Entity>)Lists.newArrayListWithCapacity(targets.size());
        for (final Entity entity : targets) {
            final SlotAccess slot2 = entity.getSlot(slot);
            if (slot2 != null && slot2.set(item.copy())) {
                list.add(entity);
                if (!(entity instanceof ServerPlayer)) {
                    continue;
                }
                final ServerPlayer serverPlayer = (ServerPlayer)entity;
                serverPlayer.containerMenu.broadcastChanges();
            }
        }
        if (list.isEmpty()) {
            throw ItemCommands.ERROR_TARGET_NO_CHANGES_KNOWN_ITEM.create(item.getDisplayName(), slot);
        }
        if (list.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.item.entity.set.success.single", list.getFirst().getDisplayName(), item.getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.item.entity.set.success.multiple", list.size(), item.getDisplayName()), true);
        }
        return list.size();
    }
    
    private static int blockToEntities(final CommandSourceStack source, final BlockPos pos, final int sourceSlot, final Collection<? extends Entity> targets, final int slot) throws CommandSyntaxException {
        return setEntityItem(source, targets, slot, getBlockItem(source, pos, sourceSlot));
    }
    
    private static int blockToEntities(final CommandSourceStack source, final BlockPos pos, final int sourceSlot, final Collection<? extends Entity> targets, final int slot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        return setEntityItem(source, targets, slot, applyModifier(source, modifier, getBlockItem(source, pos, sourceSlot)));
    }
    
    private static int blockToBlock(final CommandSourceStack source, final BlockPos sourcePos, final int sourceSlot, final BlockPos pos, final int slot) throws CommandSyntaxException {
        return setBlockItem(source, pos, slot, getBlockItem(source, sourcePos, sourceSlot));
    }
    
    private static int blockToBlock(final CommandSourceStack source, final BlockPos sourcePos, final int sourceSlot, final BlockPos pos, final int slot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        return setBlockItem(source, pos, slot, applyModifier(source, modifier, getBlockItem(source, sourcePos, sourceSlot)));
    }
    
    private static int entityToBlock(final CommandSourceStack source, final Entity sourceEntity, final int sourceSlot, final BlockPos pos, final int slot) throws CommandSyntaxException {
        return setBlockItem(source, pos, slot, getItemInSlot(sourceEntity, sourceSlot));
    }
    
    private static int entityToBlock(final CommandSourceStack source, final Entity sourceEntity, final int sourceSlot, final BlockPos pos, final int slot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        return setBlockItem(source, pos, slot, applyModifier(source, modifier, getItemInSlot(sourceEntity, sourceSlot)));
    }
    
    private static int entityToEntities(final CommandSourceStack source, final Entity sourceEntity, final int sourceSlot, final Collection<? extends Entity> targets, final int slot) throws CommandSyntaxException {
        return setEntityItem(source, targets, slot, getItemInSlot(sourceEntity, sourceSlot));
    }
    
    private static int entityToEntities(final CommandSourceStack source, final Entity sourceEntity, final int sourceSlot, final Collection<? extends Entity> targets, final int slot, final Holder<LootItemFunction> modifier) throws CommandSyntaxException {
        return setEntityItem(source, targets, slot, applyModifier(source, modifier, getItemInSlot(sourceEntity, sourceSlot)));
    }
    
    private static ItemStack applyModifier(final CommandSourceStack source, final Holder<LootItemFunction> modifier, final ItemStack stack) {
        final ServerLevel level = source.getLevel();
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, source.getPosition()).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(LootContextParamSets.COMMAND);
        final LootContext lootContext = new LootContext.Builder(lootParams).create(Optional.empty());
        lootContext.pushVisitedElement(LootContext.createVisitedEntry(modifier.value()));
        final ItemStack itemStack = modifier.value().apply(stack, lootContext);
        itemStack.limitSize(itemStack.getMaxStackSize());
        return itemStack;
    }
    
    private static ItemStack getItemInSlot(final SlotProvider slotProvider, final int slotIndex) throws CommandSyntaxException {
        final SlotAccess slot = slotProvider.getSlot(slotIndex);
        if (slot == null) {
            throw ItemCommands.ERROR_SOURCE_INAPPLICABLE_SLOT.create(slotIndex);
        }
        return slot.get().copy();
    }
    
    private static ItemStack getBlockItem(final CommandSourceStack source, final BlockPos pos, final int slot) throws CommandSyntaxException {
        final Container container = getContainer(source, pos, ItemCommands.ERROR_SOURCE_NOT_A_CONTAINER);
        return getItemInSlot(container, slot);
    }
    
    static {
        ERROR_TARGET_NOT_A_CONTAINER = new Dynamic3CommandExceptionType((x, y, z) -> Component.translatableEscape("commands.item.target.not_a_container", x, y, z));
        ERROR_SOURCE_NOT_A_CONTAINER = new Dynamic3CommandExceptionType((x, y, z) -> Component.translatableEscape("commands.item.source.not_a_container", x, y, z));
        ERROR_TARGET_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(invalidSlot -> Component.translatableEscape("commands.item.target.no_such_slot", invalidSlot));
        ERROR_SOURCE_INAPPLICABLE_SLOT = new DynamicCommandExceptionType(invalidSlot -> Component.translatableEscape("commands.item.source.no_such_slot", invalidSlot));
        ERROR_TARGET_NO_CHANGES = new DynamicCommandExceptionType(slot -> Component.translatableEscape("commands.item.target.no_changes", slot));
        ERROR_TARGET_NO_CHANGES_KNOWN_ITEM = new Dynamic2CommandExceptionType((stackName, slot) -> Component.translatableEscape("commands.item.target.no_changed.known_item", stackName, slot));
    }
}
