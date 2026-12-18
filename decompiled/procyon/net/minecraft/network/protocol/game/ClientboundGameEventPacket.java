// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundGameEventPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundGameEventPacket> STREAM_CODEC;
    public static final Type NO_RESPAWN_BLOCK_AVAILABLE;
    public static final Type START_RAINING;
    public static final Type STOP_RAINING;
    public static final Type CHANGE_GAME_MODE;
    public static final Type WIN_GAME;
    public static final Type DEMO_EVENT;
    public static final Type PLAY_ARROW_HIT_SOUND;
    public static final Type RAIN_LEVEL_CHANGE;
    public static final Type THUNDER_LEVEL_CHANGE;
    public static final Type PUFFER_FISH_STING;
    public static final Type GUARDIAN_ELDER_EFFECT;
    public static final Type IMMEDIATE_RESPAWN;
    public static final Type LIMITED_CRAFTING;
    public static final Type LEVEL_CHUNKS_LOAD_START;
    public static final int DEMO_PARAM_INTRO = 0;
    public static final int DEMO_PARAM_HINT_1 = 101;
    public static final int DEMO_PARAM_HINT_2 = 102;
    public static final int DEMO_PARAM_HINT_3 = 103;
    public static final int DEMO_PARAM_HINT_4 = 104;
    private final Type event;
    private final float param;
    
    public ClientboundGameEventPacket(final Type event, final float param) {
        this.event = event;
        this.param = param;
    }
    
    private ClientboundGameEventPacket(final FriendlyByteBuf buffer) {
        this.event = Type.TYPES.get(buffer.readUnsignedByte());
        this.param = buffer.readFloat();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeByte(this.event.id);
        buffer.writeFloat(this.param);
    }
    
    @Override
    public PacketType<ClientboundGameEventPacket> type() {
        return GamePacketTypes.CLIENTBOUND_GAME_EVENT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleGameEvent(this);
    }
    
    public Type getEvent() {
        return this.event;
    }
    
    public float getParam() {
        return this.param;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundGameEventPacket::write, ClientboundGameEventPacket::new);
        NO_RESPAWN_BLOCK_AVAILABLE = new Type(0);
        START_RAINING = new Type(1);
        STOP_RAINING = new Type(2);
        CHANGE_GAME_MODE = new Type(3);
        WIN_GAME = new Type(4);
        DEMO_EVENT = new Type(5);
        PLAY_ARROW_HIT_SOUND = new Type(6);
        RAIN_LEVEL_CHANGE = new Type(7);
        THUNDER_LEVEL_CHANGE = new Type(8);
        PUFFER_FISH_STING = new Type(9);
        GUARDIAN_ELDER_EFFECT = new Type(10);
        IMMEDIATE_RESPAWN = new Type(11);
        LIMITED_CRAFTING = new Type(12);
        LEVEL_CHUNKS_LOAD_START = new Type(13);
    }
    
    public static class Type
    {
        static final Int2ObjectMap<Type> TYPES;
        final int id;
        
        public Type(final int id) {
            this.id = id;
            Type.TYPES.put(id, this);
        }
        
        static {
            TYPES = new Int2ObjectOpenHashMap<Type>();
        }
    }
}
