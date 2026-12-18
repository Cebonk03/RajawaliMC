// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.util.ProblemReporter;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

record LootDataType<T>(ResourceKey<Registry<T>> registryKey, Codec<T> codec, Validator<T> validator) {
    public static final LootDataType<LootItemCondition> PREDICATE;
    public static final LootDataType<LootItemFunction> MODIFIER;
    public static final LootDataType<LootTable> TABLE;
    
    public void runValidation(final ValidationContext context, final ResourceKey<T> key, final T value) {
        this.validator.run(context, key, value);
    }
    
    public static Stream<LootDataType<?>> values() {
        return (Stream<LootDataType<?>>)Stream.of((LootDataType[])new LootDataType[] { LootDataType.PREDICATE, LootDataType.MODIFIER, LootDataType.TABLE });
    }
    
    private static <T extends LootContextUser> Validator<T> createSimpleValidator() {
        return (context, key, value) -> value.validate(context.enterElement(new ProblemReporter.RootElementPathElement(key), key));
    }
    
    private static Validator<LootTable> createLootTableValidator() {
        return (context, key, value) -> {
            value.validate(context.setContextKeySet(value.getParamSet()).enterElement(new ProblemReporter.RootElementPathElement(key), key));
            value.craftLootTable = new CraftLootTable(CraftNamespacedKey.fromMinecraft(key.identifier()), value);
        };
    }
    
    static {
        PREDICATE = new LootDataType<LootItemCondition>(Registries.PREDICATE, LootItemCondition.DIRECT_CODEC, createSimpleValidator());
        MODIFIER = new LootDataType<LootItemFunction>(Registries.ITEM_MODIFIER, LootItemFunctions.ROOT_CODEC, createSimpleValidator());
        TABLE = new LootDataType<LootTable>(Registries.LOOT_TABLE, LootTable.DIRECT_CODEC, createLootTableValidator());
    }
    
    @FunctionalInterface
    public interface Validator<T>
    {
        void run(final ValidationContext p0, final ResourceKey<T> p1, final T p2);
    }
}
