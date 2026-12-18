// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.async;

import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import java.util.concurrent.BlockingQueue;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "JCToolsBlockingQueue", category = "Core", elementType = "BlockingQueueFactory")
public class JCToolsBlockingQueueFactory<E> implements BlockingQueueFactory<E>
{
    private final JCToolsBlockingQueueFactory.WaitStrategy waitStrategy;
    
    private JCToolsBlockingQueueFactory(final JCToolsBlockingQueueFactory.WaitStrategy waitStrategy) {
        this.waitStrategy = waitStrategy;
    }
    
    @Override
    public BlockingQueue<E> create(final int capacity) {
        return (BlockingQueue<E>)new JCToolsBlockingQueueFactory.MpscBlockingQueue(capacity, this.waitStrategy);
    }
    
    @PluginFactory
    public static <E> JCToolsBlockingQueueFactory<E> createFactory(@PluginAttribute(value = "WaitStrategy", defaultString = "PARK") final JCToolsBlockingQueueFactory.WaitStrategy waitStrategy) {
        return new JCToolsBlockingQueueFactory<E>(waitStrategy);
    }
}
