// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.entity.Item;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.commands.arguments.item.ItemInput;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.item.ItemArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class GiveCommand
{
    public static final int MAX_ALLOWED_ITEMSTACKS = 100;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("give").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("item", (ArgumentType<Object>)ItemArgument.item(context)).executes(commandContext -> giveItem(commandContext.getSource(), ItemArgument.getItem((CommandContext<Object>)commandContext, "item"), EntityArgument.getPlayers(commandContext, "targets"), 1)).then(Commands.argument("count", (ArgumentType<Object>)IntegerArgumentType.integer(1)).executes(context1 -> giveItem(context1.getSource(), ItemArgument.getItem((CommandContext<Object>)context1, "item"), EntityArgument.getPlayers(context1, "targets"), IntegerArgumentType.getInteger(context1, "count")))))));
    }
    
    private static int giveItem(final CommandSourceStack source, final ItemInput item, final Collection<ServerPlayer> targets, final int count) throws CommandSyntaxException {
        final ItemStack itemStack = item.createItemStack(1, false);
        final int maxStackSize = itemStack.getMaxStackSize();
        final int i = maxStackSize * 100;
        if (count > i) {
            source.sendFailure(Component.translatable("commands.give.failed.toomanyitems", i, itemStack.getDisplayName()));
            return 0;
        }
        for (final ServerPlayer serverPlayer : targets) {
            int i2 = count;
            while (i2 > 0) {
                final int min = Math.min(maxStackSize, i2);
                i2 -= min;
                final ItemStack itemStack2 = item.createItemStack(min, false);
                final boolean flag = serverPlayer.getInventory().add(itemStack2);
                if (flag && itemStack2.isEmpty()) {
                    final ItemEntity itemEntity = serverPlayer.drop(itemStack, false, false, false, null);
                    if (itemEntity != null) {
                        itemEntity.makeFakeItem();
                    }
                    serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, ((serverPlayer.getRandom().nextFloat() - serverPlayer.getRandom().nextFloat()) * 0.7f + 1.0f) * 2.0f);
                    serverPlayer.containerMenu.broadcastChanges();
                }
                else {
                    final ItemEntity itemEntity = serverPlayer.drop(itemStack2, false, false, false, null);
                    if (itemEntity == null) {
                        continue;
                    }
                    itemEntity.setNoPickUpDelay();
                    itemEntity.setTarget(serverPlayer.getUUID());
                }
            }
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.give.success.single", count, itemStack.getDisplayName(), targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.give.success.multiple", count, itemStack.getDisplayName(), targets.size()), true);
        }
        return targets.size();
    }
}
