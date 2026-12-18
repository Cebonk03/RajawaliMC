package net.minecraft.server.dedicated;

import java.io.File;
import java.nio.file.Path;
import java.util.function.UnaryOperator;
import joptsimple.OptionSet;

public class DedicatedServerSettings {
   private final Path source;
   private DedicatedServerProperties properties;

   public DedicatedServerSettings(OptionSet optionset) {
      this.source = ((File)optionset.valueOf("config")).toPath();
      this.properties = DedicatedServerProperties.fromFile(this.source, optionset);
   }

   public DedicatedServerProperties getProperties() {
      return this.properties;
   }

   public void forceSave() {
      this.properties.store(this.source);
   }

   public DedicatedServerSettings update(UnaryOperator<DedicatedServerProperties> propertiesOperator) {
      (this.properties = propertiesOperator.apply(this.properties)).store(this.source);
      return this;
   }
}
