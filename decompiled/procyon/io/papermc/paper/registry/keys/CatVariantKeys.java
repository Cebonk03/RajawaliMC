// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Cat;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class CatVariantKeys
{
    public static final TypedKey<Cat.Type> ALL_BLACK;
    public static final TypedKey<Cat.Type> BLACK;
    public static final TypedKey<Cat.Type> BRITISH_SHORTHAIR;
    public static final TypedKey<Cat.Type> CALICO;
    public static final TypedKey<Cat.Type> JELLIE;
    public static final TypedKey<Cat.Type> PERSIAN;
    public static final TypedKey<Cat.Type> RAGDOLL;
    public static final TypedKey<Cat.Type> RED;
    public static final TypedKey<Cat.Type> SIAMESE;
    public static final TypedKey<Cat.Type> TABBY;
    public static final TypedKey<Cat.Type> WHITE;
    
    private CatVariantKeys() {
    }
    
    public static TypedKey<Cat.Type> create(final Key key) {
        return TypedKey.create(RegistryKey.CAT_VARIANT, key);
    }
    
    static {
        ALL_BLACK = create(Key.key("all_black"));
        BLACK = create(Key.key("black"));
        BRITISH_SHORTHAIR = create(Key.key("british_shorthair"));
        CALICO = create(Key.key("calico"));
        JELLIE = create(Key.key("jellie"));
        PERSIAN = create(Key.key("persian"));
        RAGDOLL = create(Key.key("ragdoll"));
        RED = create(Key.key("red"));
        SIAMESE = create(Key.key("siamese"));
        TABBY = create(Key.key("tabby"));
        WHITE = create(Key.key("white"));
    }
}
