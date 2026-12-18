// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.Iterator;
import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.util.Locale;
import java.util.jar.Attributes;
import java.util.Map;
import java.io.InputStream;
import java.util.jar.Manifest;
import java.io.ByteArrayInputStream;
import net.neoforged.art.api.SignatureStripperConfig;
import java.util.function.Consumer;
import net.neoforged.art.api.Transformer;

public class SignatureStripperTransformer implements Transformer
{
    private final Consumer<String> log;
    private final SignatureStripperConfig config;
    
    public SignatureStripperTransformer(final Consumer<String> log, final SignatureStripperConfig config) {
        this.log = log;
        this.config = config;
    }
    
    @Override
    public ManifestEntry process(final ManifestEntry entry) {
        try {
            final Manifest manifest = new Manifest(new ByteArrayInputStream(entry.getData()));
            boolean found = false;
            final Iterator<Map.Entry<String, Attributes>> it = manifest.getEntries().entrySet().iterator();
            while (it.hasNext()) {
                final Map.Entry<String, Attributes> section = it.next();
                final Iterator<Map.Entry<Object, Object>> attrIter = section.getValue().entrySet().iterator();
                while (attrIter.hasNext()) {
                    final Map.Entry<Object, Object> attribute = attrIter.next();
                    final String key = attribute.getKey().toString().toLowerCase(Locale.ROOT);
                    if (key.endsWith("-digest")) {
                        if (this.config == SignatureStripperConfig.ALL) {
                            attrIter.remove();
                        }
                        found = true;
                    }
                }
                if (section.getValue().isEmpty()) {
                    it.remove();
                }
            }
            if (found) {
                try (final ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                    manifest.write(os);
                    return ManifestEntry.create(entry.getTime(), os.toByteArray());
                }
            }
        }
        catch (final IOException ex) {
            this.log.accept("Failed to remove signature entries from manifest: " + ex);
        }
        return entry;
    }
    
    @Override
    public ResourceEntry process(final ResourceEntry entry) {
        if (entry.getName().startsWith("META-INF/") && (entry.getName().endsWith(".RSA") || entry.getName().endsWith(".SF") || entry.getName().endsWith(".DSA") || entry.getName().endsWith(".EC"))) {
            return null;
        }
        return entry;
    }
}
