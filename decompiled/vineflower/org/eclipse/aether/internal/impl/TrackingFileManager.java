package org.eclipse.aether.internal.impl;

import java.io.File;
import java.util.Map;
import java.util.Properties;

public interface TrackingFileManager {
   Properties read(File var1);

   Properties update(File var1, Map<String, String> var2);
}
