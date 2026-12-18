// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.profile;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

record SilveraSkinProfile(@NotNull String username, @NotNull String descriptor, @NotNull String texture, @NotNull String signature, @Nullable String rank) {
    public static final String FALLBACK_TEXTURE = "ewogICJ0aW1lc3RhbXAiIDogMTY2MDUxMzAwODk2MCwKICAicHJvZmlsZUlkIiA6ICI5MjYxMGQ1NTY5MTU0OTY4OGIzNzBmNWRhODAxMWI3OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJtYWlkZmVybm8iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWJhOTBmYmRjZjA3MzZhYzQ0MzIwZmY2ZjhjOGIwY2NmNzM0MThlOTMzZGJmMjExNTQxOTE5Zjg4MmY2NmNiZSIKICAgIH0KICB9Cn0=";
    public static final String FALLBACK_SIGNATURE = "StPtqTTkh61JFr5LbYCFKLuGV2G508biyKpoVkjeCpjGqNxWnzwimHilgoyAWJqMHaT7hn1ygwMciX0h83ZXG0uw7HprN9WLE94zo4PR2cGdekdrzrdqYmFjOMv33ZF6Y8Mqn3aa9LIW4iRHFI4HLv2H+yq0wLsTo7d9M/QImZEdbh84PGJf47fsfFpnDqwRtsJCLp7K7pI0xe0WCgPxmcsWGGjqe9rNv0trjorzyN/DLdI8+UEGXdU9wJxu0NwyJxYDMPe0g7neNw6aFhdDZSnCFmAqWHPOzw9PjDzvD6vDW/kxhnmpQw0YfpwEL9l2VsEIsxcaRK/z98Ha3fDxoQNpP9D6gOLCT8dLSGbw08Pskbqx1XDomsYVnY6N61hZ0EdUtFu5HR1J1DGPFbzSsg1oMZqw17ss5u4g/Rr0wfCm9AVfOY6WTgkBxwE0PRBKiX/mKc9xDGdZmqWbeLKKQ6yYqQ1W005OQ0UVIeJp/vWbfnoCWfLhpasiLlIYfXVFg4JhN7kFMhiQ1lFhzJUv6cwqKQOAMaASoxQMYqAJudovuVNG4+WA1SRDoTPcJUFrfo8cFyEqxvsxqsy3oT4b4hMauhdOo/45K85EVnmdt1Adfkq1kBc4RvW0mr3pnAlWJCenba2+XXM+VZJTGv8wkllaUq/yJdz7FZmOIMkGS/k=";
    
    @NotNull
    public String username() {
        return this.username;
    }
    
    @NotNull
    public String descriptor() {
        return this.descriptor;
    }
    
    @NotNull
    public String texture() {
        return this.texture;
    }
    
    @NotNull
    public String signature() {
        return this.signature;
    }
    
    @Nullable
    public String rank() {
        return this.rank;
    }
}
