// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundMerchantOffersPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMerchantOffersPacket> STREAM_CODEC;
    private final int containerId;
    private final MerchantOffers offers;
    private final int villagerLevel;
    private final int villagerXp;
    private final boolean showProgress;
    private final boolean canRestock;
    
    public ClientboundMerchantOffersPacket(final int containerId, final MerchantOffers offers, final int villagerLevel, final int villagerXp, final boolean showProgress, final boolean canRestock) {
        this.containerId = containerId;
        this.offers = offers.copy();
        this.villagerLevel = villagerLevel;
        this.villagerXp = villagerXp;
        this.showProgress = showProgress;
        this.canRestock = canRestock;
    }
    
    private ClientboundMerchantOffersPacket(final RegistryFriendlyByteBuf buffer) {
        this.containerId = buffer.readContainerId();
        this.offers = MerchantOffers.STREAM_CODEC.decode(buffer);
        this.villagerLevel = buffer.readVarInt();
        this.villagerXp = buffer.readVarInt();
        this.showProgress = buffer.readBoolean();
        this.canRestock = buffer.readBoolean();
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
        MerchantOffers.STREAM_CODEC.encode(buffer, this.offers);
        buffer.writeVarInt(this.villagerLevel);
        buffer.writeVarInt(this.villagerXp);
        buffer.writeBoolean(this.showProgress);
        buffer.writeBoolean(this.canRestock);
    }
    
    @Override
    public PacketType<ClientboundMerchantOffersPacket> type() {
        return GamePacketTypes.CLIENTBOUND_MERCHANT_OFFERS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMerchantOffers(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    public MerchantOffers getOffers() {
        return this.offers;
    }
    
    public int getVillagerLevel() {
        return this.villagerLevel;
    }
    
    public int getVillagerXp() {
        return this.villagerXp;
    }
    
    public boolean showProgress() {
        return this.showProgress;
    }
    
    public boolean canRestock() {
        return this.canRestock;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundMerchantOffersPacket::write, ClientboundMerchantOffersPacket::new);
    }
}
