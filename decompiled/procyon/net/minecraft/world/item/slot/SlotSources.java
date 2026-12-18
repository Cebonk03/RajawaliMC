// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Objects;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Function;
import java.util.Collection;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;

public interface SlotSources
{
    public static final Codec<SlotSource> TYPED_CODEC = BuiltInRegistries.SLOT_SOURCE_TYPE.byNameCodec().dispatch((Function<? super SlotSource, ? extends MapCodec<? extends SlotSource>>)SlotSource::codec, mapCodec -> mapCodec);
    public static final Codec<SlotSource> CODEC = Codec.lazyInitialized(() -> Codec.withAlternative(SlotSources.TYPED_CODEC, GroupSlotSource.INLINE_CODEC));
    
    default MapCodec<? extends SlotSource> bootstrap(final Registry<MapCodec<? extends SlotSource>> registry) {
        Registry.register(registry, "group", GroupSlotSource.MAP_CODEC);
        Registry.register(registry, "filtered", FilteredSlotSource.MAP_CODEC);
        Registry.register(registry, "limit_slots", LimitSlotSource.MAP_CODEC);
        Registry.register(registry, "slot_range", RangeSlotSource.MAP_CODEC);
        Registry.register(registry, "contents", ContentsSlotSource.MAP_CODEC);
        return Registry.register(registry, "empty", EmptySlotSource.MAP_CODEC);
    }
    
    default Function<LootContext, SlotCollection> group(final Collection<? extends SlotSource> terms) {
        final List<SlotSource> list = List.copyOf(terms);
        return switch (list.size()) {
            case 0 -> lootContext -> SlotCollection.EMPTY;
            case 1 -> {
                final SlotSource obj = list.getFirst();
                Objects.requireNonNull(obj);
                yield obj::provide;
            }
            case 2 -> {
                final SlotSource slotSource = list.get(0);
                final SlotSource slotSource2 = list.get(1);
                yield lootContext -> SlotCollection.concat(slotSource.provide(lootContext), slotSource1.provide(lootContext));
            }
            default -> lootContext -> {
                final List<SlotCollection> list2 = new ArrayList<SlotCollection>();
                list.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final SlotSource slotSource3 = iterator.next();
                    list2.add(slotSource3.provide(lootContext));
                }
                return SlotCollection.concat(list2);
            };
        };
    }
}
