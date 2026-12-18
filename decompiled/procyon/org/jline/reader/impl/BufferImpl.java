// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader.impl;

import java.util.Objects;
import org.jline.reader.Buffer;

public class BufferImpl implements Buffer
{
    private int cursor;
    private int cursorCol;
    private int[] buffer;
    private int g0;
    private int g1;
    
    public BufferImpl() {
        this(64);
    }
    
    public BufferImpl(final int size) {
        this.cursor = 0;
        this.cursorCol = -1;
        this.buffer = new int[size];
        this.g0 = 0;
        this.g1 = this.buffer.length;
    }
    
    private BufferImpl(final BufferImpl buffer) {
        this.cursor = 0;
        this.cursorCol = -1;
        this.cursor = buffer.cursor;
        this.cursorCol = buffer.cursorCol;
        this.buffer = buffer.buffer.clone();
        this.g0 = buffer.g0;
        this.g1 = buffer.g1;
    }
    
    @Override
    public BufferImpl copy() {
        return new BufferImpl(this);
    }
    
    @Override
    public int cursor() {
        return this.cursor;
    }
    
    @Override
    public int length() {
        return this.buffer.length - (this.g1 - this.g0);
    }
    
    @Override
    public boolean currChar(final int ch) {
        if (this.cursor == this.length()) {
            return false;
        }
        this.buffer[this.adjust(this.cursor)] = ch;
        return true;
    }
    
    @Override
    public int currChar() {
        if (this.cursor == this.length()) {
            return 0;
        }
        return this.atChar(this.cursor);
    }
    
    @Override
    public int prevChar() {
        if (this.cursor <= 0) {
            return 0;
        }
        return this.atChar(this.cursor - 1);
    }
    
    @Override
    public int nextChar() {
        if (this.cursor >= this.length() - 1) {
            return 0;
        }
        return this.atChar(this.cursor + 1);
    }
    
    @Override
    public int atChar(final int i) {
        if (i < 0 || i >= this.length()) {
            return 0;
        }
        return this.buffer[this.adjust(i)];
    }
    
    private int adjust(final int i) {
        return (i >= this.g0) ? (i + this.g1 - this.g0) : i;
    }
    
    @Override
    public void write(final int c) {
        this.write(new int[] { c });
    }
    
    @Override
    public void write(final int c, final boolean overTyping) {
        if (overTyping) {
            this.delete(1);
        }
        this.write(new int[] { c });
    }
    
    @Override
    public void write(final CharSequence str) {
        Objects.requireNonNull(str);
        this.write(str.codePoints().toArray());
    }
    
    @Override
    public void write(final CharSequence str, final boolean overTyping) {
        Objects.requireNonNull(str);
        final int[] ucps = str.codePoints().toArray();
        if (overTyping) {
            this.delete(ucps.length);
        }
        this.write(ucps);
    }
    
    private void write(final int[] ucps) {
        this.moveGapToCursor();
        final int len = this.length() + ucps.length;
        int sz = this.buffer.length;
        if (sz < len) {
            while (sz < len) {
                sz *= 2;
            }
            final int[] nb = new int[sz];
            System.arraycopy(this.buffer, 0, nb, 0, this.g0);
            System.arraycopy(this.buffer, this.g1, nb, this.g1 + sz - this.buffer.length, this.buffer.length - this.g1);
            this.g1 += sz - this.buffer.length;
            this.buffer = nb;
        }
        System.arraycopy(ucps, 0, this.buffer, this.cursor, ucps.length);
        this.g0 += ucps.length;
        this.cursor += ucps.length;
        this.cursorCol = -1;
    }
    
    @Override
    public boolean clear() {
        if (this.length() == 0) {
            return false;
        }
        this.g0 = 0;
        this.g1 = this.buffer.length;
        this.cursor = 0;
        this.cursorCol = -1;
        return true;
    }
    
    @Override
    public String substring(final int start) {
        return this.substring(start, this.length());
    }
    
    @Override
    public String substring(final int start, final int end) {
        if (start >= end || start < 0 || end > this.length()) {
            return "";
        }
        if (end <= this.g0) {
            return new String(this.buffer, start, end - start);
        }
        if (start > this.g0) {
            return new String(this.buffer, this.g1 - this.g0 + start, end - start);
        }
        final int[] b = this.buffer.clone();
        System.arraycopy(b, this.g1, b, this.g0, b.length - this.g1);
        return new String(b, start, end - start);
    }
    
    @Override
    public String upToCursor() {
        return this.substring(0, this.cursor);
    }
    
    @Override
    public boolean cursor(final int position) {
        return position == this.cursor || this.move(position - this.cursor) != 0;
    }
    
    @Override
    public int move(final int num) {
        int where = num;
        if (this.cursor == 0 && where <= 0) {
            return 0;
        }
        if (this.cursor == this.length() && where >= 0) {
            return 0;
        }
        if (this.cursor + where < 0) {
            where = -this.cursor;
        }
        else if (this.cursor + where > this.length()) {
            where = this.length() - this.cursor;
        }
        this.cursor += where;
        this.cursorCol = -1;
        return where;
    }
    
    @Override
    public boolean up() {
        final int col = this.getCursorCol();
        int pnl;
        for (pnl = this.cursor - 1; pnl >= 0 && this.atChar(pnl) != 10; --pnl) {}
        if (pnl < 0) {
            return false;
        }
        int ppnl;
        for (ppnl = pnl - 1; ppnl >= 0 && this.atChar(ppnl) != 10; --ppnl) {}
        this.cursor = Math.min(ppnl + col + 1, pnl);
        return true;
    }
    
    @Override
    public boolean down() {
        final int col = this.getCursorCol();
        int nnl;
        for (nnl = this.cursor; nnl < this.length() && this.atChar(nnl) != 10; ++nnl) {}
        if (nnl >= this.length()) {
            return false;
        }
        int nnnl;
        for (nnnl = nnl + 1; nnnl < this.length() && this.atChar(nnnl) != 10; ++nnnl) {}
        this.cursor = Math.min(nnl + col + 1, nnnl);
        return true;
    }
    
    @Override
    public boolean moveXY(final int dx, int dy) {
        int col = 0;
        while (this.prevChar() != 10 && this.move(-1) == -1) {
            ++col;
        }
        this.cursorCol = 0;
        while (dy < 0) {
            this.up();
            ++dy;
        }
        while (dy > 0) {
            this.down();
            --dy;
        }
        col = Math.max(col + dx, 0);
        for (int i = 0; i < col && this.move(1) == 1 && this.currChar() != 10; ++i) {}
        this.cursorCol = col;
        return true;
    }
    
    private int getCursorCol() {
        if (this.cursorCol < 0) {
            this.cursorCol = 0;
            int pnl;
            for (pnl = this.cursor - 1; pnl >= 0 && this.atChar(pnl) != 10; --pnl) {}
            this.cursorCol = this.cursor - pnl - 1;
        }
        return this.cursorCol;
    }
    
    @Override
    public int backspace(final int num) {
        final int count = Math.max(Math.min(this.cursor, num), 0);
        this.moveGapToCursor();
        this.cursor -= count;
        this.g0 -= count;
        this.cursorCol = -1;
        return count;
    }
    
    @Override
    public boolean backspace() {
        return this.backspace(1) == 1;
    }
    
    @Override
    public int delete(final int num) {
        final int count = Math.max(Math.min(this.length() - this.cursor, num), 0);
        this.moveGapToCursor();
        this.g1 += count;
        this.cursorCol = -1;
        return count;
    }
    
    @Override
    public boolean delete() {
        return this.delete(1) == 1;
    }
    
    @Override
    public String toString() {
        return this.substring(0, this.length());
    }
    
    @Override
    public void copyFrom(final Buffer buf) {
        if (!(buf instanceof BufferImpl)) {
            throw new IllegalStateException();
        }
        final BufferImpl that = (BufferImpl)buf;
        this.g0 = that.g0;
        this.g1 = that.g1;
        this.buffer = that.buffer.clone();
        this.cursor = that.cursor;
        this.cursorCol = that.cursorCol;
    }
    
    private void moveGapToCursor() {
        if (this.cursor < this.g0) {
            final int l = this.g0 - this.cursor;
            System.arraycopy(this.buffer, this.cursor, this.buffer, this.g1 - l, l);
            this.g0 -= l;
            this.g1 -= l;
        }
        else if (this.cursor > this.g0) {
            final int l = this.cursor - this.g0;
            System.arraycopy(this.buffer, this.g1, this.buffer, this.g0, l);
            this.g0 += l;
            this.g1 += l;
        }
    }
}
