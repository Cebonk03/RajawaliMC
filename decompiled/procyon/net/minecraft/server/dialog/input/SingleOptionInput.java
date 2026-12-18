// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.dialog.Dialog;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import java.util.List;

record SingleOptionInput(int width, List<Entry> entries, Component label, boolean labelVisible) implements InputControl {
    public static final MapCodec<SingleOptionInput> MAP_CODEC;
    
    @Override
    public MapCodec<SingleOptionInput> mapCodec() {
        return SingleOptionInput.MAP_CODEC;
    }
    
    public Optional<Entry> initial() {
        return this.entries.stream().filter(Entry::initial).findFirst();
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(SingleOptionInput::width), ExtraCodecs.nonEmptyList(Entry.CODEC.listOf()).fieldOf("options").forGetter(SingleOptionInput::entries), ComponentSerialization.CODEC.fieldOf("label").forGetter(SingleOptionInput::label), Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(SingleOptionInput::labelVisible)).apply(instance, SingleOptionInput::new)).validate(singleOptionInput -> {
            final long l = singleOptionInput.entries.stream().filter(Entry::initial).count();
            return (l > 1L) ? DataResult.error(() -> "Multiple initial values") : DataResult.success(singleOptionInput);
        });
    }
    
    record Entry(String id, Optional<Component> display, boolean initial) {
        public static final Codec<Entry> FULL_CODEC;
        public static final Codec<Entry> CODEC;
        
        public Component displayOrDefault() {
            return this.display.orElseGet(() -> Component.literal(this.id));
        }
        
        static {
            FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("id").forGetter(Entry::id), ComponentSerialization.CODEC.optionalFieldOf("display").forGetter(Entry::display), Codec.BOOL.optionalFieldOf("initial", false).forGetter(Entry::initial)).apply(instance, Entry::new));
            CODEC = Codec.withAlternative(Entry.FULL_CODEC, (Codec<String>)Codec.STRING, string -> new Entry(string, Optional.empty(), false));
        }
    }
}
