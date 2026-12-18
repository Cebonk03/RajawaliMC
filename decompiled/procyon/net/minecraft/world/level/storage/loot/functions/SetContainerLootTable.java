// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;

public class SetContainerLootTable extends LootItemConditionalFunction
{
    public static final MapCodec<SetContainerLootTable> CODEC;
    private final ResourceKey<LootTable> name;
    private final long seed;
    private final Holder<BlockEntityType<?>> type;
    
    private SetContainerLootTable(final List<LootItemCondition> predicates, final ResourceKey<LootTable> name, final long seed, final Holder<BlockEntityType<?>> type) {
        super(predicates);
        this.name = name;
        this.seed = seed;
        this.type = type;
    }
    
    @Override
    public LootItemFunctionType<SetContainerLootTable> getType() {
        return LootItemFunctions.SET_LOOT_TABLE;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }
        stack.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(this.name, this.seed));
        return stack;
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        if (!context.allowsReferences()) {
            context.reportProblem(new ValidationContext.ReferenceNotAllowedProblem(this.name));
        }
        else if (context.resolver().get(this.name).isEmpty()) {
            context.reportProblem(new ValidationContext.MissingReferenceProblem(this.name));
        }
    }
    
    public static Builder<?> withLootTable(final BlockEntityType<?> type, final ResourceKey<LootTable> lootTable) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetContainerLootTable(list, lootTable, 0L, type.builtInRegistryHolder()));
    }
    
    public static Builder<?> withLootTable(final BlockEntityType<?> type, final ResourceKey<LootTable> lootTable, final long seed) {
        return LootItemConditionalFunction.simpleBuilder(list -> new SetContainerLootTable(list, lootTable, seed, type.builtInRegistryHolder()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, ResourceKey, Long, Holder>)instance.group(LootTable.KEY_CODEC.fieldOf("name").forGetter(setContainerLootTable -> setContainerLootTable.name), Codec.LONG.optionalFieldOf("seed", 0L).forGetter(setContainerLootTable -> setContainerLootTable.seed), BuiltInRegistries.BLOCK_ENTITY_TYPE.holderByNameCodec().fieldOf("type").forGetter(setContainerLootTable -> setContainerLootTable.type))).apply(instance, SetContainerLootTable::new));
    }
}
