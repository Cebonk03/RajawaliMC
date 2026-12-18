// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.nativ;

public class CLibrary
{
    public static int TCSANOW;
    public static int TCSADRAIN;
    public static int TCSAFLUSH;
    public static long TIOCGWINSZ;
    public static long TIOCSWINSZ;
    
    private static native void init();
    
    public static native int isatty(final int p0);
    
    public static native String ttyname(final int p0);
    
    public static native int openpty(final int[] p0, final int[] p1, final byte[] p2, final CLibrary.Termios p3, final CLibrary.WinSize p4);
    
    public static native int tcgetattr(final int p0, final CLibrary.Termios p1);
    
    public static native int tcsetattr(final int p0, final int p1, final CLibrary.Termios p2);
    
    public static native int ioctl(final int p0, final long p1, final int[] p2);
    
    public static native int ioctl(final int p0, final long p1, final CLibrary.WinSize p2);
    
    public static short getTerminalWidth(final int fd) {
        final CLibrary.WinSize sz = new CLibrary.WinSize();
        ioctl(fd, CLibrary.TIOCGWINSZ, sz);
        return sz.ws_col;
    }
    
    static {
        if (JLineNativeLoader.initialize()) {
            init();
        }
    }
}
