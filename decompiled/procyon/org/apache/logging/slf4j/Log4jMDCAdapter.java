// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.slf4j;

import java.util.Collection;
import java.util.function.Supplier;
import java.util.HashMap;
import org.apache.logging.log4j.status.StatusLogger;
import java.util.function.Consumer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Map;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.Logger;
import org.slf4j.spi.MDCAdapter;

public class Log4jMDCAdapter implements MDCAdapter
{
    private static final Logger LOGGER;
    private final ThreadLocalMapOfStacks mapOfStacks;
    
    public Log4jMDCAdapter() {
        this.mapOfStacks = new ThreadLocalMapOfStacks(null);
    }
    
    @Override
    public void put(final String key, final String val) {
        ThreadContext.put(key, val);
    }
    
    @Override
    public String get(final String key) {
        return ThreadContext.get(key);
    }
    
    @Override
    public void remove(final String key) {
        ThreadContext.remove(key);
    }
    
    @Override
    public void clear() {
        ThreadContext.clearMap();
    }
    
    @Override
    public Map<String, String> getCopyOfContextMap() {
        return ThreadContext.getContext();
    }
    
    @Override
    public void setContextMap(final Map<String, String> map) {
        ThreadContext.clearMap();
        ThreadContext.putAll(map);
    }
    
    @Override
    public void pushByKey(final String key, final String value) {
        if (key == null) {
            ThreadContext.push(value);
        }
        else {
            final String oldValue = this.mapOfStacks.peekByKey(key);
            if (!Objects.equals(ThreadContext.get(key), oldValue)) {
                Log4jMDCAdapter.LOGGER.warn("The key {} was used in both the string and stack-valued MDC.", key);
            }
            this.mapOfStacks.pushByKey(key, value);
            ThreadContext.put(key, value);
        }
    }
    
    @Override
    public String popByKey(final String key) {
        if (key == null) {
            return (ThreadContext.getDepth() > 0) ? ThreadContext.pop() : null;
        }
        final String value = this.mapOfStacks.popByKey(key);
        if (!Objects.equals(ThreadContext.get(key), value)) {
            Log4jMDCAdapter.LOGGER.warn("The key {} was used in both the string and stack-valued MDC.", key);
        }
        ThreadContext.put(key, this.mapOfStacks.peekByKey(key));
        return value;
    }
    
    @Override
    public Deque<String> getCopyOfDequeByKey(final String key) {
        if (key == null) {
            final ThreadContext.ContextStack stack = ThreadContext.getImmutableStack();
            final Deque<String> copy = new ArrayDeque<String>(stack.size());
            final ThreadContext.ContextStack contextStack = stack;
            final Deque<String> obj = copy;
            Objects.requireNonNull((ArrayDeque)obj);
            contextStack.forEach(obj::push);
            return copy;
        }
        return this.mapOfStacks.getCopyOfDequeByKey(key);
    }
    
    @Override
    public void clearDequeByKey(final String key) {
        if (key == null) {
            ThreadContext.clearStack();
        }
        else {
            this.mapOfStacks.clearByKey(key);
            ThreadContext.put(key, null);
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
    
    private static class ThreadLocalMapOfStacks
    {
        private final ThreadLocal<Map<String, Deque<String>>> tlMapOfStacks;
        
        private ThreadLocalMapOfStacks() {
            this.tlMapOfStacks = ThreadLocal.withInitial((Supplier<? extends Map<String, Deque<String>>>)HashMap::new);
        }
        
        public void pushByKey(final String key, final String value) {
            this.tlMapOfStacks.get().computeIfAbsent(key, ignored -> new ArrayDeque()).push(value);
        }
        
        public String popByKey(final String key) {
            final Deque<String> deque = (Deque<String>)this.tlMapOfStacks.get().get(key);
            return (deque != null) ? deque.poll() : null;
        }
        
        public Deque<String> getCopyOfDequeByKey(final String key) {
            final Deque<String> deque = (Deque<String>)this.tlMapOfStacks.get().get(key);
            return (deque != null) ? new ArrayDeque<String>(deque) : null;
        }
        
        public void clearByKey(final String key) {
            final Deque<String> deque = (Deque<String>)this.tlMapOfStacks.get().get(key);
            if (deque != null) {
                deque.clear();
            }
        }
        
        public String peekByKey(final String key) {
            final Deque<String> deque = (Deque<String>)this.tlMapOfStacks.get().get(key);
            return (deque != null) ? deque.peek() : null;
        }
    }
}
