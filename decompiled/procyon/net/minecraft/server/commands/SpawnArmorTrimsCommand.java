// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderLookup;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Registry;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.function.ToIntFunction;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.resources.ResourceKey;
import java.util.List;

public class SpawnArmorTrimsCommand
{
    private static final List<ResourceKey<TrimPattern>> VANILLA_TRIM_PATTERNS;
    private static final List<ResourceKey<TrimMaterial>> VANILLA_TRIM_MATERIALS;
    private static final ToIntFunction<ResourceKey<TrimPattern>> TRIM_PATTERN_ORDER;
    private static final ToIntFunction<ResourceKey<TrimMaterial>> TRIM_MATERIAL_ORDER;
    private static final DynamicCommandExceptionType ERROR_INVALID_PATTERN;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("spawn_armor_trims").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("*_lag_my_game").executes(commandContext -> spawnAllArmorTrims(commandContext.getSource(), commandContext.getSource().getPlayerOrException()))).then(Commands.argument("pattern", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.TRIM_PATTERN)).executes(context -> spawnArmorTrim(context.getSource(), context.getSource().getPlayerOrException(), ResourceKeyArgument.getRegistryKey(context, "pattern", Registries.TRIM_PATTERN, SpawnArmorTrimsCommand.ERROR_INVALID_PATTERN)))));
    }
    
    private static int spawnAllArmorTrims(final CommandSourceStack source, final Player player) {
        return spawnArmorTrims(source, player, source.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TRIM_PATTERN).listElements());
    }
    
    private static int spawnArmorTrim(final CommandSourceStack source, final Player player, final ResourceKey<TrimPattern> pattern) {
        return spawnArmorTrims(source, player, (Stream<Holder.Reference<TrimPattern>>)Stream.of(source.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TRIM_PATTERN).get(pattern).orElseThrow()));
    }
    
    private static int spawnArmorTrims(final CommandSourceStack source, final Player player, final Stream<Holder.Reference<TrimPattern>> patterns) {
        final ServerLevel level = source.getLevel();
        Holder.Reference<Item> reference3 = null;
        final List<Holder.Reference<TrimPattern>> list = patterns.sorted(Comparator.comparing(reference3 -> SpawnArmorTrimsCommand.TRIM_PATTERN_ORDER.applyAsInt(reference3.key()))).toList();
        final List<Holder.Reference<TrimMaterial>> list2 = (List<Holder.Reference<TrimMaterial>>)level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TRIM_MATERIAL).listElements().sorted(Comparator.comparing(reference3 -> SpawnArmorTrimsCommand.TRIM_MATERIAL_ORDER.applyAsInt(reference3.key()))).toList();
        final List<Holder.Reference<Item>> list3 = findEquippableItemsWithAssets((HolderLookup<Item>)level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM));
        final BlockPos blockPos = player.blockPosition().relative(player.getDirection(), 5);
        final double d = 3.0;
        for (int i = 0; i < list2.size(); ++i) {
            final Holder.Reference<TrimMaterial> reference = list2.get(i);
            for (int i2 = 0; i2 < list.size(); ++i2) {
                final Holder.Reference<TrimPattern> reference2 = list.get(i2);
                final ArmorTrim armorTrim = new ArmorTrim(reference, reference2);
                for (int i3 = 0; i3 < list3.size(); ++i3) {
                    reference3 = list3.get(i3);
                    final double d2 = blockPos.getX() + 0.5 - i3 * 3.0;
                    final double d3 = blockPos.getY() + 0.5 + i * 3.0;
                    final double d4 = blockPos.getZ() + 0.5 + i2 * 10;
                    final ArmorStand armorStand = new ArmorStand(level, d2, d3, d4);
                    armorStand.setYRot(180.0f);
                    armorStand.setNoGravity(true);
                    final ItemStack itemStack = new ItemStack(reference3);
                    final Equippable equippable = Objects.requireNonNull((Equippable)itemStack.get((DataComponentType<? extends T>)DataComponents.EQUIPPABLE));
                    itemStack.set(DataComponents.TRIM, armorTrim);
                    armorStand.setItemSlot(equippable.slot(), itemStack);
                    if (i3 == 0) {
                        armorStand.setCustomName(armorTrim.pattern().value().copyWithStyle(armorTrim.material()).copy().append(" & ").append(armorTrim.material().value().description()));
                        armorStand.setCustomNameVisible(true);
                    }
                    else {
                        armorStand.setInvisible(true);
                    }
                    level.addFreshEntity(armorStand);
                }
            }
        }
        source.sendSuccess(() -> Component.literal("Armorstands with trimmed armor spawned around you"), true);
        return 1;
    }
    
    private static List<Holder.Reference<Item>> findEquippableItemsWithAssets(final HolderLookup<Item> itemRegistry) {
        final List<Holder.Reference<Item>> list = new ArrayList<Holder.Reference<Item>>();
        itemRegistry.listElements().forEach(reference -> {
            final Equippable equippable = reference.value().components().get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR && equippable.assetId().isPresent()) {
                list.add(reference);
            }
            return;
        });
        return list;
    }
    
    static {
        VANILLA_TRIM_PATTERNS = List.of((ResourceKey[])new ResourceKey[] { TrimPatterns.SENTRY, TrimPatterns.DUNE, TrimPatterns.COAST, TrimPatterns.WILD, TrimPatterns.WARD, TrimPatterns.EYE, TrimPatterns.VEX, TrimPatterns.TIDE, TrimPatterns.SNOUT, TrimPatterns.RIB, TrimPatterns.SPIRE, TrimPatterns.WAYFINDER, TrimPatterns.SHAPER, TrimPatterns.SILENCE, TrimPatterns.RAISER, TrimPatterns.HOST, TrimPatterns.FLOW, TrimPatterns.BOLT });
        VANILLA_TRIM_MATERIALS = List.of((ResourceKey[])new ResourceKey[] { TrimMaterials.QUARTZ, TrimMaterials.IRON, TrimMaterials.NETHERITE, TrimMaterials.REDSTONE, TrimMaterials.COPPER, TrimMaterials.GOLD, TrimMaterials.EMERALD, TrimMaterials.DIAMOND, TrimMaterials.LAPIS, TrimMaterials.AMETHYST, TrimMaterials.RESIN });
        TRIM_PATTERN_ORDER = Util.createIndexLookup(SpawnArmorTrimsCommand.VANILLA_TRIM_PATTERNS);
        TRIM_MATERIAL_ORDER = Util.createIndexLookup(SpawnArmorTrimsCommand.VANILLA_TRIM_MATERIALS);
        ERROR_INVALID_PATTERN = new DynamicCommandExceptionType(object -> Component.translatableEscape("Invalid pattern", object));
    }
}
