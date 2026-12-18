package org.apache.logging.log4j.core.config.plugins.util;

import java.net.URI;

public interface ResolverUtil$Test {
   boolean matches(Class<?> type);

   boolean matches(URI resource);

   boolean doesMatchClass();

   boolean doesMatchResource();
}
