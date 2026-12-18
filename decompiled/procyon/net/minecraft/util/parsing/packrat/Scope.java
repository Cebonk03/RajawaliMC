// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import com.google.common.annotations.VisibleForTesting;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import net.minecraft.util.Util;

public final class Scope
{
    private static final int NOT_FOUND = -1;
    private static final Object FRAME_START_MARKER;
    private static final int ENTRY_STRIDE = 2;
    private Object[] stack;
    private int topEntryKeyIndex;
    private int topMarkerKeyIndex;
    private int depth;
    private static final Term<?> INCREASING_DEPTH_TERM;
    private static final Term<?> DECREASING_DEPTH_TERM;
    
    public Scope() {
        this.stack = new Object[128];
        this.topEntryKeyIndex = 0;
        this.topMarkerKeyIndex = 0;
        this.stack[0] = Scope.FRAME_START_MARKER;
        this.stack[1] = null;
    }
    
    private int valueIndex(final Atom<?> name) {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            final Object object = this.stack[i];
            assert object instanceof Atom;
            if (object == name) {
                return i + 1;
            }
        }
        return -1;
    }
    
    public int valueIndexForAny(final Atom<?>... names) {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            final Object object = this.stack[i];
            assert object instanceof Atom;
            for (final Atom<?> atom : names) {
                if (atom == object) {
                    return i + 1;
                }
            }
        }
        return -1;
    }
    
    private void ensureCapacity(final int requiredCapacity) {
        final int i = this.stack.length;
        final int i2 = this.topEntryKeyIndex + 1;
        final int i3 = i2 + requiredCapacity * 2;
        if (i3 >= i) {
            final int i4 = Util.growByHalf(i, i3 + 1);
            final Object[] objects = new Object[i4];
            System.arraycopy(this.stack, 0, objects, 0, i);
            this.stack = objects;
        }
        assert this.validateStructure();
    }
    
    private void setupNewFrame() {
        this.topEntryKeyIndex += 2;
        this.stack[this.topEntryKeyIndex] = Scope.FRAME_START_MARKER;
        this.stack[this.topEntryKeyIndex + 1] = this.topMarkerKeyIndex;
        this.topMarkerKeyIndex = this.topEntryKeyIndex;
    }
    
    public void pushFrame() {
        this.ensureCapacity(1);
        this.setupNewFrame();
        assert this.validateStructure();
    }
    
    private int getPreviousMarkerIndex(final int markerIndex) {
        return (int)this.stack[markerIndex + 1];
    }
    
    public void popFrame() {
        assert this.topMarkerKeyIndex != 0;
        this.topEntryKeyIndex = this.topMarkerKeyIndex - 2;
        this.topMarkerKeyIndex = this.getPreviousMarkerIndex(this.topMarkerKeyIndex);
        assert this.validateStructure();
    }
    
    public void splitFrame() {
        final int i = this.topMarkerKeyIndex;
        final int i2 = (this.topEntryKeyIndex - this.topMarkerKeyIndex) / 2;
        this.ensureCapacity(i2 + 1);
        this.setupNewFrame();
        int i3 = i + 2;
        int i4 = this.topEntryKeyIndex;
        for (int i5 = 0; i5 < i2; ++i5) {
            i4 += 2;
            final Object object = this.stack[i3];
            assert object != null;
            this.stack[i4] = object;
            this.stack[i4 + 1] = null;
            i3 += 2;
        }
        this.topEntryKeyIndex = i4;
        assert this.validateStructure();
    }
    
    public void clearFrameValues() {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            assert this.stack[i] instanceof Atom;
            this.stack[i + 1] = null;
        }
        assert this.validateStructure();
    }
    
    public void mergeFrame() {
        int i;
        final int previousMarkerIndex = i = this.getPreviousMarkerIndex(this.topMarkerKeyIndex);
        int i2 = this.topMarkerKeyIndex;
        while (i2 < this.topEntryKeyIndex) {
            i += 2;
            i2 += 2;
            final Object object = this.stack[i2];
            assert object instanceof Atom;
            final Object object2 = this.stack[i2 + 1];
            final Object object3 = this.stack[i];
            if (object3 != object) {
                this.stack[i] = object;
                this.stack[i + 1] = object2;
            }
            else {
                if (object2 == null) {
                    continue;
                }
                this.stack[i + 1] = object2;
            }
        }
        this.topEntryKeyIndex = i;
        this.topMarkerKeyIndex = previousMarkerIndex;
        assert this.validateStructure();
    }
    
    public <T> void put(final Atom<T> atom, final T value) {
        final int i = this.valueIndex(atom);
        if (i != -1) {
            this.stack[i] = value;
        }
        else {
            this.ensureCapacity(1);
            this.topEntryKeyIndex += 2;
            this.stack[this.topEntryKeyIndex] = atom;
            this.stack[this.topEntryKeyIndex + 1] = value;
        }
        assert this.validateStructure();
    }
    
    public <T> T get(final Atom<T> atom) {
        final int i = this.valueIndex(atom);
        return (T)((i != -1) ? this.stack[i] : null);
    }
    
    public <T> T getOrThrow(final Atom<T> atom) {
        final int i = this.valueIndex(atom);
        if (i == -1) {
            throw new IllegalArgumentException("No value for atom " + String.valueOf(atom));
        }
        return (T)this.stack[i];
    }
    
    public <T> T getOrDefault(final Atom<T> atom, final T defaultValue) {
        final int i = this.valueIndex(atom);
        return (T)((i != -1) ? this.stack[i] : defaultValue);
    }
    
    @SafeVarargs
    public final <T> T getAny(final Atom<? extends T>... atoms) {
        final int i = this.valueIndexForAny((Atom<?>[])atoms);
        return (T)((i != -1) ? this.stack[i] : null);
    }
    
    @SafeVarargs
    public final <T> T getAnyOrThrow(final Atom<? extends T>... atoms) {
        final int i = this.valueIndexForAny((Atom<?>[])atoms);
        if (i == -1) {
            throw new IllegalArgumentException("No value for atoms " + Arrays.toString(atoms));
        }
        return (T)this.stack[i];
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder();
        boolean flag = true;
        for (int i = 0; i <= this.topEntryKeyIndex; i += 2) {
            final Object object = this.stack[i];
            final Object object2 = this.stack[i + 1];
            if (object == Scope.FRAME_START_MARKER) {
                stringBuilder.append('|');
                flag = true;
            }
            else {
                if (!flag) {
                    stringBuilder.append(',');
                }
                flag = false;
                stringBuilder.append(object).append(':').append(object2);
            }
        }
        return stringBuilder.toString();
    }
    
    @VisibleForTesting
    public Map<Atom<?>, ?> lastFrame() {
        final HashMap<Atom<?>, Object> map = new HashMap<Atom<?>, Object>();
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            final Object object = this.stack[i];
            final Object object2 = this.stack[i + 1];
            map.put((Atom)object, object2);
        }
        return map;
    }
    
    public boolean hasOnlySingleFrame() {
        for (int i = this.topEntryKeyIndex; i > 0; --i) {
            if (this.stack[i] == Scope.FRAME_START_MARKER) {
                return false;
            }
        }
        if (this.stack[0] != Scope.FRAME_START_MARKER) {
            throw new IllegalStateException("Corrupted stack");
        }
        return true;
    }
    
    private boolean validateStructure() {
        assert this.topMarkerKeyIndex >= 0;
        assert this.topEntryKeyIndex >= this.topMarkerKeyIndex;
        for (int i = 0; i <= this.topEntryKeyIndex; i += 2) {
            final Object object = this.stack[i];
            if (object != Scope.FRAME_START_MARKER && !(object instanceof Atom)) {
                return false;
            }
        }
        for (int ix = this.topMarkerKeyIndex; ix != 0; ix = this.getPreviousMarkerIndex(ix)) {
            final Object object = this.stack[ix];
            if (object != Scope.FRAME_START_MARKER) {
                return false;
            }
        }
        return true;
    }
    
    public static <S> Term<S> increaseDepth() {
        return (Term<S>)Scope.INCREASING_DEPTH_TERM;
    }
    
    public static <S> Term<S> decreaseDepth() {
        return (Term<S>)Scope.DECREASING_DEPTH_TERM;
    }
    
    static {
        FRAME_START_MARKER = new Object() {
            @Override
            public String toString() {
                return "frame";
            }
        };
        INCREASING_DEPTH_TERM = ((parseState, scope, control) -> {
            if (++scope.depth > 512) {
                parseState.errorCollector().store(parseState.mark(), new IllegalStateException("Too deep"));
                return false;
            }
            else {
                return true;
            }
        });
        DECREASING_DEPTH_TERM = ((parseState, scope, control) -> {
            --scope.depth;
            return true;
        });
    }
}
