// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.item.ItemStack;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class EnchantCommand
{
    private static final DynamicCommandExceptionType ERROR_NOT_LIVING_ENTITY;
    private static final DynamicCommandExceptionType ERROR_NO_ITEM;
    private static final DynamicCommandExceptionType ERROR_INCOMPATIBLE;
    private static final Dynamic2CommandExceptionType ERROR_LEVEL_TOO_HIGH;
    private static final SimpleCommandExceptionType ERROR_NOTHING_HAPPENED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("enchant").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).then(Commands.argument("enchantment", (ArgumentType<Object>)ResourceArgument.resource(context, (ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT)).executes(commandContext -> enchant(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), ResourceArgument.getEnchantment(commandContext, "enchantment"), 1)).then(Commands.argument("level", (ArgumentType<Object>)IntegerArgumentType.integer(0)).executes(context1 -> enchant(context1.getSource(), EntityArgument.getEntities(context1, "targets"), ResourceArgument.getEnchantment(context1, "enchantment"), IntegerArgumentType.getInteger(context1, "level")))))));
    }
    
    private static int enchant(final CommandSourceStack source, final Collection<? extends Entity> targets, final Holder<Enchantment> enchantment, final int level) throws CommandSyntaxException {
        final Enchantment enchantment2 = enchantment.value();
        if (level > enchantment2.getMaxLevel()) {
            throw EnchantCommand.ERROR_LEVEL_TOO_HIGH.create(level, enchantment2.getMaxLevel());
        }
        int i = 0;
        for (final Entity entity : targets) {
            if (entity instanceof final LivingEntity livingEntity) {
                final ItemStack mainHandItem = livingEntity.getMainHandItem();
                if (!mainHandItem.isEmpty()) {
                    if (enchantment2.canEnchant(mainHandItem) && EnchantmentHelper.isEnchantmentCompatible(EnchantmentHelper.getEnchantmentsForCrafting(mainHandItem).keySet(), enchantment)) {
                        mainHandItem.enchant(enchantment, level);
                        ++i;
                    }
                    else {
                        if (targets.size() == 1) {
                            throw EnchantCommand.ERROR_INCOMPATIBLE.create(mainHandItem.getHoverName().getString());
                        }
                        continue;
                    }
                }
                else {
                    if (targets.size() == 1) {
                        throw EnchantCommand.ERROR_NO_ITEM.create(livingEntity.getName().getString());
                    }
                    continue;
                }
            }
            else {
                if (targets.size() == 1) {
                    throw EnchantCommand.ERROR_NOT_LIVING_ENTITY.create(entity.getName().getString());
                }
                continue;
            }
        }
        if (i == 0) {
            throw EnchantCommand.ERROR_NOTHING_HAPPENED.create();
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.enchant.success.single", Enchantment.getFullname(enchantment, level), targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.enchant.success.multiple", Enchantment.getFullname(enchantment, level), targets.size()), true);
        }
        return i;
    }
    
    static {
        ERROR_NOT_LIVING_ENTITY = new DynamicCommandExceptionType(entity -> Component.translatableEscape("commands.enchant.failed.entity", entity));
        ERROR_NO_ITEM = new DynamicCommandExceptionType(entity -> Component.translatableEscape("commands.enchant.failed.itemless", entity));
        ERROR_INCOMPATIBLE = new DynamicCommandExceptionType(item -> Component.translatableEscape("commands.enchant.failed.incompatible", item));
        ERROR_LEVEL_TOO_HIGH = new Dynamic2CommandExceptionType((requestedLevel, maxLevel) -> Component.translatableEscape("commands.enchant.failed.level", requestedLevel, maxLevel));
        ERROR_NOTHING_HAPPENED = new SimpleCommandExceptionType(Component.translatable("commands.enchant.failed"));
    }
}
