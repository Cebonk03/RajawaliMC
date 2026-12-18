// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.Tag;
import java.util.function.Supplier;
import java.util.function.Function;
import net.minecraft.network.chat.ClickEvent;
import java.util.Map;
import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.CompoundTag;
import java.util.Optional;
import net.minecraft.resources.Identifier;

record CustomAll(Identifier id, Optional<CompoundTag> additions) implements Action {
    public static final MapCodec<CustomAll> MAP_CODEC;
    
    @Override
    public MapCodec<CustomAll> codec() {
        return CustomAll.MAP_CODEC;
    }
    
    @Override
    public Optional<ClickEvent> createAction(final Map<String, ValueGetter> valueGetters) {
        final CompoundTag compoundTag = this.additions.map((Function<? super CompoundTag, ? extends CompoundTag>)CompoundTag::copy).orElseGet(CompoundTag::new);
        valueGetters.forEach((string, valueGetter) -> compoundTag.put(string, valueGetter.asTag()));
        return (Optional<ClickEvent>)Optional.of(new ClickEvent.Custom(this.id, (Optional<Tag>)Optional.of(compoundTag)));
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(CustomAll::id), CompoundTag.CODEC.optionalFieldOf("additions").forGetter(CustomAll::additions)).apply(instance, CustomAll::new));
    }
}
