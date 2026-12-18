// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.world.item.crafting.Recipe;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import java.util.HashMap;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.network.protocol.Packet;

record ClientboundUpdateRecipesPacket(Map<ResourceKey<RecipePropertySet>, RecipePropertySet> itemSets, SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateRecipesPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundUpdateRecipesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_UPDATE_RECIPES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleUpdateRecipes(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map((IntFunction<? extends Map>)HashMap::new, (StreamCodec<? super RegistryFriendlyByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)RecipePropertySet.TYPE_KEY), (StreamCodec<? super RegistryFriendlyByteBuf, RecipePropertySet>)RecipePropertySet.STREAM_CODEC), ClientboundUpdateRecipesPacket::itemSets, (StreamCodec<? super RegistryFriendlyByteBuf, SelectableRecipe.SingleInputSet<Recipe>>)SelectableRecipe.SingleInputSet.noRecipeCodec(), ClientboundUpdateRecipesPacket::stonecutterRecipes, ClientboundUpdateRecipesPacket::new);
    }
}
