// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import com.mojang.serialization.MapCodec;

public class TagEntry extends LootPoolSingletonContainer
{
    public static final MapCodec<TagEntry> CODEC;
    private final TagKey<Item> tag;
    private final boolean expand;
    
    private TagEntry(final TagKey<Item> tag, final boolean expand, final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.tag = tag;
        this.expand = expand;
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.TAG;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        BuiltInRegistries.ITEM.getTagOrEmpty(this.tag).forEach(item -> stackConsumer.accept(new ItemStack(item)));
    }
    
    private boolean expandTag(final LootContext context, final Consumer<LootPoolEntry> generatorConsumer) {
        if (!this.canRun(context)) {
            return false;
        }
        for (final Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(this.tag)) {
            generatorConsumer.accept(new EntryBase(this) {
                @Override
                public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
                    stackConsumer.accept(new ItemStack(holder));
                }
            });
        }
        return true;
    }
    
    @Override
    public boolean expand(final LootContext lootContext, final Consumer<LootPoolEntry> entryConsumer) {
        return this.expand ? this.expandTag(lootContext, entryConsumer) : super.expand(lootContext, entryConsumer);
    }
    
    public static Builder<?> tagContents(final TagKey<Item> tag) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new TagEntry(tag, false, weight, quality, conditions, functions));
    }
    
    public static Builder<?> expandTag(final TagKey<Item> tag) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new TagEntry(tag, true, weight, quality, conditions, functions));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TagKey.codec((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("name").forGetter(entry -> entry.tag), Codec.BOOL.fieldOf("expand").forGetter(entry -> entry.expand)).and(LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance)).apply(instance, TagEntry::new));
    }
}
