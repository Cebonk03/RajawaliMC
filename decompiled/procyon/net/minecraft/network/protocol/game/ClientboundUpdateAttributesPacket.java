// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.util.function.IntFunction;
import java.util.ArrayList;
import net.minecraft.resources.Identifier;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.Iterator;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.universeprojects.config.UniverseConfig;
import com.google.common.collect.Lists;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Collection;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundUpdateAttributesPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateAttributesPacket> STREAM_CODEC;
    private final int entityId;
    private final List<AttributeSnapshot> attributes;
    
    public ClientboundUpdateAttributesPacket(final int entityId, final Collection<AttributeInstance> attributes) {
        this.entityId = entityId;
        this.attributes = (List<AttributeSnapshot>)Lists.newArrayList();
        for (final AttributeInstance attributeInstance : attributes) {
            if (attributeInstance == null) {
                continue;
            }
            if (UniverseConfig.disableHitDelay && attributeInstance.getAttribute().is(Attributes.ATTACK_SPEED)) {
                this.attributes.add(new AttributeSnapshot(attributeInstance.getAttribute(), 20.0, (Collection<AttributeModifier>)Set.of()));
            }
            else {
                this.attributes.add(new AttributeSnapshot(attributeInstance.getAttribute(), attributeInstance.getBaseValue(), attributeInstance.getModifiers()));
            }
        }
    }
    
    private ClientboundUpdateAttributesPacket(final int entityId, final List<AttributeSnapshot> attributes) {
        this.entityId = entityId;
        this.attributes = attributes;
    }
    
    @Override
    public PacketType<ClientboundUpdateAttributesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_UPDATE_ATTRIBUTES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleUpdateAttributes(this);
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    public List<AttributeSnapshot> getValues() {
        return this.attributes;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundUpdateAttributesPacket::getEntityId, (StreamCodec<? super RegistryFriendlyByteBuf, List>)AttributeSnapshot.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, AttributeSnapshot, T2>)ByteBufCodecs.list()), ClientboundUpdateAttributesPacket::getValues, ClientboundUpdateAttributesPacket::new);
    }
    
    record AttributeSnapshot(Holder<Attribute> attribute, double base, Collection<AttributeModifier> modifiers) {
        public static final StreamCodec<ByteBuf, AttributeModifier> MODIFIER_STREAM_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, AttributeSnapshot> STREAM_CODEC;
        
        static {
            MODIFIER_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Identifier>)Identifier.STREAM_CODEC, AttributeModifier::id, (StreamCodec<? super ByteBuf, Double>)ByteBufCodecs.DOUBLE, AttributeModifier::amount, (StreamCodec<? super ByteBuf, AttributeModifier.Operation>)AttributeModifier.Operation.STREAM_CODEC, AttributeModifier::operation, AttributeModifier::new);
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Attribute>>)Attribute.STREAM_CODEC, AttributeSnapshot::attribute, (StreamCodec<? super RegistryFriendlyByteBuf, Double>)ByteBufCodecs.DOUBLE, AttributeSnapshot::base, (StreamCodec<? super RegistryFriendlyByteBuf, Collection>)AttributeSnapshot.MODIFIER_STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, AttributeModifier, T3>)ByteBufCodecs.collection((IntFunction<O>)ArrayList::new)), AttributeSnapshot::modifiers, AttributeSnapshot::new);
        }
    }
}
