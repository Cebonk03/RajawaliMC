// 
// Decompiled by Procyon v0.6.0
// 

package org.slf4j.helpers;

import org.slf4j.Logger;
import org.slf4j.ILoggerFactory;

public class NOPLoggerFactory implements ILoggerFactory
{
    @Override
    public Logger getLogger(final String name) {
        return (Logger)NOPLogger.NOP_LOGGER;
    }
}
