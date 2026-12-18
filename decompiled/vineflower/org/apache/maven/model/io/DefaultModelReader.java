package org.apache.maven.model.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.Map;
import java.util.Objects;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.InputSource;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.apache.maven.model.io.xpp3.MavenXpp3ReaderEx;
import org.codehaus.plexus.util.ReaderFactory;
import org.codehaus.plexus.util.xml.XmlStreamReader;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;

@Named
@Singleton
public class DefaultModelReader implements ModelReader {
   @Override
   public Model read(File input, Map<String, ?> options) throws IOException {
      Objects.requireNonNull(input, "input cannot be null");
      Model model = this.read(new FileInputStream(input), options);
      model.setPomFile(input);
      return model;
   }

   @Override
   public Model read(Reader input, Map<String, ?> options) throws IOException {
      Objects.requireNonNull(input, "input cannot be null");
      Reader in = input;

      Model var4;
      try {
         var4 = this.read(in, this.isStrict(options), this.getSource(options));
      } catch (Throwable var7) {
         if (in != null) {
            try {
               in.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (in != null) {
         in.close();
      }

      return var4;
   }

   @Override
   public Model read(InputStream input, Map<String, ?> options) throws IOException {
      Objects.requireNonNull(input, "input cannot be null");
      XmlStreamReader in = ReaderFactory.newXmlReader(input);

      Model var4;
      try {
         var4 = this.read(in, this.isStrict(options), this.getSource(options));
      } catch (Throwable var7) {
         if (in != null) {
            try {
               in.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (in != null) {
         in.close();
      }

      return var4;
   }

   private boolean isStrict(Map<String, ?> options) {
      Object value = options != null ? options.get("org.apache.maven.model.io.isStrict") : null;
      return value == null || Boolean.parseBoolean(value.toString());
   }

   private InputSource getSource(Map<String, ?> options) {
      Object value = options != null ? options.get("org.apache.maven.model.io.inputSource") : null;
      return (InputSource)value;
   }

   private Model read(Reader reader, boolean strict, InputSource source) throws IOException {
      try {
         return source != null ? new MavenXpp3ReaderEx().read(reader, strict, source) : new MavenXpp3Reader().read(reader, strict);
      } catch (XmlPullParserException e) {
         throw new ModelParseException(e.getMessage(), e.getLineNumber(), e.getColumnNumber(), e);
      }
   }
}
