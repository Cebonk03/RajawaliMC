// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.terminal.impl;

import org.jline.terminal.spi.SystemStream;
import org.jline.terminal.spi.TerminalProvider;
import org.jline.terminal.Cursor;
import java.util.function.IntConsumer;
import org.jline.terminal.Size;
import java.io.IOError;
import java.util.Objects;
import java.io.IOException;
import java.nio.charset.Charset;
import org.jline.terminal.Terminal;
import org.jline.terminal.Attributes;
import org.jline.terminal.spi.Pty;

public abstract class AbstractPosixTerminal extends AbstractTerminal
{
    protected final Pty pty;
    protected final Attributes originalAttributes;
    
    public AbstractPosixTerminal(final String name, final String type, final Pty pty) throws IOException {
        this(name, type, pty, null, Terminal.SignalHandler.SIG_DFL);
    }
    
    public AbstractPosixTerminal(final String name, final String type, final Pty pty, final Charset encoding, final Terminal.SignalHandler signalHandler) throws IOException {
        super(name, type, encoding, signalHandler);
        Objects.requireNonNull(pty);
        this.pty = pty;
        this.originalAttributes = this.pty.getAttr();
    }
    
    public Pty getPty() {
        return this.pty;
    }
    
    @Override
    public Attributes getAttributes() {
        try {
            return this.pty.getAttr();
        }
        catch (final IOException e) {
            throw new IOError(e);
        }
    }
    
    @Override
    public void setAttributes(final Attributes attr) {
        try {
            this.pty.setAttr(attr);
        }
        catch (final IOException e) {
            throw new IOError(e);
        }
    }
    
    @Override
    public Size getSize() {
        try {
            return this.pty.getSize();
        }
        catch (final IOException e) {
            throw new IOError(e);
        }
    }
    
    @Override
    public void setSize(final Size size) {
        try {
            this.pty.setSize(size);
        }
        catch (final IOException e) {
            throw new IOError(e);
        }
    }
    
    @Override
    protected void doClose() throws IOException {
        super.doClose();
        this.pty.setAttr(this.originalAttributes);
        this.pty.close();
    }
    
    @Override
    public Cursor getCursorPosition(final IntConsumer discarded) {
        return CursorSupport.getCursorPosition((Terminal)this, discarded);
    }
    
    @Override
    public TerminalProvider getProvider() {
        return this.getPty().getProvider();
    }
    
    @Override
    public SystemStream getSystemStream() {
        return this.getPty().getSystemStream();
    }
}
