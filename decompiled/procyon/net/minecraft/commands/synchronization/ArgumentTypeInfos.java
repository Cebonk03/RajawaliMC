// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization;

import com.google.common.collect.Maps;
import java.util.Locale;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.commands.arguments.TemplateRotationArgument;
import net.minecraft.commands.arguments.TemplateMirrorArgument;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.SlotsArgument;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.StyleArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.HexColorArgument;
import net.minecraft.commands.arguments.ColorArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.synchronization.brigadier.StringArgumentSerializer;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.synchronization.brigadier.LongArgumentInfo;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.synchronization.brigadier.IntegerArgumentInfo;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.synchronization.brigadier.DoubleArgumentInfo;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.synchronization.brigadier.FloatArgumentInfo;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Registry;
import java.util.Map;

public class ArgumentTypeInfos
{
    private static final Map<Class<?>, ArgumentTypeInfo<?, ?>> BY_CLASS;
    
    private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> ArgumentTypeInfo<A, T> register(final Registry<ArgumentTypeInfo<?, ?>> registry, final String id, final Class<? extends A> argumentClass, final ArgumentTypeInfo<A, T> info) {
        ArgumentTypeInfos.BY_CLASS.put(argumentClass, info);
        return Registry.register(registry, id, info);
    }
    
    public static ArgumentTypeInfo<?, ?> bootstrap(final Registry<ArgumentTypeInfo<?, ?>> registry) {
        register(registry, "brigadier:bool", BoolArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(BoolArgumentType::bool));
        register(registry, "brigadier:float", FloatArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new FloatArgumentInfo());
        register(registry, "brigadier:double", DoubleArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new DoubleArgumentInfo());
        register(registry, "brigadier:integer", IntegerArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new IntegerArgumentInfo());
        register(registry, "brigadier:long", LongArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new LongArgumentInfo());
        register(registry, "brigadier:string", StringArgumentType.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new StringArgumentSerializer());
        register(registry, "entity", EntityArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new EntityArgument.Info());
        register(registry, "game_profile", GameProfileArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(GameProfileArgument::gameProfile));
        register(registry, "block_pos", BlockPosArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(BlockPosArgument::blockPos));
        register(registry, "column_pos", ColumnPosArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(ColumnPosArgument::columnPos));
        register(registry, "vec3", Vec3Argument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(Vec3Argument::vec3));
        register(registry, "vec2", Vec2Argument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(Vec2Argument::vec2));
        register(registry, "block_state", BlockStateArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(BlockStateArgument::block));
        register(registry, "block_predicate", BlockPredicateArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(BlockPredicateArgument::blockPredicate));
        register(registry, "item_stack", ItemArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ItemArgument::item));
        register(registry, "item_predicate", ItemPredicateArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ItemPredicateArgument::itemPredicate));
        register(registry, "color", ColorArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(ColorArgument::color));
        register(registry, "hex_color", HexColorArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(HexColorArgument::hexColor));
        register(registry, "component", ComponentArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ComponentArgument::textComponent));
        register(registry, "style", StyleArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(StyleArgument::style));
        register(registry, "message", MessageArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(MessageArgument::message));
        register(registry, "nbt_compound_tag", CompoundTagArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(CompoundTagArgument::compoundTag));
        register(registry, "nbt_tag", NbtTagArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(NbtTagArgument::nbtTag));
        register(registry, "nbt_path", NbtPathArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(NbtPathArgument::nbtPath));
        register(registry, "objective", ObjectiveArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(ObjectiveArgument::objective));
        register(registry, "objective_criteria", ObjectiveCriteriaArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(ObjectiveCriteriaArgument::criteria));
        register(registry, "operation", OperationArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(OperationArgument::operation));
        register(registry, "particle", ParticleArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ParticleArgument::particle));
        register(registry, "angle", AngleArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(AngleArgument::angle));
        register(registry, "rotation", RotationArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(RotationArgument::rotation));
        register(registry, "scoreboard_slot", ScoreboardSlotArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(ScoreboardSlotArgument::displaySlot));
        register(registry, "score_holder", ScoreHolderArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ScoreHolderArgument.Info());
        register(registry, "swizzle", SwizzleArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(SwizzleArgument::swizzle));
        register(registry, "team", TeamArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(TeamArgument::team));
        register(registry, "item_slot", SlotArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(SlotArgument::slot));
        register(registry, "item_slots", SlotsArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(SlotsArgument::slots));
        register(registry, "resource_location", IdentifierArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(IdentifierArgument::id));
        register(registry, "function", FunctionArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(FunctionArgument::functions));
        register(registry, "entity_anchor", EntityAnchorArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(EntityAnchorArgument::anchor));
        register(registry, "int_range", RangeArgument.Ints.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(RangeArgument::intRange));
        register(registry, "float_range", RangeArgument.Floats.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(RangeArgument::floatRange));
        register(registry, "dimension", DimensionArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(DimensionArgument::dimension));
        register(registry, "gamemode", GameModeArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(GameModeArgument::gameMode));
        register(registry, "time", TimeArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new TimeArgument.Info());
        register(registry, "resource_or_tag", fixClassType((Class<? super ArgumentType>)ResourceOrTagArgument.class), (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ResourceOrTagArgument.Info());
        register(registry, "resource_or_tag_key", fixClassType((Class<? super ArgumentType>)ResourceOrTagKeyArgument.class), (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ResourceOrTagKeyArgument.Info());
        register(registry, "resource", fixClassType((Class<? super ArgumentType>)ResourceArgument.class), (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ResourceArgument.Info());
        register(registry, "resource_key", fixClassType((Class<? super ArgumentType>)ResourceKeyArgument.class), (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ResourceKeyArgument.Info());
        register(registry, "resource_selector", fixClassType((Class<? super ArgumentType>)ResourceSelectorArgument.class), (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)new ResourceSelectorArgument.Info());
        register(registry, "template_mirror", TemplateMirrorArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(TemplateMirrorArgument::templateMirror));
        register(registry, "template_rotation", TemplateRotationArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(TemplateRotationArgument::templateRotation));
        register(registry, "heightmap", HeightmapTypeArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextFree(HeightmapTypeArgument::heightmap));
        register(registry, "loot_table", ResourceOrIdArgument.LootTableArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ResourceOrIdArgument::lootTable));
        register(registry, "loot_predicate", ResourceOrIdArgument.LootPredicateArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ResourceOrIdArgument::lootPredicate));
        register(registry, "loot_modifier", ResourceOrIdArgument.LootModifierArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ResourceOrIdArgument::lootModifier));
        register(registry, "dialog", ResourceOrIdArgument.DialogArgument.class, (ArgumentTypeInfo<ArgumentType, ArgumentTypeInfo.Template>)SingletonArgumentInfo.contextAware(ResourceOrIdArgument::dialog));
        return register(registry, "uuid", UuidArgument.class, (ArgumentTypeInfo<?, ?>)SingletonArgumentInfo.contextFree(UuidArgument::uuid));
    }
    
    private static <T extends ArgumentType<?>> Class<T> fixClassType(final Class<? super T> type) {
        return (Class<T>)type;
    }
    
    public static boolean isClassRecognized(final Class<?> clazz) {
        return ArgumentTypeInfos.BY_CLASS.containsKey(clazz);
    }
    
    public static <A extends ArgumentType<?>> ArgumentTypeInfo<A, ?> byClass(final A argument) {
        final ArgumentTypeInfo<?, ?> argumentTypeInfo = ArgumentTypeInfos.BY_CLASS.get(argument.getClass());
        if (argumentTypeInfo == null) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Unrecognized argument type %s (%s)", argument, argument.getClass()));
        }
        return (ArgumentTypeInfo<A, ?>)argumentTypeInfo;
    }
    
    public static <A extends ArgumentType<?>> ArgumentTypeInfo.Template<A> unpack(final A argument) {
        return (ArgumentTypeInfo.Template<A>)byClass(argument).unpack(argument);
    }
    
    static {
        BY_CLASS = Maps.newHashMap();
    }
}
