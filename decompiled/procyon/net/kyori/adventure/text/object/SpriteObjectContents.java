// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.object;

import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface SpriteObjectContents extends ObjectContents
{
    public static final Key DEFAULT_ATLAS = Key.key("minecraft:blocks");
    
    @NotNull
    Key atlas();
    
    @NotNull
    Key sprite();
    
    @NotNull
    default Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("atlas", (Object)this.atlas()), ExaminableProperty.of("sprite", (Object)this.sprite()) });
    }
}
