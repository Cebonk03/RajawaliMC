// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util.sanitizer;

import java.util.function.Supplier;
import com.google.common.base.Preconditions;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.util.SafeAutoClosable;

@NullMarked
public class ItemObfuscationSession implements SafeAutoClosable
{
    static final ThreadLocal<ItemObfuscationSession> THREAD_LOCAL_SESSION;
    private final ObfuscationContext root;
    private ObfuscationContext context;
    
    public ItemObfuscationSession() {
        this.root = new ObfuscationContext(this, null, null, ObfuscationLevel.NONE);
        this.context = this.root;
    }
    
    public static ItemObfuscationSession currentSession() {
        return ItemObfuscationSession.THREAD_LOCAL_SESSION.get();
    }
    
    public static ItemObfuscationSession start(final ObfuscationLevel level) {
        final ItemObfuscationSession sanitizer = ItemObfuscationSession.THREAD_LOCAL_SESSION.get();
        sanitizer.switchContext(new ObfuscationContext(sanitizer, null, null, level));
        return sanitizer;
    }
    
    public static SafeAutoClosable withContext(final UnaryOperator<ObfuscationContext> contextUpdater) {
        final ItemObfuscationSession session = ItemObfuscationSession.THREAD_LOCAL_SESSION.get();
        if (!session.obfuscationLevel().isObfuscating()) {
            return () -> {};
        }
        final ObfuscationContext newContext = contextUpdater.apply(session.context());
        Preconditions.checkState(newContext != session.context(), (Object)"withContext yielded same context instance, this will break the stack on close");
        session.switchContext(newContext);
        return newContext;
    }
    
    public void switchContext(final ObfuscationContext context) {
        this.context = context;
    }
    
    public ObfuscationContext context() {
        return this.context;
    }
    
    @Override
    public void close() {
        this.context = this.root;
    }
    
    public ObfuscationLevel obfuscationLevel() {
        return this.context.level;
    }
    
    static {
        THREAD_LOCAL_SESSION = ThreadLocal.withInitial((Supplier<? extends ItemObfuscationSession>)ItemObfuscationSession::new);
    }
    
    public enum ObfuscationLevel
    {
        NONE, 
        OVERSIZED, 
        ALL;
        
        public boolean obfuscateOversized() {
            return switch (this.ordinal()) {
                case 1,  2 -> true;
                default -> false;
            };
        }
        
        public boolean isObfuscating() {
            return this != ObfuscationLevel.NONE;
        }
    }
    
    record ObfuscationContext(ItemObfuscationSession parent, ObfuscationContext previousContext, ItemStack itemStack, ObfuscationLevel level) implements SafeAutoClosable {
        public ObfuscationContext itemStack(final ItemStack itemStack) {
            return new ObfuscationContext(this.parent, this, itemStack, this.level);
        }
        
        public ObfuscationContext level(final ObfuscationLevel obfuscationLevel) {
            return new ObfuscationContext(this.parent, this, this.itemStack, obfuscationLevel);
        }
        
        @Override
        public void close() {
            this.parent().switchContext(this.previousContext);
        }
    }
}
