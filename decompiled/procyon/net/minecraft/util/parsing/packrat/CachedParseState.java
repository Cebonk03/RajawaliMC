// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import net.minecraft.util.Util;

public abstract class CachedParseState<S> implements ParseState<S>
{
    private PositionCache[] positionCache;
    private final ErrorCollector<S> errorCollector;
    private final Scope scope;
    private SimpleControl[] controlCache;
    private int nextControlToReturn;
    private final Silent silent;
    
    protected CachedParseState(final ErrorCollector<S> errorCollector) {
        this.positionCache = new PositionCache[256];
        this.scope = new Scope();
        this.controlCache = new SimpleControl[16];
        this.silent = new Silent();
        this.errorCollector = errorCollector;
    }
    
    @Override
    public Scope scope() {
        return this.scope;
    }
    
    @Override
    public ErrorCollector<S> errorCollector() {
        return this.errorCollector;
    }
    
    @Override
    public <T> T parse(final NamedRule<S, T> rule) {
        final int i = this.mark();
        final PositionCache cacheForPosition = this.getCacheForPosition(i);
        int i2 = cacheForPosition.findKeyIndex(rule.name());
        if (i2 != -1) {
            final CacheEntry<T> value = cacheForPosition.getValue(i2);
            if (value != null) {
                if (value == CacheEntry.NEGATIVE) {
                    return null;
                }
                this.restore(value.markAfterParse);
                return value.value;
            }
        }
        else {
            i2 = cacheForPosition.allocateNewEntry(rule.name());
        }
        final T object = rule.value().parse(this);
        CacheEntry<T> cacheEntry;
        if (object == null) {
            cacheEntry = (CacheEntry<T>)CacheEntry.NEGATIVE;
        }
        else {
            final int i3 = this.mark();
            cacheEntry = new CacheEntry<T>(object, i3);
        }
        cacheForPosition.setValue(i2, cacheEntry);
        return object;
    }
    
    private PositionCache getCacheForPosition(final int position) {
        final int i = this.positionCache.length;
        if (position >= i) {
            final int i2 = Util.growByHalf(i, position + 1);
            final PositionCache[] positionCaches = new PositionCache[i2];
            System.arraycopy(this.positionCache, 0, positionCaches, 0, i);
            this.positionCache = positionCaches;
        }
        PositionCache positionCache = this.positionCache[position];
        if (positionCache == null) {
            positionCache = new PositionCache();
            this.positionCache[position] = positionCache;
        }
        return positionCache;
    }
    
    @Override
    public Control acquireControl() {
        final int i = this.controlCache.length;
        if (this.nextControlToReturn >= i) {
            final int i2 = Util.growByHalf(i, this.nextControlToReturn + 1);
            final SimpleControl[] simpleControls = new SimpleControl[i2];
            System.arraycopy(this.controlCache, 0, simpleControls, 0, i);
            this.controlCache = simpleControls;
        }
        final int i2 = this.nextControlToReturn++;
        SimpleControl simpleControl = this.controlCache[i2];
        if (simpleControl == null) {
            simpleControl = new SimpleControl();
            this.controlCache[i2] = simpleControl;
        }
        else {
            simpleControl.reset();
        }
        return simpleControl;
    }
    
    @Override
    public void releaseControl() {
        --this.nextControlToReturn;
    }
    
    @Override
    public ParseState<S> silent() {
        return this.silent;
    }
    
    record CacheEntry<T>(T value, int markAfterParse) {
        public static final CacheEntry<?> NEGATIVE;
        
        public static <T> CacheEntry<T> negativeEntry() {
            return (CacheEntry<T>)CacheEntry.NEGATIVE;
        }
        
        static {
            NEGATIVE = new CacheEntry<Object>(null, -1);
        }
    }
    
    static class PositionCache
    {
        public static final int ENTRY_STRIDE = 2;
        private static final int NOT_FOUND = -1;
        private Object[] atomCache;
        private int nextKey;
        
        PositionCache() {
            this.atomCache = new Object[16];
        }
        
        public int findKeyIndex(final Atom<?> atom) {
            for (int i = 0; i < this.nextKey; i += 2) {
                if (this.atomCache[i] == atom) {
                    return i;
                }
            }
            return -1;
        }
        
        public int allocateNewEntry(final Atom<?> entry) {
            final int i = this.nextKey;
            this.nextKey += 2;
            final int i2 = i + 1;
            final int i3 = this.atomCache.length;
            if (i2 >= i3) {
                final int i4 = Util.growByHalf(i3, i2 + 1);
                final Object[] objects = new Object[i4];
                System.arraycopy(this.atomCache, 0, objects, 0, i3);
                this.atomCache = objects;
            }
            this.atomCache[i] = entry;
            return i;
        }
        
        public <T> CacheEntry<T> getValue(final int index) {
            return (CacheEntry)this.atomCache[index + 1];
        }
        
        public void setValue(final int index, final CacheEntry<?> value) {
            this.atomCache[index + 1] = value;
        }
    }
    
    class Silent implements ParseState<S>
    {
        private final ErrorCollector<S> silentCollector;
        
        Silent() {
            this.silentCollector = new ErrorCollector.Nop<S>();
        }
        
        @Override
        public ErrorCollector<S> errorCollector() {
            return this.silentCollector;
        }
        
        @Override
        public Scope scope() {
            return CachedParseState.this.scope();
        }
        
        @Override
        public <T> T parse(final NamedRule<S, T> rule) {
            return CachedParseState.this.parse(rule);
        }
        
        @Override
        public S input() {
            return CachedParseState.this.input();
        }
        
        @Override
        public int mark() {
            return CachedParseState.this.mark();
        }
        
        @Override
        public void restore(final int cursor) {
            CachedParseState.this.restore(cursor);
        }
        
        @Override
        public Control acquireControl() {
            return CachedParseState.this.acquireControl();
        }
        
        @Override
        public void releaseControl() {
            CachedParseState.this.releaseControl();
        }
        
        @Override
        public ParseState<S> silent() {
            return this;
        }
    }
    
    static class SimpleControl implements Control
    {
        private boolean hasCut;
        
        @Override
        public void cut() {
            this.hasCut = true;
        }
        
        @Override
        public boolean hasCut() {
            return this.hasCut;
        }
        
        public void reset() {
            this.hasCut = false;
        }
    }
}
