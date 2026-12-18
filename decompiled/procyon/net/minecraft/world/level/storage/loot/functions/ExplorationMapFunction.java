// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.tags.StructureTags;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.item.MapItem;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.tags.TagKey;

public class ExplorationMapFunction extends LootItemConditionalFunction
{
    public static final TagKey<Structure> DEFAULT_DESTINATION;
    public static final Holder<MapDecorationType> DEFAULT_DECORATION;
    public static final byte DEFAULT_ZOOM = 2;
    public static final int DEFAULT_SEARCH_RADIUS = 50;
    public static final boolean DEFAULT_SKIP_EXISTING = true;
    public static final MapCodec<ExplorationMapFunction> CODEC;
    private final TagKey<Structure> destination;
    private final Holder<MapDecorationType> mapDecoration;
    private final byte zoom;
    private final int searchRadius;
    private final boolean skipKnownStructures;
    
    ExplorationMapFunction(final List<LootItemCondition> predicates, final TagKey<Structure> destination, final Holder<MapDecorationType> mapDecoration, final byte zoom, final int searchRadius, final boolean skipKnownStructures) {
        super(predicates);
        this.destination = destination;
        this.mapDecoration = mapDecoration;
        this.zoom = zoom;
        this.searchRadius = searchRadius;
        this.skipKnownStructures = skipKnownStructures;
    }
    
    @Override
    public LootItemFunctionType<ExplorationMapFunction> getType() {
        return LootItemFunctions.EXPLORATION_MAP;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ORIGIN);
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (!stack.is(Items.MAP)) {
            return stack;
        }
        final Vec3 vec3 = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (vec3 != null) {
            final ServerLevel level = context.getLevel();
            if (!level.paperConfig().environment.treasureMaps.enabled) {
                return stack;
            }
            final BlockPos blockPos = level.findNearestMapStructure(this.destination, BlockPos.containing(vec3), this.searchRadius, !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredLootTable.or(!this.skipKnownStructures));
            if (blockPos != null) {
                final ItemStack itemStack = MapItem.create(level, blockPos.getX(), blockPos.getZ(), this.zoom, true, true);
                MapItem.renderBiomePreviewMap(level, itemStack);
                MapItemSavedData.addTargetDecoration(itemStack, blockPos, "+", this.mapDecoration);
                return itemStack;
            }
        }
        return stack;
    }
    
    public static Builder makeExplorationMap() {
        return new Builder();
    }
    
    static {
        DEFAULT_DESTINATION = StructureTags.ON_TREASURE_MAPS;
        DEFAULT_DECORATION = MapDecorationTypes.WOODLAND_MANSION;
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P5<RecordCodecBuilder.Mu<LootItemConditionalFunction>, TagKey, Holder, Byte, Integer, Boolean>)instance.group(TagKey.codec((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE).optionalFieldOf("destination", (TagKey<Object>)ExplorationMapFunction.DEFAULT_DESTINATION).forGetter(explorationMapFunction -> explorationMapFunction.destination), MapDecorationType.CODEC.optionalFieldOf("decoration", ExplorationMapFunction.DEFAULT_DECORATION).forGetter(explorationMapFunction -> explorationMapFunction.mapDecoration), Codec.BYTE.optionalFieldOf("zoom", (Byte)2).forGetter(explorationMapFunction -> explorationMapFunction.zoom), Codec.INT.optionalFieldOf("search_radius", 50).forGetter(explorationMapFunction -> explorationMapFunction.searchRadius), Codec.BOOL.optionalFieldOf("skip_existing_chunks", true).forGetter(explorationMapFunction -> explorationMapFunction.skipKnownStructures))).apply(instance, ExplorationMapFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private TagKey<Structure> destination;
        private Holder<MapDecorationType> mapDecoration;
        private byte zoom;
        private int searchRadius;
        private boolean skipKnownStructures;
        
        public Builder() {
            this.destination = ExplorationMapFunction.DEFAULT_DESTINATION;
            this.mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
            this.zoom = 2;
            this.searchRadius = 50;
            this.skipKnownStructures = true;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder setDestination(final TagKey<Structure> destination) {
            this.destination = destination;
            return this;
        }
        
        public Builder setMapDecoration(final Holder<MapDecorationType> mapDecoration) {
            this.mapDecoration = mapDecoration;
            return this;
        }
        
        public Builder setZoom(final byte zoom) {
            this.zoom = zoom;
            return this;
        }
        
        public Builder setSearchRadius(final int searchRadius) {
            this.searchRadius = searchRadius;
            return this;
        }
        
        public Builder setSkipKnownStructures(final boolean skipKnownStructures) {
            this.skipKnownStructures = skipKnownStructures;
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new ExplorationMapFunction(this.getConditions(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures);
        }
    }
}
