// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import java.util.function.Supplier;
import net.minecraft.nbt.StringTag;
import com.google.common.collect.Maps;
import net.minecraft.nbt.Tag;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import java.util.Optional;
import java.util.Map;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface Action
{
    public static final Codec<Action> CODEC = BuiltInRegistries.DIALOG_ACTION_TYPE.byNameCodec().dispatch((Function<? super Action, ? extends MapCodec<? extends Action>>)Action::codec, mapCodec -> mapCodec);
    
    MapCodec<? extends Action> codec();
    
    Optional<ClickEvent> createAction(final Map<String, ValueGetter> p0);
    
    public interface ValueGetter
    {
        String asTemplateSubstitution();
        
        Tag asTag();
        
        default Map<String, String> getAsTemplateSubstitutions(final Map<String, ValueGetter> valueGetters) {
            return Maps.transformValues(valueGetters, ValueGetter::asTemplateSubstitution);
        }
        
        default ValueGetter of(final String value) {
            return new ValueGetter() {
                @Override
                public String asTemplateSubstitution() {
                    return value;
                }
                
                @Override
                public Tag asTag() {
                    return StringTag.valueOf(value);
                }
            };
        }
        
        default ValueGetter of(final Supplier<String> valueSupplier) {
            return new ValueGetter() {
                @Override
                public String asTemplateSubstitution() {
                    return valueSupplier.get();
                }
                
                @Override
                public Tag asTag() {
                    return StringTag.valueOf(valueSupplier.get());
                }
            };
        }
    }
}
