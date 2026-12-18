// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.object;

import java.util.List;
import java.util.UUID;
import java.util.Collections;
import org.jetbrains.annotations.Contract;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.examination.Examinable;

@ApiStatus.NonExtendable
public interface ObjectContents extends Examinable
{
    @Contract(value = "_, _ -> new", pure = true)
    @NotNull
    default SpriteObjectContents sprite(@NotNull final Key atlas, @NotNull final Key sprite) {
        return (SpriteObjectContents)new SpriteObjectContentsImpl((Key)Objects.requireNonNull(atlas, "atlas"), (Key)Objects.requireNonNull(sprite, "sprite"));
    }
    
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    default SpriteObjectContents sprite(@NotNull final Key sprite) {
        return (SpriteObjectContents)new SpriteObjectContentsImpl(SpriteObjectContents.DEFAULT_ATLAS, (Key)Objects.requireNonNull(sprite, "sprite"));
    }
    
    @Contract(value = "-> new", pure = true)
    default PlayerHeadObjectContents.Builder playerHead() {
        return (PlayerHeadObjectContents.Builder)new PlayerHeadObjectContentsImpl.BuilderImpl();
    }
    
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    default PlayerHeadObjectContents playerHead(@NotNull final String name) {
        return (PlayerHeadObjectContents)new PlayerHeadObjectContentsImpl(name, (UUID)null, (List)Collections.emptyList(), true, (Key)null);
    }
    
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    default PlayerHeadObjectContents playerHead(@NotNull final UUID id) {
        return (PlayerHeadObjectContents)new PlayerHeadObjectContentsImpl((String)null, id, (List)Collections.emptyList(), true, (Key)null);
    }
    
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    default PlayerHeadObjectContents playerHead(final PlayerHeadObjectContents.SkinSource skinSource) {
        return playerHead().skin(skinSource).build();
    }
}
