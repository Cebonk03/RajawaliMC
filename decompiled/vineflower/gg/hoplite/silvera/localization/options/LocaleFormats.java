package gg.hoplite.silvera.localization.options;

public final class LocaleFormats {
   private static final PlainTextFormatOptions PLAIN_TEXT = new PlainTextFormatOptions();
   private static final JsonFormatOptions JSON = new JsonFormatOptions();
   private static final CenteredFormatOptions CENTERED = new CenteredFormatOptions();
   private static final NormalFormatOptions NORMAL = new NormalFormatOptions();

   public static LocaleFormatOptions<String> plainText() {
      return PLAIN_TEXT;
   }

   public static JsonFormatOptions json() {
      return JSON;
   }

   public static CenteredFormatOptions centered() {
      return CENTERED;
   }

   public static SplitFormatOptions split() {
      return new SplitFormatOptions();
   }

   public static SplitFormatOptions split(int length) {
      return new SplitFormatOptions(length);
   }

   public static NormalFormatOptions normal() {
      return NORMAL;
   }

   private LocaleFormats() {
   }
}
