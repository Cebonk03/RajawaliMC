// 
// Decompiled by Procyon v0.6.0
// 

package org.codehaus.plexus.util.xml.pull;

public class XmlPullParserException extends Exception
{
    @Deprecated
    protected Throwable detail;
    protected int row;
    protected int column;
    
    public XmlPullParserException(final String s) {
        super(s);
        this.row = -1;
        this.column = -1;
    }
    
    public XmlPullParserException(final String msg, final XmlPullParser parser, final Throwable chain) {
        super(((msg == null) ? "" : (msg + " ")) + ((parser == null) ? "" : ("(position:" + parser.getPositionDescription() + ") ")) + ((chain == null) ? "" : ("caused by: " + chain)), chain);
        this.row = -1;
        this.column = -1;
        if (parser != null) {
            this.row = parser.getLineNumber();
            this.column = parser.getColumnNumber();
        }
        this.detail = chain;
    }
    
    @Deprecated
    public Throwable getDetail() {
        return this.getCause();
    }
    
    public int getLineNumber() {
        return this.row;
    }
    
    public int getColumnNumber() {
        return this.column;
    }
    
    @Override
    public void printStackTrace() {
        if (this.getCause() == null) {
            super.printStackTrace();
        }
        else {
            synchronized (System.err) {
                System.err.println(super.getMessage() + "; nested exception is:");
                this.getCause().printStackTrace();
            }
        }
    }
}
