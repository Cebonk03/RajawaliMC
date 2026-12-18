// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.message;

import org.apache.logging.log4j.util.Strings;
import java.io.Serializable;

public class DefaultFlowMessageFactory implements FlowMessageFactory, Serializable
{
    private static final String EXIT_DEFAULT_PREFIX = "Exit";
    private static final String ENTRY_DEFAULT_PREFIX = "Enter";
    private static final long serialVersionUID = 8578655591131397576L;
    public static final FlowMessageFactory INSTANCE;
    private final String entryText;
    private final String exitText;
    
    public DefaultFlowMessageFactory() {
        this("Enter", "Exit");
    }
    
    public DefaultFlowMessageFactory(final String entryText, final String exitText) {
        this.entryText = entryText;
        this.exitText = exitText;
    }
    
    public String getEntryText() {
        return this.entryText;
    }
    
    public String getExitText() {
        return this.exitText;
    }
    
    @Override
    public EntryMessage newEntryMessage(final String format, final Object... params) {
        final boolean hasFormat = Strings.isNotEmpty(format);
        Message message;
        if (params == null || params.length == 0) {
            message = (hasFormat ? ParameterizedMessageFactory.INSTANCE.newMessage(format) : null);
        }
        else if (hasFormat) {
            message = ParameterizedMessageFactory.INSTANCE.newMessage(format, params);
        }
        else {
            final StringBuilder sb = new StringBuilder("params(");
            for (int i = 0; i < params.length; ++i) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append("{}");
            }
            sb.append(")");
            message = ParameterizedMessageFactory.INSTANCE.newMessage(sb.toString(), params);
        }
        return this.newEntryMessage(message);
    }
    
    @Override
    public EntryMessage newEntryMessage(final Message message) {
        return (EntryMessage)new DefaultFlowMessageFactory.SimpleEntryMessage(this.entryText, this.makeImmutable(message));
    }
    
    private Message makeImmutable(final Message message) {
        if (message instanceof ReusableMessage) {
            return ((ReusableMessage)message).memento();
        }
        return message;
    }
    
    @Override
    public ExitMessage newExitMessage(final String format, final Object result) {
        final boolean hasFormat = Strings.isNotEmpty(format);
        Message message;
        if (result == null) {
            message = (hasFormat ? ParameterizedMessageFactory.INSTANCE.newMessage(format) : null);
        }
        else {
            message = ParameterizedMessageFactory.INSTANCE.newMessage(hasFormat ? format : "with({})", result);
        }
        return this.newExitMessage(message);
    }
    
    @Override
    public ExitMessage newExitMessage(final Message message) {
        return (ExitMessage)new DefaultFlowMessageFactory.SimpleExitMessage(this.exitText, message);
    }
    
    @Override
    public ExitMessage newExitMessage(final EntryMessage message) {
        return (ExitMessage)new DefaultFlowMessageFactory.SimpleExitMessage(this.exitText, message);
    }
    
    @Override
    public ExitMessage newExitMessage(final Object result, final EntryMessage message) {
        return (ExitMessage)new DefaultFlowMessageFactory.SimpleExitMessage(this.exitText, result, message);
    }
    
    @Override
    public ExitMessage newExitMessage(final Object result, final Message message) {
        return (ExitMessage)new DefaultFlowMessageFactory.SimpleExitMessage(this.exitText, result, message);
    }
    
    static {
        INSTANCE = new DefaultFlowMessageFactory();
    }
}
