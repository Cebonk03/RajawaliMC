// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.util.function.Function;
import net.minecraft.network.PacketListener;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundInteractPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundInteractPacket> STREAM_CODEC;
    private final int entityId;
    private final Action action;
    private final boolean usingSecondaryAction;
    static final Action ATTACK_ACTION;
    
    private ServerboundInteractPacket(final int entityId, final boolean usingSecondaryAction, final Action action) {
        this.entityId = entityId;
        this.action = action;
        this.usingSecondaryAction = usingSecondaryAction;
    }
    
    public static ServerboundInteractPacket createAttackPacket(final Entity entity, final boolean usingSecondaryAction) {
        return new ServerboundInteractPacket(entity.getId(), usingSecondaryAction, ServerboundInteractPacket.ATTACK_ACTION);
    }
    
    public static ServerboundInteractPacket createInteractionPacket(final Entity entity, final boolean usingSecondaryAction, final InteractionHand hand) {
        return new ServerboundInteractPacket(entity.getId(), usingSecondaryAction, new InteractionAction(hand));
    }
    
    public static ServerboundInteractPacket createInteractionPacket(final Entity entity, final boolean usingSecondaryAction, final InteractionHand hand, final Vec3 interactionLocation) {
        return new ServerboundInteractPacket(entity.getId(), usingSecondaryAction, new InteractionAtLocationAction(hand, interactionLocation));
    }
    
    private ServerboundInteractPacket(final FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        final ActionType actionType = buffer.readEnum(ActionType.class);
        this.action = actionType.reader.apply(buffer);
        this.usingSecondaryAction = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeEnum(this.action.getType());
        this.action.write(buffer);
        buffer.writeBoolean(this.usingSecondaryAction);
    }
    
    @Override
    public PacketType<ServerboundInteractPacket> type() {
        return GamePacketTypes.SERVERBOUND_INTERACT;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleInteract(this);
    }
    
    public Entity getTarget(final ServerLevel level) {
        return level.getEntityOrPart(this.entityId);
    }
    
    public boolean isUsingSecondaryAction() {
        return this.usingSecondaryAction;
    }
    
    public boolean isWithinRange(final ServerPlayer player, final AABB aabb, final double range) {
        return (this.action.getType() == ActionType.ATTACK) ? player.isWithinAttackRange(aabb, range) : player.isWithinEntityInteractionRange(aabb, range);
    }
    
    public void dispatch(final Handler handler) {
        this.action.dispatch(handler);
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    public boolean isAttack() {
        return this.action.getType() == ActionType.ATTACK;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundInteractPacket::write, ServerboundInteractPacket::new);
        ATTACK_ACTION = new Action() {
            @Override
            public ActionType getType() {
                return ActionType.ATTACK;
            }
            
            @Override
            public void dispatch(final Handler handler) {
                handler.onAttack();
            }
            
            @Override
            public void write(final FriendlyByteBuf buffer) {
            }
        };
    }
    
    enum ActionType
    {
        INTERACT((Function<FriendlyByteBuf, Action>)InteractionAction::new), 
        ATTACK(buffer -> ServerboundInteractPacket.ATTACK_ACTION), 
        INTERACT_AT((Function<FriendlyByteBuf, Action>)InteractionAtLocationAction::new);
        
        final Function<FriendlyByteBuf, Action> reader;
        
        private ActionType(final Function<FriendlyByteBuf, Action> reader) {
            this.reader = reader;
        }
    }
    
    static class InteractionAction implements Action
    {
        private final InteractionHand hand;
        
        InteractionAction(final InteractionHand hand) {
            this.hand = hand;
        }
        
        private InteractionAction(final FriendlyByteBuf buffer) {
            this.hand = buffer.readEnum(InteractionHand.class);
        }
        
        @Override
        public ActionType getType() {
            return ActionType.INTERACT;
        }
        
        @Override
        public void dispatch(final Handler handler) {
            handler.onInteraction(this.hand);
        }
        
        @Override
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeEnum(this.hand);
        }
    }
    
    static class InteractionAtLocationAction implements Action
    {
        private final InteractionHand hand;
        private final Vec3 location;
        
        InteractionAtLocationAction(final InteractionHand hand, final Vec3 location) {
            this.hand = hand;
            this.location = location;
        }
        
        private InteractionAtLocationAction(final FriendlyByteBuf buffer) {
            this.location = new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
            this.hand = buffer.readEnum(InteractionHand.class);
        }
        
        @Override
        public ActionType getType() {
            return ActionType.INTERACT_AT;
        }
        
        @Override
        public void dispatch(final Handler handler) {
            handler.onInteraction(this.hand, this.location);
        }
        
        @Override
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeFloat((float)this.location.x);
            buffer.writeFloat((float)this.location.y);
            buffer.writeFloat((float)this.location.z);
            buffer.writeEnum(this.hand);
        }
    }
    
    interface Action
    {
        ActionType getType();
        
        void dispatch(final Handler p0);
        
        void write(final FriendlyByteBuf p0);
    }
    
    public interface Handler
    {
        void onInteraction(final InteractionHand p0);
        
        void onInteraction(final InteractionHand p0, final Vec3 p1);
        
        void onAttack();
    }
}
