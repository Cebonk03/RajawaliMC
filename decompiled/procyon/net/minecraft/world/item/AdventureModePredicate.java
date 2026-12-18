// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.function.Consumer;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.RegistryAccess;
import java.util.Objects;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.advancements.criterion.BlockPredicate;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class AdventureModePredicate
{
    private static final Logger LOGGER;
    public static final Codec<AdventureModePredicate> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, AdventureModePredicate> STREAM_CODEC;
    public static final Component CAN_BREAK_HEADER;
    public static final Component CAN_PLACE_HEADER;
    private static final Component UNKNOWN_USE;
    public final List<BlockPredicate> predicates;
    private List<Component> cachedTooltip;
    private BlockInWorld lastCheckedBlock;
    private boolean lastResult;
    private boolean checksBlockEntity;
    
    public AdventureModePredicate(final List<BlockPredicate> predicates) {
        this.predicates = predicates;
    }
    
    private static boolean areSameBlocks(final BlockInWorld first, final BlockInWorld second, final boolean checkNbt) {
        if (second == null || first.getState() != second.getState()) {
            return false;
        }
        if (!checkNbt) {
            return true;
        }
        if (first.getEntity() == null && second.getEntity() == null) {
            return true;
        }
        if (first.getEntity() != null && second.getEntity() != null) {
            boolean var7;
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(AdventureModePredicate.LOGGER)) {
                final RegistryAccess registryAccess = first.getLevel().registryAccess();
                final CompoundTag compoundTag = saveBlockEntity(first.getEntity(), registryAccess, scopedCollector);
                final CompoundTag compoundTag2 = saveBlockEntity(second.getEntity(), registryAccess, scopedCollector);
                var7 = Objects.equals(compoundTag, compoundTag2);
            }
            return var7;
        }
        return false;
    }
    
    private static CompoundTag saveBlockEntity(final BlockEntity blockEntity, final RegistryAccess registryAccess, final ProblemReporter problemReporter) {
        final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(problemReporter.forChild(blockEntity.problemPath()), registryAccess);
        blockEntity.saveWithId(tagValueOutput);
        return tagValueOutput.buildResult();
    }
    
    public boolean test(final BlockInWorld block) {
        if (areSameBlocks(block, this.lastCheckedBlock, this.checksBlockEntity)) {
            return this.lastResult;
        }
        this.lastCheckedBlock = block;
        this.checksBlockEntity = false;
        for (final BlockPredicate blockPredicate : this.predicates) {
            if (blockPredicate.matches(block)) {
                this.checksBlockEntity |= blockPredicate.requiresNbt();
                return this.lastResult = true;
            }
        }
        return this.lastResult = false;
    }
    
    private List<Component> tooltip() {
        if (this.cachedTooltip == null) {
            this.cachedTooltip = computeTooltip(this.predicates);
        }
        return this.cachedTooltip;
    }
    
    public void addToTooltip(final Consumer<Component> tooltipAdder) {
        this.tooltip().forEach(tooltipAdder);
    }
    
    private static List<Component> computeTooltip(final List<BlockPredicate> predicates) {
        for (final BlockPredicate blockPredicate : predicates) {
            if (blockPredicate.blocks().isEmpty()) {
                return List.of(AdventureModePredicate.UNKNOWN_USE);
            }
        }
        return predicates.stream().flatMap(predicate -> predicate.blocks().orElseThrow().stream()).distinct().map(holder -> holder.value().getName().withStyle(ChatFormatting.DARK_GRAY)).toList();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final AdventureModePredicate adventureModePredicate) {
                if (this.predicates.equals(adventureModePredicate.predicates)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.predicates.hashCode();
    }
    
    @Override
    public String toString() {
        return "AdventureModePredicate{predicates=" + String.valueOf(this.predicates);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = ExtraCodecs.compactListCodec(BlockPredicate.CODEC, (Codec<List<BlockPredicate>>)ExtraCodecs.nonEmptyList((Codec<List<E>>)BlockPredicate.CODEC.listOf())).xmap((Function<? super List<BlockPredicate>, ? extends AdventureModePredicate>)AdventureModePredicate::new, adventureModePredicate -> adventureModePredicate.predicates);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List<BlockPredicate>>)BlockPredicate.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, BlockPredicate, T1>)ByteBufCodecs.list()), adventureModePredicate -> adventureModePredicate.predicates, AdventureModePredicate::new);
        CAN_BREAK_HEADER = Component.translatable("item.canBreak").withStyle(ChatFormatting.GRAY);
        CAN_PLACE_HEADER = Component.translatable("item.canPlace").withStyle(ChatFormatting.GRAY);
        UNKNOWN_USE = Component.translatable("item.canUse.unknown").withStyle(ChatFormatting.GRAY);
    }
}
