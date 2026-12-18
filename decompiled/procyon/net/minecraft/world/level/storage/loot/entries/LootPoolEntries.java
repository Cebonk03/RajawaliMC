// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class LootPoolEntries
{
    public static final Codec<LootPoolEntryContainer> CODEC;
    public static final LootPoolEntryType EMPTY;
    public static final LootPoolEntryType ITEM;
    public static final LootPoolEntryType LOOT_TABLE;
    public static final LootPoolEntryType DYNAMIC;
    public static final LootPoolEntryType TAG;
    public static final LootPoolEntryType SLOTS;
    public static final LootPoolEntryType ALTERNATIVES;
    public static final LootPoolEntryType SEQUENCE;
    public static final LootPoolEntryType GROUP;
    
    private static LootPoolEntryType register(final String name, final MapCodec<? extends LootPoolEntryContainer> codec) {
        return Registry.register(BuiltInRegistries.LOOT_POOL_ENTRY_TYPE, Identifier.withDefaultNamespace(name), new LootPoolEntryType(codec));
    }
    
    static {
        CODEC = BuiltInRegistries.LOOT_POOL_ENTRY_TYPE.byNameCodec().dispatch((Function<? super LootPoolEntryContainer, ? extends LootPoolEntryType>)LootPoolEntryContainer::getType, (Function<? super LootPoolEntryType, ? extends MapCodec<? extends LootPoolEntryContainer>>)LootPoolEntryType::codec);
        EMPTY = register("empty", EmptyLootItem.CODEC);
        ITEM = register("item", LootItem.CODEC);
        LOOT_TABLE = register("loot_table", NestedLootTable.CODEC);
        DYNAMIC = register("dynamic", DynamicLoot.CODEC);
        TAG = register("tag", TagEntry.CODEC);
        SLOTS = register("slots", SlotLoot.CODEC);
        ALTERNATIVES = register("alternatives", AlternativesEntry.CODEC);
        SEQUENCE = register("sequence", SequentialEntry.CODEC);
        GROUP = register("group", EntryGroup.CODEC);
    }
}
