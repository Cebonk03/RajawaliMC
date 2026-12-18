// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.monitoring.jmx;

import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import java.util.function.Predicate;
import java.util.List;
import java.util.Objects;
import java.util.Arrays;
import javax.management.AttributeList;
import javax.management.Attribute;
import javax.management.JMException;
import javax.management.MalformedObjectNameException;
import javax.management.NotCompliantMBeanException;
import javax.management.MBeanRegistrationException;
import javax.management.InstanceAlreadyExistsException;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import javax.management.MBeanOperationInfo;
import javax.management.MBeanConstructorInfo;
import javax.management.MBeanNotificationInfo;
import javax.management.MBeanAttributeInfo;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.Map;
import javax.management.MBeanInfo;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import javax.management.DynamicMBean;

public final class MinecraftServerStatistics implements DynamicMBean
{
    private static final Logger LOGGER;
    private final MinecraftServer server;
    private final MBeanInfo mBeanInfo;
    private final Map<String, AttributeDescription> attributeDescriptionByName;
    
    private MinecraftServerStatistics(final MinecraftServer server) {
        this.attributeDescriptionByName = Stream.of(new AttributeDescription[] { new AttributeDescription("tickTimes", (Supplier<Object>)this::getTickTimes, "Historical tick times (ms)", long[].class), new AttributeDescription("averageTickTime", (Supplier<Object>)this::getAverageTickTime, "Current average tick time (ms)", Long.TYPE) }).collect(Collectors.toMap(attributeDescription -> attributeDescription.name, (Function<? super AttributeDescription, ? extends AttributeDescription>)Function.identity()));
        this.server = server;
        final MBeanAttributeInfo[] mBeanAttributeInfos = this.attributeDescriptionByName.values().stream().map((Function<? super AttributeDescription, ?>)AttributeDescription::asMBeanAttributeInfo).toArray(MBeanAttributeInfo[]::new);
        this.mBeanInfo = new MBeanInfo(MinecraftServerStatistics.class.getSimpleName(), "metrics for dedicated server", mBeanAttributeInfos, null, null, new MBeanNotificationInfo[0]);
    }
    
    public static void registerJmxMonitoring(final MinecraftServer server) {
        try {
            ManagementFactory.getPlatformMBeanServer().registerMBean(new MinecraftServerStatistics(server), new ObjectName("net.minecraft.server:type=Server"));
        }
        catch (final InstanceAlreadyExistsException | MBeanRegistrationException | NotCompliantMBeanException | MalformedObjectNameException var2) {
            MinecraftServerStatistics.LOGGER.warn("Failed to initialise server as JMX bean", var2);
        }
    }
    
    private float getAverageTickTime() {
        return this.server.getCurrentSmoothedTickTime();
    }
    
    private long[] getTickTimes() {
        return this.server.getTickTimesNanos();
    }
    
    @Override
    public Object getAttribute(final String name) {
        final AttributeDescription attributeDescription = this.attributeDescriptionByName.get(name);
        return (attributeDescription == null) ? null : attributeDescription.getter.get();
    }
    
    @Override
    public void setAttribute(final Attribute attribute) {
    }
    
    @Override
    public AttributeList getAttributes(final String[] attributes) {
        final Stream<String> stream = Arrays.stream(attributes);
        final Map<String, AttributeDescription> attributeDescriptionByName = this.attributeDescriptionByName;
        Objects.requireNonNull(attributeDescriptionByName);
        final List<Attribute> list = stream.map((Function<? super String, ?>)attributeDescriptionByName::get).filter(Objects::nonNull).map(attributeDescription -> new Attribute(attributeDescription.name, attributeDescription.getter.get())).collect((Collector<? super Object, ?, List<Attribute>>)Collectors.toList());
        return new AttributeList(list);
    }
    
    @Override
    public AttributeList setAttributes(final AttributeList attributes) {
        return new AttributeList();
    }
    
    @Override
    public Object invoke(final String actionName, final Object[] params, final String[] signature) {
        return null;
    }
    
    @Override
    public MBeanInfo getMBeanInfo() {
        return this.mBeanInfo;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static final class AttributeDescription
    {
        final String name;
        final Supplier<Object> getter;
        private final String description;
        private final Class<?> type;
        
        AttributeDescription(final String name, final Supplier<Object> getter, final String description, final Class<?> type) {
            this.name = name;
            this.getter = getter;
            this.description = description;
            this.type = type;
        }
        
        private MBeanAttributeInfo asMBeanAttributeInfo() {
            return new MBeanAttributeInfo(this.name, this.type.getSimpleName(), this.description, true, false, false);
        }
    }
}
