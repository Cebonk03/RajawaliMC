// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.serializer;

import java.lang.reflect.Field;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import io.leangen.geantyref.GenericTypeReflector;
import net.minecraft.network.protocol.PacketFlow;
import java.lang.reflect.ParameterizedType;
import net.minecraft.network.protocol.PacketType;
import java.lang.reflect.Modifier;
import com.google.common.collect.ImmutableMap;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.cookie.CookiePacketTypes;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.configuration.ConfigurationPacketTypes;
import net.minecraft.network.protocol.login.LoginPacketTypes;
import net.minecraft.network.protocol.status.StatusPacketTypes;
import net.minecraft.network.protocol.handshake.HandshakePacketTypes;
import net.minecraft.network.protocol.ping.PingPacketTypes;
import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import net.minecraft.resources.Identifier;
import java.util.Map;
import java.util.Set;
import io.leangen.geantyref.TypeToken;
import org.slf4j.Logger;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public final class ServerboundPacketClassSerializer extends ScalarSerializer<Class<? extends Packet<?>>>
{
    private static final Logger LOGGER;
    private static final TypeToken<Class<? extends Packet<?>>> TYPE;
    static final Set<Class<?>> PACKET_CLASS_HOLDERS;
    private static final Map<Identifier, PacketInfo> ID_TO_INFO;
    private static final Map<Class<?>, PacketInfo> CLASS_TO_INFO;
    
    public ServerboundPacketClassSerializer() {
        super((TypeToken)ServerboundPacketClassSerializer.TYPE);
    }
    
    public Class<? extends Packet<?>> deserialize(final Type type, final Object obj) throws SerializationException {
        final Identifier location = Identifier.tryParse(obj.toString());
        if (location == null) {
            throw new SerializationException((Type)Identifier.class, "Could not deserialize a packet from " + String.valueOf(obj));
        }
        final PacketInfo info = ServerboundPacketClassSerializer.ID_TO_INFO.get(location);
        if (info == null) {
            throw new SerializationException("Could not deserialize a packet from " + String.valueOf(obj));
        }
        return info.packetClass();
    }
    
    protected Object serialize(final Class<? extends Packet<?>> packetClass, final Predicate<Class<?>> typeSupported) {
        final PacketInfo info = ServerboundPacketClassSerializer.CLASS_TO_INFO.get(packetClass);
        if (info == null) {
            ServerboundPacketClassSerializer.LOGGER.error("Could not serialize {} into a packet identifier", packetClass);
            return null;
        }
        return info.type().id().toString();
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        TYPE = new TypeToken<Class<? extends Packet<?>>>() {};
        PACKET_CLASS_HOLDERS = Set.of(PingPacketTypes.class, (Class<PingPacketTypes>)HandshakePacketTypes.class, (Class<PingPacketTypes>)StatusPacketTypes.class, (Class<PingPacketTypes>)LoginPacketTypes.class, (Class<PingPacketTypes>)ConfigurationPacketTypes.class, (Class<PingPacketTypes>)CommonPacketTypes.class, (Class<PingPacketTypes>)CookiePacketTypes.class, (Class<PingPacketTypes>)GamePacketTypes.class);
        try {
            final ImmutableMap.Builder<Identifier, PacketInfo> idBuilder = ImmutableMap.builder();
            final ImmutableMap.Builder<Class<?>, PacketInfo> classBuilder = ImmutableMap.builder();
            for (final Class<?> holder : ServerboundPacketClassSerializer.PACKET_CLASS_HOLDERS) {
                for (final Field field : holder.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) && Modifier.isFinal(field.getModifiers())) {
                        if (field.getType().equals(PacketType.class)) {
                            final Type genericType = field.getGenericType();
                            if (!(genericType instanceof ParameterizedType)) {
                                throw new RuntimeException("Unexpected generic type: " + String.valueOf(genericType));
                            }
                            final ParameterizedType parameterizedType = (ParameterizedType)genericType;
                            final PacketType<?> type = (PacketType<?>)field.get(null);
                            if (type.flow() == PacketFlow.SERVERBOUND) {
                                final Class<?> packetClass = GenericTypeReflector.erase(parameterizedType.getActualTypeArguments()[0]);
                                final PacketInfo info = new PacketInfo(packetClass.asSubclass(Packet.class), type);
                                idBuilder.put(type.id(), info);
                                classBuilder.put(packetClass, info);
                            }
                        }
                    }
                }
            }
            ID_TO_INFO = idBuilder.buildOrThrow();
            CLASS_TO_INFO = classBuilder.buildOrThrow();
            Preconditions.checkState(ServerboundPacketClassSerializer.ID_TO_INFO.size() == 75, (Object)"Packet class map must have 75 entries");
        }
        catch (final ReflectiveOperationException e) {
            throw new RuntimeException("Could not create packet class map", e);
        }
    }
    
    record PacketInfo(Class<? extends Packet> clazz, PacketType<?> type) {
        public Class<? extends Packet<?>> packetClass() {
            return this.clazz;
        }
    }
}
