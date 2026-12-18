// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.nbt.TagParser;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponentGetter;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import net.minecraft.nbt.CompoundTag;

record NbtPredicate(CompoundTag tag) {
    private static final Logger LOGGER;
    public static final Codec<NbtPredicate> CODEC;
    public static final StreamCodec<ByteBuf, NbtPredicate> STREAM_CODEC;
    public static final String SELECTED_ITEM_TAG = "SelectedItem";
    
    public boolean matches(final DataComponentGetter componentGetter) {
        final CustomData customData = componentGetter.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.matchedBy(this.tag);
    }
    
    public boolean matches(final Entity entity) {
        return this.matches(getEntityTagToCompare(entity));
    }
    
    public boolean matches(final Tag tag) {
        return tag != null && NbtUtils.compareNbt(this.tag, tag, true);
    }
    
    public static CompoundTag getEntityTagToCompare(final Entity entity) {
        CompoundTag var7;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), NbtPredicate.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
            entity.saveWithoutId(tagValueOutput);
            if (entity instanceof final Player player) {
                final ItemStack selectedItem = player.getInventory().getSelectedItem();
                if (!selectedItem.isEmpty()) {
                    tagValueOutput.store("SelectedItem", ItemStack.CODEC, selectedItem);
                }
            }
            var7 = tagValueOutput.buildResult();
        }
        return var7;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = TagParser.LENIENT_CODEC.xmap((Function<? super CompoundTag, ? extends NbtPredicate>)NbtPredicate::new, (Function<? super NbtPredicate, ? extends CompoundTag>)NbtPredicate::tag);
        STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map((Function<? super CompoundTag, ? extends NbtPredicate>)NbtPredicate::new, (Function<? super NbtPredicate, ? extends CompoundTag>)NbtPredicate::tag);
    }
}
