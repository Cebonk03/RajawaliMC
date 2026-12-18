// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Optional;
import net.minecraft.world.item.crafting.display.SlotDisplay;

record SelectableRecipe<T extends Recipe<?>>(SlotDisplay optionDisplay, Optional<RecipeHolder<T>> recipe) {
    public static <T extends Recipe<?>> StreamCodec<RegistryFriendlyByteBuf, SelectableRecipe<T>> noRecipeCodec() {
        return StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, SelectableRecipe::optionDisplay, display -> new SelectableRecipe(display, Optional.empty()));
    }
    
    record SingleInputEntry<T extends Recipe<?>>(Ingredient input, SelectableRecipe<T> recipe) {
        public static <T extends Recipe<?>> StreamCodec<RegistryFriendlyByteBuf, SingleInputEntry<T>> noRecipeCodec() {
            return (StreamCodec<RegistryFriendlyByteBuf, SingleInputEntry<T>>)StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, SingleInputEntry::input, (StreamCodec<? super RegistryFriendlyByteBuf, SelectableRecipe<Recipe>>)SelectableRecipe.noRecipeCodec(), SingleInputEntry::recipe, SingleInputEntry::new);
        }
    }
    
    record SingleInputSet<T extends Recipe<?>>(List<SingleInputEntry<T>> entries) {
        public static <T extends Recipe<?>> SingleInputSet<T> empty() {
            return new SingleInputSet<T>(List.of());
        }
        
        public static <T extends Recipe<?>> StreamCodec<RegistryFriendlyByteBuf, SingleInputSet<T>> noRecipeCodec() {
            return (StreamCodec<RegistryFriendlyByteBuf, SingleInputSet<T>>)StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)SingleInputEntry.noRecipeCodec().apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, SingleInputEntry<Recipe>, T1>)ByteBufCodecs.list()), SingleInputSet::entries, SingleInputSet::new);
        }
        
        public boolean acceptsInput(final ItemStack stack) {
            return this.entries.stream().anyMatch(entry -> entry.input.test(stack));
        }
        
        public SingleInputSet<T> selectByInput(final ItemStack stack) {
            return new SingleInputSet<T>(this.entries.stream().filter(entry -> entry.input.test(stack)).toList());
        }
        
        public boolean isEmpty() {
            return this.entries.isEmpty();
        }
        
        public int size() {
            return this.entries.size();
        }
    }
}
