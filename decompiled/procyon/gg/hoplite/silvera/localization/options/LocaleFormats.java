// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.localization.options;

public final class LocaleFormats
{
    private static final PlainTextFormatOptions PLAIN_TEXT;
    private static final JsonFormatOptions JSON;
    private static final CenteredFormatOptions CENTERED;
    private static final NormalFormatOptions NORMAL;
    
    public static LocaleFormatOptions<String> plainText() {
        return LocaleFormats.PLAIN_TEXT;
    }
    
    public static JsonFormatOptions json() {
        return LocaleFormats.JSON;
    }
    
    public static CenteredFormatOptions centered() {
        return LocaleFormats.CENTERED;
    }
    
    public static SplitFormatOptions split() {
        return new SplitFormatOptions();
    }
    
    public static SplitFormatOptions split(final int length) {
        return new SplitFormatOptions(length);
    }
    
    public static NormalFormatOptions normal() {
        return LocaleFormats.NORMAL;
    }
    
    private LocaleFormats() {
    }
    
    static {
        PLAIN_TEXT = new PlainTextFormatOptions();
        JSON = new JsonFormatOptions();
        CENTERED = new CenteredFormatOptions();
        NORMAL = new NormalFormatOptions();
    }
}
