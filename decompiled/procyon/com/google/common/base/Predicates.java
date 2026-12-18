// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.regex.Pattern;
import java.util.Collection;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import java.util.List;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Predicates
{
    public static <T> Predicate<T> alwaysTrue() {
        return ObjectPredicate.ALWAYS_TRUE.withNarrowedType();
    }
    
    public static <T> Predicate<T> alwaysFalse() {
        return ObjectPredicate.ALWAYS_FALSE.withNarrowedType();
    }
    
    public static <T> Predicate<T> isNull() {
        return ObjectPredicate.IS_NULL.withNarrowedType();
    }
    
    public static <T> Predicate<T> notNull() {
        return ObjectPredicate.NOT_NULL.withNarrowedType();
    }
    
    public static <T> Predicate<T> not(final Predicate<T> predicate) {
        return new NotPredicate<T>(predicate);
    }
    
    public static <T> Predicate<T> and(final Iterable<? extends Predicate<? super T>> components) {
        return (Predicate<T>)new Predicates.AndPredicate((List)defensiveCopy(components), (Predicates.Predicates$1)null);
    }
    
    @SafeVarargs
    public static <T> Predicate<T> and(final Predicate<? super T>... components) {
        return (Predicate<T>)new Predicates.AndPredicate((List)defensiveCopy(components), (Predicates.Predicates$1)null);
    }
    
    public static <T> Predicate<T> and(final Predicate<? super T> first, final Predicate<? super T> second) {
        return (Predicate<T>)new Predicates.AndPredicate((List)asList(Preconditions.checkNotNull(first), Preconditions.checkNotNull(second)), (Predicates.Predicates$1)null);
    }
    
    public static <T> Predicate<T> or(final Iterable<? extends Predicate<? super T>> components) {
        return (Predicate<T>)new Predicates.OrPredicate((List)defensiveCopy(components), (Predicates.Predicates$1)null);
    }
    
    @SafeVarargs
    public static <T> Predicate<T> or(final Predicate<? super T>... components) {
        return (Predicate<T>)new Predicates.OrPredicate((List)defensiveCopy(components), (Predicates.Predicates$1)null);
    }
    
    public static <T> Predicate<T> or(final Predicate<? super T> first, final Predicate<? super T> second) {
        return (Predicate<T>)new Predicates.OrPredicate((List)asList(Preconditions.checkNotNull(first), Preconditions.checkNotNull(second)), (Predicates.Predicates$1)null);
    }
    
    public static <T> Predicate<T> equalTo(@ParametricNullness final T target) {
        return (target == null) ? isNull() : new Predicates.IsEqualToPredicate((Object)target, (Predicates.Predicates$1)null).withNarrowedType();
    }
    
    @GwtIncompatible
    public static <T> Predicate<T> instanceOf(final Class<?> clazz) {
        return new InstanceOfPredicate<T>(clazz, null);
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static Predicate<Class<?>> subtypeOf(final Class<?> clazz) {
        return (Predicate<Class<?>>)new Predicates.SubtypeOfPredicate((Class)clazz, (Predicates.Predicates$1)null);
    }
    
    public static <T> Predicate<T> in(final Collection<? extends T> target) {
        return (Predicate<T>)new Predicates.InPredicate((Collection)target, (Predicates.Predicates$1)null);
    }
    
    public static <A, B> Predicate<A> compose(final Predicate<B> predicate, final Function<A, ? extends B> function) {
        return (Predicate<A>)new Predicates.CompositionPredicate((Predicate)predicate, (Function)function, (Predicates.Predicates$1)null);
    }
    
    @GwtIncompatible
    public static Predicate<CharSequence> containsPattern(final String pattern) {
        return (Predicate<CharSequence>)new Predicates.ContainsPatternFromStringPredicate(pattern);
    }
    
    @GwtIncompatible("java.util.regex.Pattern")
    public static Predicate<CharSequence> contains(final Pattern pattern) {
        return (Predicate<CharSequence>)new Predicates.ContainsPatternPredicate((CommonPattern)new JdkPattern(pattern));
    }
    
    private static String toStringHelper(final String methodName, final Iterable<?> components) {
        final StringBuilder builder = new StringBuilder("Predicates.").append(methodName).append('(');
        boolean first = true;
        for (final Object o : components) {
            if (!first) {
                builder.append(',');
            }
            builder.append(o);
            first = false;
        }
        return builder.append(')').toString();
    }
    
    private static <T> List<Predicate<? super T>> asList(final Predicate<? super T> first, final Predicate<? super T> second) {
        return (List<Predicate<? super T>>)Arrays.asList(first, second);
    }
    
    private static <T> List<T> defensiveCopy(final T... array) {
        return defensiveCopy(Arrays.asList(array));
    }
    
    static <T> List<T> defensiveCopy(final Iterable<T> iterable) {
        final ArrayList<T> list = new ArrayList<T>();
        for (final T element : iterable) {
            list.add(Preconditions.checkNotNull(element));
        }
        return list;
    }
    
    private Predicates() {
    }
    
    private enum ObjectPredicate implements Predicate<Object>
    {
        ALWAYS_TRUE {
            @Override
            public boolean apply(final Object o) {
                return true;
            }
            
            @Override
            public String toString() {
                return "Predicates.alwaysTrue()";
            }
        }, 
        ALWAYS_FALSE {
            @Override
            public boolean apply(final Object o) {
                return false;
            }
            
            @Override
            public String toString() {
                return "Predicates.alwaysFalse()";
            }
        }, 
        IS_NULL {
            @Override
            public boolean apply(final Object o) {
                return o == null;
            }
            
            @Override
            public String toString() {
                return "Predicates.isNull()";
            }
        }, 
        NOT_NULL {
            @Override
            public boolean apply(final Object o) {
                return o != null;
            }
            
            @Override
            public String toString() {
                return "Predicates.notNull()";
            }
        };
        
         <T> Predicate<T> withNarrowedType() {
            return (Predicate<T>)this;
        }
    }
    
    private static final class NotPredicate<T> implements Predicate<T>, Serializable
    {
        final Predicate<T> predicate;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        NotPredicate(final Predicate<T> predicate) {
            this.predicate = Preconditions.checkNotNull(predicate);
        }
        
        @Override
        public boolean apply(@ParametricNullness final T t) {
            return !this.predicate.apply(t);
        }
        
        @Override
        public int hashCode() {
            return ~this.predicate.hashCode();
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj instanceof NotPredicate) {
                final NotPredicate<?> that = (NotPredicate<?>)obj;
                return this.predicate.equals(that.predicate);
            }
            return false;
        }
        
        @Override
        public String toString() {
            return "Predicates.not(" + this.predicate + ")";
        }
    }
    
    @GwtIncompatible
    private static final class InstanceOfPredicate<T> implements Predicate<T>, Serializable
    {
        private final Class<?> clazz;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        private InstanceOfPredicate(final Class<?> clazz) {
            this.clazz = Preconditions.checkNotNull(clazz);
        }
        
        @Override
        public boolean apply(@ParametricNullness final T o) {
            return this.clazz.isInstance(o);
        }
        
        @Override
        public int hashCode() {
            return this.clazz.hashCode();
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj instanceof InstanceOfPredicate) {
                final InstanceOfPredicate<?> that = (InstanceOfPredicate<?>)obj;
                return this.clazz == that.clazz;
            }
            return false;
        }
        
        @Override
        public String toString() {
            return "Predicates.instanceOf(" + this.clazz.getName() + ")";
        }
    }
}
