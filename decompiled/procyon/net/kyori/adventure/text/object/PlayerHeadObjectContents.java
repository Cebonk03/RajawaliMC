// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.object;

import net.kyori.adventure.util.PlatformAPI;
import java.util.Collection;
import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import java.util.Objects;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface PlayerHeadObjectContents extends ObjectContents
{
    public static final boolean DEFAULT_HAT = true;
    
    @Nullable
    String name();
    
    @Nullable
    UUID id();
    
    @NotNull
    List<PlayerHeadObjectContents.ProfileProperty> profileProperties();
    
    boolean hat();
    
    @Nullable
    Key texture();
    
    @Contract(value = "-> new", pure = true)
    @NotNull
    Builder toBuilder();
    
    @Contract(value = "_, _ -> new", pure = true)
    default PlayerHeadObjectContents.ProfileProperty property(@NotNull final String name, @NotNull final String value) {
        return (PlayerHeadObjectContents.ProfileProperty)new PlayerHeadObjectContentsImpl.ProfilePropertyImpl((String)Objects.requireNonNull(name, "name"), (String)Objects.requireNonNull(value, "value"), (String)null);
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default PlayerHeadObjectContents.ProfileProperty property(@NotNull final String name, @NotNull final String value, @Nullable final String signature) {
        return (PlayerHeadObjectContents.ProfileProperty)new PlayerHeadObjectContentsImpl.ProfilePropertyImpl((String)Objects.requireNonNull(name, "name"), (String)Objects.requireNonNull(value, "value"), signature);
    }
    
    @NotNull
    default Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("name", this.name()), ExaminableProperty.of("id", (Object)this.id()), ExaminableProperty.of("profileProperties", (Object)this.profileProperties()), ExaminableProperty.of("hat", this.hat()), ExaminableProperty.of("texture", (Object)this.texture()) });
    }
    
    public interface Builder
    {
        @Contract("_ -> this")
        @NotNull
        Builder name(@Nullable final String name);
        
        @Contract("_ -> this")
        @NotNull
        Builder id(@Nullable final UUID id);
        
        @Contract("_ -> this")
        @NotNull
        Builder profileProperty(@NotNull final PlayerHeadObjectContents.ProfileProperty property);
        
        @Contract("_ -> this")
        @NotNull
        Builder profileProperties(@NotNull final Collection<PlayerHeadObjectContents.ProfileProperty> properties);
        
        @Contract("_ -> this")
        @NotNull
        Builder skin(@NotNull final SkinSource skinSource);
        
        @Contract("_ -> this")
        @NotNull
        Builder hat(final boolean hat);
        
        @Contract("_ -> this")
        @NotNull
        Builder texture(@Nullable final Key texture);
        
        @Contract(value = "-> new", pure = true)
        @NotNull
        PlayerHeadObjectContents build();
    }
    
    public interface SkinSource
    {
        @PlatformAPI
        @ApiStatus.Internal
        void applySkinToPlayerHeadContents(@NotNull final Builder builder);
    }
}
