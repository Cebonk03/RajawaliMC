// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;

public class AppendLoot implements RuleBlockEntityModifier
{
    public static final MapCodec<AppendLoot> CODEC;
    private final ResourceKey<LootTable> lootTable;
    
    public AppendLoot(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }
    
    @Override
    public CompoundTag apply(final RandomSource random, final CompoundTag tag) {
        final CompoundTag compoundTag = (tag == null) ? new CompoundTag() : tag.copy();
        compoundTag.store("LootTable", LootTable.KEY_CODEC, this.lootTable);
        compoundTag.putLong("LootTableSeed", random.nextLong());
        return compoundTag;
    }
    
    @Override
    public RuleBlockEntityModifierType<?> getType() {
        return RuleBlockEntityModifierType.APPEND_LOOT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(appendLoot -> appendLoot.lootTable)).apply(instance, AppendLoot::new));
    }
}
