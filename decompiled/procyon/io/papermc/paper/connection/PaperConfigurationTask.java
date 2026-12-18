// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandler;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import net.minecraft.server.network.ConfigurationTask;

public class PaperConfigurationTask implements ConfigurationTask
{
    private static final Logger LOGGER;
    public static final ExecutorService CONFIGURATION_POOL;
    public static final Type TYPE;
    private final ServerConfigurationPacketListenerImpl packetListener;
    
    public PaperConfigurationTask(final ServerConfigurationPacketListenerImpl packetListener) {
        this.packetListener = packetListener;
    }
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        if (AsyncPlayerConnectionConfigureEvent.getHandlerList().getRegisteredListeners().length == 0) {
            this.packetListener.finishCurrentTask(PaperConfigurationTask.TYPE);
            return;
        }
        PaperConfigurationTask.CONFIGURATION_POOL.execute(() -> {
            final AsyncPlayerConnectionConfigureEvent event = new AsyncPlayerConnectionConfigureEvent(this.packetListener.paperConnection);
            event.callEvent();
            this.packetListener.finishCurrentTask(PaperConfigurationTask.TYPE);
        });
    }
    
    @Override
    public Type type() {
        return PaperConfigurationTask.TYPE;
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        CONFIGURATION_POOL = Executors.newCachedThreadPool(new ThreadFactoryBuilder().setNameFormat("Configuration Thread #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(PaperConfigurationTask.LOGGER)).build());
        TYPE = new Type("paper_event_handling");
    }
}
