package org.codehaus.plexus.util.xml.pull;

public class XmlPullParserException extends Exception {
   @Deprecated
   protected Throwable detail;
   protected int row = -1;
   protected int column = -1;

   public XmlPullParserException(String s) {
      super(s);
   }

   public XmlPullParserException(String msg, XmlPullParser parser, Throwable chain) {
      super(
         (msg == null ? "" : msg + " ")
            + (parser == null ? "" : "(position:" + parser.getPositionDescription() + ") ")
            + (chain == null ? "" : "caused by: " + chain),
         chain
      );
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
      } else {
         synchronized (System.err) {
            System.err.println(super.getMessage() + "; nested exception is:");
            this.getCause().printStackTrace();
         }
      }
   }
}
