// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.ConnectionProtocol;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.ProtocolInfo;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class PacketReport implements DataProvider
{
    private final PackOutput output;
    
    public PacketReport(final PackOutput output) {
        this.output = output;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("packets.json");
        return DataProvider.saveStable(output, this.serializePackets(), path);
    }
    
    private JsonElement serializePackets() {
        final JsonObject jsonObject = new JsonObject();
        Stream.of(new ProtocolInfo.DetailsProvider[] { HandshakeProtocols.SERVERBOUND_TEMPLATE, StatusProtocols.CLIENTBOUND_TEMPLATE, StatusProtocols.SERVERBOUND_TEMPLATE, LoginProtocols.CLIENTBOUND_TEMPLATE, LoginProtocols.SERVERBOUND_TEMPLATE, ConfigurationProtocols.CLIENTBOUND_TEMPLATE, ConfigurationProtocols.SERVERBOUND_TEMPLATE, GameProtocols.CLIENTBOUND_TEMPLATE, GameProtocols.SERVERBOUND_TEMPLATE }).map((Function<? super ProtocolInfo.DetailsProvider, ?>)ProtocolInfo.DetailsProvider::details).collect((Collector<? super Object, ?, Map<Object, List<? super Object>>>)Collectors.groupingBy((Function<? super Object, ?>)ProtocolInfo.Details::id)).forEach((connectionProtocol, list) -> {
            final JsonObject jsonObject2 = new JsonObject();
            jsonObject.add(connectionProtocol.id(), jsonObject2);
            list.forEach(details -> {
                final JsonObject jsonObject3 = new JsonObject();
                jsonObject1.add(details.flow().id(), jsonObject3);
                details.listPackets((packetType, index) -> {
                    final JsonObject jsonObject4 = new JsonObject();
                    jsonObject4.addProperty("protocol_id", index);
                    jsonObject2.add(packetType.id().toString(), jsonObject4);
                });
            });
            return;
        });
        return jsonObject;
    }
    
    @Override
    public String getName() {
        return "Packet Report";
    }
}
