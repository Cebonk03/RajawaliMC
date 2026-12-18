// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.internal.shaded.org.jctools.queues;

public interface MessagePassingQueue<T>
{
    public static final int UNBOUNDED_CAPACITY = -1;
    
    boolean offer(final T p0);
    
    T poll();
    
    T peek();
    
    int size();
    
    void clear();
    
    boolean isEmpty();
    
    int capacity();
    
    boolean relaxedOffer(final T p0);
    
    T relaxedPoll();
    
    T relaxedPeek();
    
    int drain(final MessagePassingQueue.Consumer<T> p0, final int p1);
    
    int fill(final MessagePassingQueue.Supplier<T> p0, final int p1);
    
    int drain(final MessagePassingQueue.Consumer<T> p0);
    
    int fill(final MessagePassingQueue.Supplier<T> p0);
    
    void drain(final MessagePassingQueue.Consumer<T> p0, final MessagePassingQueue.WaitStrategy p1, final MessagePassingQueue.ExitCondition p2);
    
    void fill(final MessagePassingQueue.Supplier<T> p0, final MessagePassingQueue.WaitStrategy p1, final MessagePassingQueue.ExitCondition p2);
}
