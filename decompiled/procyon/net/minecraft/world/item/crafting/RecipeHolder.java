// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;

record RecipeHolder<T extends Recipe<?>>(ResourceKey<Recipe<?>> id, T value) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> STREAM_CODEC;
    
    public final org.bukkit.inventory.Recipe toBukkitRecipe() {
        return this.value.toBukkitRecipe(CraftNamespacedKey.fromMinecraft(this.id.identifier()));
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof RecipeHolder) {
                final RecipeHolder<?> recipeHolder = (RecipeHolder<?>)other;
                if (this.id == recipeHolder.id) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
    
    @Override
    public String toString() {
        return this.id.toString();
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.RECIPE), RecipeHolder::id, (StreamCodec<? super RegistryFriendlyByteBuf, Recipe<?>>)Recipe.STREAM_CODEC, RecipeHolder::value, RecipeHolder::new);
    }
}
