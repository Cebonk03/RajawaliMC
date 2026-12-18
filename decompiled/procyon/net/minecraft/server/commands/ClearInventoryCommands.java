// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class ClearInventoryCommands
{
    private static final DynamicCommandExceptionType ERROR_SINGLE;
    private static final DynamicCommandExceptionType ERROR_MULTIPLE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("clear").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(commandContext -> clearUnlimited(commandContext.getSource(), Collections.singleton(commandContext.getSource().getPlayerOrException()), itemStack -> 1)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(commandContext -> clearUnlimited(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), itemStack -> 1)).then(Commands.argument("item", (ArgumentType<Object>)ItemPredicateArgument.itemPredicate(context)).executes(context1 -> clearUnlimited(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ItemPredicateArgument.getItemPredicate(context1, "item"))).then(Commands.argument("maxCount", (ArgumentType<Object>)IntegerArgumentType.integer(0)).executes(context1 -> clearInventory(context1.getSource(), EntityArgument.getPlayers(context1, "targets"), ItemPredicateArgument.getItemPredicate(context1, "item"), IntegerArgumentType.getInteger(context1, "maxCount")))))));
    }
    
    private static int clearUnlimited(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Predicate<ItemStack> filter) throws CommandSyntaxException {
        return clearInventory(source, targets, filter, -1);
    }
    
    private static int clearInventory(final CommandSourceStack source, final Collection<ServerPlayer> targetPlayers, final Predicate<ItemStack> itemPredicate, final int maxCount) throws CommandSyntaxException {
        int i = 0;
        for (final ServerPlayer serverPlayer : targetPlayers) {
            i += serverPlayer.getInventory().clearOrCountMatchingItems(itemPredicate, maxCount, serverPlayer.inventoryMenu.getCraftSlots());
            serverPlayer.containerMenu.broadcastChanges();
            serverPlayer.inventoryMenu.slotsChanged(serverPlayer.getInventory());
        }
        if (i != 0) {
            final int i2 = i;
            if (maxCount == 0) {
                if (targetPlayers.size() == 1) {
                    source.sendSuccess(() -> Component.translatable("commands.clear.test.single", i1, targetPlayers.iterator().next().getDisplayName()), true);
                }
                else {
                    source.sendSuccess(() -> Component.translatable("commands.clear.test.multiple", i1, targetPlayers.size()), true);
                }
            }
            else if (targetPlayers.size() == 1) {
                source.sendSuccess(() -> Component.translatable("commands.clear.success.single", i1, targetPlayers.iterator().next().getDisplayName()), true);
            }
            else {
                source.sendSuccess(() -> Component.translatable("commands.clear.success.multiple", i1, targetPlayers.size()), true);
            }
            return i;
        }
        if (targetPlayers.size() == 1) {
            throw ClearInventoryCommands.ERROR_SINGLE.create(targetPlayers.iterator().next().getName());
        }
        throw ClearInventoryCommands.ERROR_MULTIPLE.create(targetPlayers.size());
    }
    
    static {
        ERROR_SINGLE = new DynamicCommandExceptionType(player -> Component.translatableEscape("clear.failed.single", player));
        ERROR_MULTIPLE = new DynamicCommandExceptionType(playerCount -> Component.translatableEscape("clear.failed.multiple", playerCount));
    }
}
