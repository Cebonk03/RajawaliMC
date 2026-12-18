// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import org.intellij.lang.annotations.Pattern;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.profile.PlayerTextures;
import net.kyori.adventure.key.Key;
import java.util.concurrent.CompletableFuture;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Collection;
import java.util.UUID;
import org.jetbrains.annotations.Contract;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ResolvableProfile extends PlayerHeadObjectContents.SkinSource
{
    @Contract(value = "_ -> new", pure = true)
    default ResolvableProfile resolvableProfile(final PlayerProfile profile) {
        return ItemComponentTypesBridge.bridge().resolvableProfile(profile);
    }
    
    @Contract(value = "-> new", pure = true)
    default Builder resolvableProfile() {
        return ItemComponentTypesBridge.bridge().resolvableProfile();
    }
    
    @Contract(pure = true)
    UUID uuid();
    
    @Contract(pure = true)
    String name();
    
    @Contract(pure = true)
    Collection<ProfileProperty> properties();
    
    @Contract(pure = true)
    boolean dynamic();
    
    @Contract(pure = true)
    CompletableFuture<PlayerProfile> resolve();
    
    @Contract(pure = true)
    SkinPatch skinPatch();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface SkinPatch
    {
        default SkinPatch empty() {
            final class Holder
            {
                static final SkinPatch INSTANCE;
                
                static {
                    INSTANCE = ItemComponentTypesBridge.bridge().emptySkinPatch();
                }
            }
            
            return Holder.INSTANCE;
        }
        
        @Contract(value = "-> new", pure = true)
        default SkinPatchBuilder skinPatch() {
            return ItemComponentTypesBridge.bridge().skinPatch();
        }
        
        Key body();
        
        Key cape();
        
        Key elytra();
        
        PlayerTextures.SkinModel model();
        
        default boolean isEmpty() {
            return this.body() == null && this.cape() == null && this.elytra() == null && this.model() == null;
        }
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<ResolvableProfile>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder name(@Pattern("^[!-~]{0,16}$") final String p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder uuid(final UUID p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addProperty(final ProfileProperty p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder addProperties(final Collection<ProfileProperty> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder skinPatch(final SkinPatch p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder skinPatch(final Consumer<SkinPatchBuilder> p0);
    }
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface SkinPatchBuilder extends DataComponentBuilder<SkinPatch>
    {
        @Contract(value = "_ -> this", mutates = "this")
        SkinPatchBuilder body(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        SkinPatchBuilder cape(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        SkinPatchBuilder elytra(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        SkinPatchBuilder model(final PlayerTextures.SkinModel p0);
    }
}
