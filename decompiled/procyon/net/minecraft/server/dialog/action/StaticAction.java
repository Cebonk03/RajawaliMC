// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import net.minecraft.util.Util;
import java.util.Collections;
import java.util.function.Function;
import java.util.EnumMap;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.network.chat.ClickEvent;

record StaticAction(ClickEvent value) implements Action {
    public static final Map<ClickEvent.Action, MapCodec<StaticAction>> WRAPPED_CODECS;
    
    @Override
    public MapCodec<StaticAction> codec() {
        return StaticAction.WRAPPED_CODECS.get(this.value.action());
    }
    
    @Override
    public Optional<ClickEvent> createAction(final Map<String, ValueGetter> valueGetters) {
        return Optional.of(this.value);
    }
    
    static {
        WRAPPED_CODECS = Util.make(() -> {
            final EnumMap<Object, MapCodec<Object>> map = new EnumMap<Object, MapCodec<Object>>((Class<Object>)ClickEvent.Action.class);
            final ClickEvent.Action[] array = ClickEvent.Action.class.getEnumConstants();
            int i = 0;
            for (int length = array.length; i < length; ++i) {
                final ClickEvent.Action action = array[i];
                if (action.isAllowedFromServer()) {
                    final MapCodec<? extends ClickEvent> mapCodec = action.valueCodec();
                    map.put(action, mapCodec.xmap((Function<? super ClickEvent, ?>)StaticAction::new, (Function<? super Object, ? extends ClickEvent>)StaticAction::value));
                }
            }
            return Collections.unmodifiableMap((Map<?, ?>)map);
        });
    }
}
