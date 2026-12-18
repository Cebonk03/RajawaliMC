// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.terminal.impl;

import java.io.InterruptedIOException;
import java.util.function.IntSupplier;
import org.jline.terminal.Cursor;
import java.util.function.IntConsumer;
import org.jline.utils.Log;
import org.jline.utils.Curses;
import org.jline.terminal.Attributes;
import java.util.Objects;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;
import org.jline.terminal.MouseEvent;
import org.jline.utils.Status;
import org.jline.utils.ColorPalette;
import org.jline.utils.InfoCmp;
import java.util.Set;
import org.jline.terminal.Terminal;
import java.util.Map;
import java.nio.charset.Charset;
import org.jline.terminal.spi.TerminalExt;

public abstract class AbstractTerminal implements TerminalExt
{
    protected final String name;
    protected final String type;
    protected final Charset encoding;
    protected final Map<Terminal.Signal, Terminal.SignalHandler> handlers;
    protected final Set<InfoCmp.Capability> bools;
    protected final Map<InfoCmp.Capability, Integer> ints;
    protected final Map<InfoCmp.Capability, String> strings;
    protected final ColorPalette palette;
    protected Status status;
    protected Runnable onClose;
    private MouseEvent lastMouseEvent;
    
    public AbstractTerminal(final String name, final String type) throws IOException {
        this(name, type, null, Terminal.SignalHandler.SIG_DFL);
    }
    
    public AbstractTerminal(final String name, final String type, final Charset encoding, final Terminal.SignalHandler signalHandler) throws IOException {
        this.handlers = new ConcurrentHashMap<Terminal.Signal, Terminal.SignalHandler>();
        this.bools = new HashSet<InfoCmp.Capability>();
        this.ints = new HashMap<InfoCmp.Capability, Integer>();
        this.strings = new HashMap<InfoCmp.Capability, String>();
        this.lastMouseEvent = new MouseEvent(MouseEvent.Type.Moved, MouseEvent.Button.NoButton, EnumSet.noneOf(MouseEvent.Modifier.class), 0, 0);
        this.name = name;
        this.type = ((type != null) ? type : "ansi");
        this.encoding = ((encoding != null) ? encoding : Charset.defaultCharset());
        this.palette = new ColorPalette(this);
        for (final Terminal.Signal signal : Terminal.Signal.values()) {
            this.handlers.put(signal, signalHandler);
        }
    }
    
    public void setOnClose(final Runnable onClose) {
        this.onClose = onClose;
    }
    
    public Status getStatus() {
        return this.getStatus(true);
    }
    
    public Status getStatus(final boolean create) {
        if (this.status == null && create) {
            this.status = new Status(this);
        }
        return this.status;
    }
    
    @Override
    public Terminal.SignalHandler handle(final Terminal.Signal signal, final Terminal.SignalHandler handler) {
        Objects.requireNonNull(signal);
        Objects.requireNonNull(handler);
        return this.handlers.put(signal, handler);
    }
    
    @Override
    public void raise(final Terminal.Signal signal) {
        Objects.requireNonNull(signal);
        final Terminal.SignalHandler handler = this.handlers.get(signal);
        if (handler == Terminal.SignalHandler.SIG_DFL) {
            if (this.status != null && signal == Terminal.Signal.WINCH) {
                this.status.resize();
            }
        }
        else if (handler != Terminal.SignalHandler.SIG_IGN) {
            handler.handle(signal);
        }
    }
    
    @Override
    public final void close() throws IOException {
        try {
            this.doClose();
        }
        finally {
            if (this.onClose != null) {
                this.onClose.run();
            }
        }
    }
    
    protected void doClose() throws IOException {
        if (this.status != null) {
            this.status.close();
        }
    }
    
    protected void echoSignal(final Terminal.Signal signal) {
        Attributes.ControlChar cc = null;
        switch (AbstractTerminal.AbstractTerminal$1.$SwitchMap$org$jline$terminal$Terminal$Signal[signal.ordinal()]) {
            case 1: {
                cc = Attributes.ControlChar.VINTR;
                break;
            }
            case 2: {
                cc = Attributes.ControlChar.VQUIT;
                break;
            }
            case 3: {
                cc = Attributes.ControlChar.VSUSP;
                break;
            }
        }
        if (cc != null) {
            final int vcc = this.getAttributes().getControlChar(cc);
            if (vcc > 0 && vcc < 32) {
                this.writer().write(new char[] { '^', (char)(vcc + 64) }, 0, 2);
            }
        }
    }
    
    @Override
    public Attributes enterRawMode() {
        final Attributes prvAttr = this.getAttributes();
        final Attributes newAttr = new Attributes(prvAttr);
        newAttr.setLocalFlags(EnumSet.of(Attributes.LocalFlag.ICANON, Attributes.LocalFlag.ECHO, Attributes.LocalFlag.IEXTEN), false);
        newAttr.setInputFlags(EnumSet.of(Attributes.InputFlag.IXON, Attributes.InputFlag.ICRNL, Attributes.InputFlag.INLCR), false);
        newAttr.setControlChar(Attributes.ControlChar.VMIN, 0);
        newAttr.setControlChar(Attributes.ControlChar.VTIME, 1);
        this.setAttributes(newAttr);
        return prvAttr;
    }
    
    @Override
    public boolean echo() {
        return this.getAttributes().getLocalFlag(Attributes.LocalFlag.ECHO);
    }
    
    @Override
    public boolean echo(final boolean echo) {
        final Attributes attr = this.getAttributes();
        final boolean prev = attr.getLocalFlag(Attributes.LocalFlag.ECHO);
        if (prev != echo) {
            attr.setLocalFlag(Attributes.LocalFlag.ECHO, echo);
            this.setAttributes(attr);
        }
        return prev;
    }
    
    @Override
    public String getName() {
        return this.name;
    }
    
    @Override
    public String getType() {
        return this.type;
    }
    
    public String getKind() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public Charset encoding() {
        return this.encoding;
    }
    
    @Override
    public void flush() {
        this.writer().flush();
    }
    
    @Override
    public boolean puts(final InfoCmp.Capability capability, final Object... params) {
        final String str = this.getStringCapability(capability);
        if (str == null) {
            return false;
        }
        Curses.tputs(this.writer(), str, params);
        return true;
    }
    
    @Override
    public boolean getBooleanCapability(final InfoCmp.Capability capability) {
        return this.bools.contains(capability);
    }
    
    @Override
    public Integer getNumericCapability(final InfoCmp.Capability capability) {
        return this.ints.get(capability);
    }
    
    @Override
    public String getStringCapability(final InfoCmp.Capability capability) {
        return this.strings.get(capability);
    }
    
    protected void parseInfoCmp() {
        String capabilities = null;
        try {
            capabilities = InfoCmp.getInfoCmp(this.type);
        }
        catch (final Exception e) {
            Log.warn("Unable to retrieve infocmp for type " + this.type, e);
        }
        if (capabilities == null) {
            capabilities = InfoCmp.getLoadedInfoCmp("ansi");
        }
        InfoCmp.parseInfoCmp(capabilities, this.bools, this.ints, this.strings);
    }
    
    @Override
    public Cursor getCursorPosition(final IntConsumer discarded) {
        return null;
    }
    
    @Override
    public boolean hasMouseSupport() {
        return MouseSupport.hasMouseSupport((Terminal)this);
    }
    
    @Override
    public boolean trackMouse(final Terminal.MouseTracking tracking) {
        return MouseSupport.trackMouse((Terminal)this, tracking);
    }
    
    @Override
    public MouseEvent readMouseEvent() {
        return this.lastMouseEvent = MouseSupport.readMouse((Terminal)this, this.lastMouseEvent);
    }
    
    @Override
    public MouseEvent readMouseEvent(final IntSupplier reader) {
        return this.lastMouseEvent = MouseSupport.readMouse(reader, this.lastMouseEvent);
    }
    
    @Override
    public boolean hasFocusSupport() {
        return this.type.startsWith("xterm");
    }
    
    @Override
    public boolean trackFocus(final boolean tracking) {
        if (this.hasFocusSupport()) {
            this.writer().write(tracking ? "\u001b[?1004h" : "\u001b[?1004l");
            this.writer().flush();
            return true;
        }
        return false;
    }
    
    protected void checkInterrupted() throws InterruptedIOException {
        if (Thread.interrupted()) {
            throw new InterruptedIOException();
        }
    }
    
    @Override
    public boolean canPauseResume() {
        return false;
    }
    
    @Override
    public void pause() {
    }
    
    @Override
    public void pause(final boolean wait) throws InterruptedException {
    }
    
    @Override
    public void resume() {
    }
    
    @Override
    public boolean paused() {
        return false;
    }
    
    @Override
    public ColorPalette getPalette() {
        return this.palette;
    }
}
