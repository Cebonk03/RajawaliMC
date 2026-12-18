// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.message;

public final class ParameterizedNoReferenceMessageFactory extends AbstractMessageFactory
{
    private static final long serialVersionUID = 5027639245636870500L;
    public static final ParameterizedNoReferenceMessageFactory INSTANCE;
    
    @Override
    public Message newMessage(final String message, final Object... params) {
        if (params == null) {
            return new SimpleMessage(message);
        }
        final ParameterizedMessage msg = new ParameterizedMessage(message, params);
        return (Message)new ParameterizedNoReferenceMessageFactory.StatusMessage(msg.getFormattedMessage(), msg.getThrowable());
    }
    
    static {
        INSTANCE = new ParameterizedNoReferenceMessageFactory();
    }
}
