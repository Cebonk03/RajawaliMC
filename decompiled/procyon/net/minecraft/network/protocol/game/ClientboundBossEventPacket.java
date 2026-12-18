// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Component;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.BossEvent;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundBossEventPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBossEventPacket> STREAM_CODEC;
    private static final int FLAG_DARKEN = 1;
    private static final int FLAG_MUSIC = 2;
    private static final int FLAG_FOG = 4;
    private final UUID id;
    private final Operation operation;
    static final Operation REMOVE_OPERATION;
    
    private ClientboundBossEventPacket(final UUID id, final Operation operation) {
        this.id = id;
        this.operation = operation;
    }
    
    private ClientboundBossEventPacket(final RegistryFriendlyByteBuf buffer) {
        this.id = buffer.readUUID();
        final OperationType operationType = buffer.readEnum(OperationType.class);
        this.operation = operationType.reader.decode(buffer);
    }
    
    public static ClientboundBossEventPacket createAddPacket(final BossEvent event) {
        return new ClientboundBossEventPacket(event.getId(), new AddOperation(event));
    }
    
    public static ClientboundBossEventPacket createRemovePacket(final UUID id) {
        return new ClientboundBossEventPacket(id, ClientboundBossEventPacket.REMOVE_OPERATION);
    }
    
    public static ClientboundBossEventPacket createUpdateProgressPacket(final BossEvent event) {
        return new ClientboundBossEventPacket(event.getId(), new UpdateProgressOperation(event.getProgress()));
    }
    
    public static ClientboundBossEventPacket createUpdateNamePacket(final BossEvent event) {
        return new ClientboundBossEventPacket(event.getId(), new UpdateNameOperation(event.getName()));
    }
    
    public static ClientboundBossEventPacket createUpdateStylePacket(final BossEvent event) {
        return new ClientboundBossEventPacket(event.getId(), new UpdateStyleOperation(event.getColor(), event.getOverlay()));
    }
    
    public static ClientboundBossEventPacket createUpdatePropertiesPacket(final BossEvent event) {
        return new ClientboundBossEventPacket(event.getId(), new UpdatePropertiesOperation(event.shouldDarkenScreen(), event.shouldPlayBossMusic(), event.shouldCreateWorldFog()));
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(this.id);
        buffer.writeEnum(this.operation.getType());
        this.operation.write(buffer);
    }
    
    static int encodeProperties(final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
        int i = 0;
        if (darkenScreen) {
            i |= 0x1;
        }
        if (playMusic) {
            i |= 0x2;
        }
        if (createWorldFog) {
            i |= 0x4;
        }
        return i;
    }
    
    @Override
    public PacketType<ClientboundBossEventPacket> type() {
        return GamePacketTypes.CLIENTBOUND_BOSS_EVENT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBossUpdate(this);
    }
    
    public void dispatch(final Handler handler) {
        this.operation.dispatch(this.id, handler);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundBossEventPacket::write, ClientboundBossEventPacket::new);
        REMOVE_OPERATION = new Operation() {
            @Override
            public OperationType getType() {
                return OperationType.REMOVE;
            }
            
            @Override
            public void dispatch(final UUID id, final Handler handler) {
                handler.remove(id);
            }
            
            @Override
            public void write(final RegistryFriendlyByteBuf buffer) {
            }
        };
    }
    
    static class AddOperation implements Operation
    {
        private final Component name;
        private final float progress;
        private final BossEvent.BossBarColor color;
        private final BossEvent.BossBarOverlay overlay;
        private final boolean darkenScreen;
        private final boolean playMusic;
        private final boolean createWorldFog;
        
        AddOperation(final BossEvent event) {
            this.name = event.getName();
            this.progress = event.getProgress();
            this.color = event.getColor();
            this.overlay = event.getOverlay();
            this.darkenScreen = event.shouldDarkenScreen();
            this.playMusic = event.shouldPlayBossMusic();
            this.createWorldFog = event.shouldCreateWorldFog();
        }
        
        private AddOperation(final RegistryFriendlyByteBuf buffer) {
            this.name = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
            this.progress = buffer.readFloat();
            this.color = buffer.readEnum(BossEvent.BossBarColor.class);
            this.overlay = buffer.readEnum(BossEvent.BossBarOverlay.class);
            final int unsignedByte = buffer.readUnsignedByte();
            this.darkenScreen = ((unsignedByte & 0x1) > 0);
            this.playMusic = ((unsignedByte & 0x2) > 0);
            this.createWorldFog = ((unsignedByte & 0x4) > 0);
        }
        
        @Override
        public OperationType getType() {
            return OperationType.ADD;
        }
        
        @Override
        public void dispatch(final UUID id, final Handler handler) {
            handler.add(id, this.name, this.progress, this.color, this.overlay, this.darkenScreen, this.playMusic, this.createWorldFog);
        }
        
        @Override
        public void write(final RegistryFriendlyByteBuf buffer) {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.name);
            buffer.writeFloat(this.progress);
            buffer.writeEnum(this.color);
            buffer.writeEnum(this.overlay);
            buffer.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
        }
    }
    
    public interface Handler
    {
        default void add(final UUID id, final Component name, final float progress, final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay, final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
        }
        
        default void remove(final UUID id) {
        }
        
        default void updateProgress(final UUID id, final float progress) {
        }
        
        default void updateName(final UUID id, final Component name) {
        }
        
        default void updateStyle(final UUID id, final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay) {
        }
        
        default void updateProperties(final UUID id, final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
        }
    }
    
    enum OperationType
    {
        ADD((StreamDecoder<RegistryFriendlyByteBuf, Operation>)AddOperation::new), 
        REMOVE(buffer -> ClientboundBossEventPacket.REMOVE_OPERATION), 
        UPDATE_PROGRESS((StreamDecoder<RegistryFriendlyByteBuf, Operation>)UpdateProgressOperation::new), 
        UPDATE_NAME((StreamDecoder<RegistryFriendlyByteBuf, Operation>)UpdateNameOperation::new), 
        UPDATE_STYLE((StreamDecoder<RegistryFriendlyByteBuf, Operation>)UpdateStyleOperation::new), 
        UPDATE_PROPERTIES((StreamDecoder<RegistryFriendlyByteBuf, Operation>)UpdatePropertiesOperation::new);
        
        final StreamDecoder<RegistryFriendlyByteBuf, Operation> reader;
        
        private OperationType(final StreamDecoder<RegistryFriendlyByteBuf, Operation> reader) {
            this.reader = reader;
        }
    }
    
    record UpdateNameOperation(Component name) implements Operation {
        private UpdateNameOperation(final RegistryFriendlyByteBuf name) {
            this(ComponentSerialization.TRUSTED_STREAM_CODEC.decode(name));
        }
        
        @Override
        public OperationType getType() {
            return OperationType.UPDATE_NAME;
        }
        
        @Override
        public void dispatch(final UUID id, final Handler handler) {
            handler.updateName(id, this.name);
        }
        
        @Override
        public void write(final RegistryFriendlyByteBuf buffer) {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.name);
        }
    }
    
    record UpdateProgressOperation(float progress) implements Operation {
        private UpdateProgressOperation(final RegistryFriendlyByteBuf progress) {
            this(progress.readFloat());
        }
        
        @Override
        public OperationType getType() {
            return OperationType.UPDATE_PROGRESS;
        }
        
        @Override
        public void dispatch(final UUID id, final Handler handler) {
            handler.updateProgress(id, this.progress);
        }
        
        @Override
        public void write(final RegistryFriendlyByteBuf buffer) {
            buffer.writeFloat(this.progress);
        }
    }
    
    static class UpdatePropertiesOperation implements Operation
    {
        private final boolean darkenScreen;
        private final boolean playMusic;
        private final boolean createWorldFog;
        
        UpdatePropertiesOperation(final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
            this.darkenScreen = darkenScreen;
            this.playMusic = playMusic;
            this.createWorldFog = createWorldFog;
        }
        
        private UpdatePropertiesOperation(final RegistryFriendlyByteBuf buffer) {
            final int unsignedByte = buffer.readUnsignedByte();
            this.darkenScreen = ((unsignedByte & 0x1) > 0);
            this.playMusic = ((unsignedByte & 0x2) > 0);
            this.createWorldFog = ((unsignedByte & 0x4) > 0);
        }
        
        @Override
        public OperationType getType() {
            return OperationType.UPDATE_PROPERTIES;
        }
        
        @Override
        public void dispatch(final UUID id, final Handler handler) {
            handler.updateProperties(id, this.darkenScreen, this.playMusic, this.createWorldFog);
        }
        
        @Override
        public void write(final RegistryFriendlyByteBuf buffer) {
            buffer.writeByte(ClientboundBossEventPacket.encodeProperties(this.darkenScreen, this.playMusic, this.createWorldFog));
        }
    }
    
    static class UpdateStyleOperation implements Operation
    {
        private final BossEvent.BossBarColor color;
        private final BossEvent.BossBarOverlay overlay;
        
        UpdateStyleOperation(final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay) {
            this.color = color;
            this.overlay = overlay;
        }
        
        private UpdateStyleOperation(final RegistryFriendlyByteBuf buffer) {
            this.color = buffer.readEnum(BossEvent.BossBarColor.class);
            this.overlay = buffer.readEnum(BossEvent.BossBarOverlay.class);
        }
        
        @Override
        public OperationType getType() {
            return OperationType.UPDATE_STYLE;
        }
        
        @Override
        public void dispatch(final UUID id, final Handler handler) {
            handler.updateStyle(id, this.color, this.overlay);
        }
        
        @Override
        public void write(final RegistryFriendlyByteBuf buffer) {
            buffer.writeEnum(this.color);
            buffer.writeEnum(this.overlay);
        }
    }
    
    interface Operation
    {
        OperationType getType();
        
        void dispatch(final UUID p0, final Handler p1);
        
        void write(final RegistryFriendlyByteBuf p0);
    }
}
