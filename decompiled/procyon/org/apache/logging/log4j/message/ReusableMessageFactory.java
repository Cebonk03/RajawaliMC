// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.message;

import org.apache.logging.log4j.util.PerformanceSensitive;
import java.io.Serializable;

@PerformanceSensitive({ "allocation" })
public final class ReusableMessageFactory implements MessageFactory2, Serializable
{
    public static final ReusableMessageFactory INSTANCE;
    private static final long serialVersionUID = 1L;
    private final transient ThreadLocal<ReusableParameterizedMessage> threadLocalParameterized;
    private final transient ThreadLocal<ReusableSimpleMessage> threadLocalSimpleMessage;
    private final transient ThreadLocal<ReusableObjectMessage> threadLocalObjectMessage;
    
    public ReusableMessageFactory() {
        this.threadLocalParameterized = new ThreadLocal<ReusableParameterizedMessage>();
        this.threadLocalSimpleMessage = new ThreadLocal<ReusableSimpleMessage>();
        this.threadLocalObjectMessage = new ThreadLocal<ReusableObjectMessage>();
    }
    
    private ReusableParameterizedMessage getParameterized() {
        ReusableParameterizedMessage result = this.threadLocalParameterized.get();
        if (result == null) {
            result = new ReusableParameterizedMessage();
            this.threadLocalParameterized.set(result);
        }
        return result.reserved ? new ReusableParameterizedMessage().reserve() : result.reserve();
    }
    
    private ReusableSimpleMessage getSimple() {
        ReusableSimpleMessage result = this.threadLocalSimpleMessage.get();
        if (result == null) {
            result = new ReusableSimpleMessage();
            this.threadLocalSimpleMessage.set(result);
        }
        return result;
    }
    
    private ReusableObjectMessage getObject() {
        ReusableObjectMessage result = this.threadLocalObjectMessage.get();
        if (result == null) {
            result = new ReusableObjectMessage();
            this.threadLocalObjectMessage.set(result);
        }
        return result;
    }
    
    public static void release(final Message message) {
        if (message instanceof Clearable) {
            ((Clearable)message).clear();
        }
    }
    
    @Override
    public Message newMessage(final CharSequence charSequence) {
        final ReusableSimpleMessage result = this.getSimple();
        result.set(charSequence);
        return result;
    }
    
    @Override
    public Message newMessage(final String message, final Object... params) {
        return this.getParameterized().set(message, params);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0) {
        return this.getParameterized().set(message, p0);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1) {
        return this.getParameterized().set(message, p0, p1);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2) {
        return this.getParameterized().set(message, p0, p1, p2);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3) {
        return this.getParameterized().set(message, p0, p1, p2, p3);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4, p5);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4, p5, p6);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4, p5, p6, p7);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7, final Object p8) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }
    
    @Override
    public Message newMessage(final String message, final Object p0, final Object p1, final Object p2, final Object p3, final Object p4, final Object p5, final Object p6, final Object p7, final Object p8, final Object p9) {
        return this.getParameterized().set(message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
    }
    
    @Override
    public Message newMessage(final String message) {
        final ReusableSimpleMessage result = this.getSimple();
        result.set(message);
        return result;
    }
    
    @Override
    public Message newMessage(final Object message) {
        final ReusableObjectMessage result = this.getObject();
        result.set(message);
        return (Message)result;
    }
    
    private Object writeReplace() {
        return new ReusableMessageFactory.SerializationProxy((ReusableMessageFactory.ReusableMessageFactory$1)null);
    }
    
    static {
        INSTANCE = new ReusableMessageFactory();
    }
}
