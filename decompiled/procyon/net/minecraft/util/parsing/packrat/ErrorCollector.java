// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Util;

public interface ErrorCollector<S>
{
    void store(final int p0, final SuggestionSupplier<S> p1, final Object p2);
    
    default void store(final int cursor, final Object reason) {
        this.store(cursor, SuggestionSupplier.empty(), reason);
    }
    
    void finish(final int p0);
    
    public static class LongestOnly<S> implements ErrorCollector<S>
    {
        private MutableErrorEntry<S>[] entries;
        private int nextErrorEntry;
        private int lastCursor;
        
        public LongestOnly() {
            this.entries = new MutableErrorEntry[16];
            this.lastCursor = -1;
        }
        
        private void discardErrorsFromShorterParse(final int cursor) {
            if (cursor > this.lastCursor) {
                this.lastCursor = cursor;
                this.nextErrorEntry = 0;
            }
        }
        
        @Override
        public void finish(final int cursor) {
            this.discardErrorsFromShorterParse(cursor);
        }
        
        @Override
        public void store(final int cursor, final SuggestionSupplier<S> suggestions, final Object reason) {
            this.discardErrorsFromShorterParse(cursor);
            if (cursor == this.lastCursor) {
                this.addErrorEntry(suggestions, reason);
            }
        }
        
        private void addErrorEntry(final SuggestionSupplier<S> suggestions, final Object reason) {
            final int i = this.entries.length;
            if (this.nextErrorEntry >= i) {
                final int i2 = Util.growByHalf(i, this.nextErrorEntry + 1);
                final MutableErrorEntry<S>[] mutableErrorEntrys = new MutableErrorEntry[i2];
                System.arraycopy(this.entries, 0, mutableErrorEntrys, 0, i);
                this.entries = mutableErrorEntrys;
            }
            final int i2 = this.nextErrorEntry++;
            MutableErrorEntry<S> mutableErrorEntry = this.entries[i2];
            if (mutableErrorEntry == null) {
                mutableErrorEntry = new MutableErrorEntry<S>();
                this.entries[i2] = mutableErrorEntry;
            }
            mutableErrorEntry.suggestions = suggestions;
            mutableErrorEntry.reason = reason;
        }
        
        public List<ErrorEntry<S>> entries() {
            final int i = this.nextErrorEntry;
            if (i == 0) {
                return List.of();
            }
            final List<ErrorEntry<S>> list = new ArrayList<ErrorEntry<S>>(i);
            for (int i2 = 0; i2 < i; ++i2) {
                final MutableErrorEntry<S> mutableErrorEntry = this.entries[i2];
                list.add(new ErrorEntry<S>(this.lastCursor, mutableErrorEntry.suggestions, mutableErrorEntry.reason));
            }
            return list;
        }
        
        public int cursor() {
            return this.lastCursor;
        }
        
        static class MutableErrorEntry<S>
        {
            SuggestionSupplier<S> suggestions;
            Object reason;
            
            MutableErrorEntry() {
                this.suggestions = SuggestionSupplier.empty();
                this.reason = "empty";
            }
        }
    }
    
    public static class Nop<S> implements ErrorCollector<S>
    {
        @Override
        public void store(final int cursor, final SuggestionSupplier<S> suggestions, final Object reason) {
        }
        
        @Override
        public void finish(final int cursor) {
        }
    }
}
