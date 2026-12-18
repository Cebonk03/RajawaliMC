// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.Collection;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

class AsyncHelper
{
    private final ExecutorService exec;
    
    AsyncHelper(final int threads) {
        if (threads <= 0) {
            throw new IllegalArgumentException("Really.. no threads to process things? What do you want me to use a genie?");
        }
        if (threads == 1) {
            this.exec = Executors.newSingleThreadExecutor();
        }
        else {
            this.exec = Executors.newWorkStealingPool(threads);
        }
    }
    
    public <I> void consumeAll(final Collection<? extends I> inputs, final Function<I, String> namer, final Consumer<I> consumer) {
        final Function<I, Pair<String, Callable<Void>>> toCallable = (Function<I, Pair<String, Callable<Void>>>)(i -> new Pair(namer.apply(i), () -> {
            consumer.accept(i);
            return null;
        }));
        this.invokeAll((Collection<Pair<String, ? extends Callable<Object>>>)inputs.stream().map((Function<? super I, ?>)toCallable).collect((Collector<? super Object, ?, Collection<Pair<String, ? extends Callable<O>>>>)Collectors.toList()));
    }
    
    public <I, O> List<O> invokeAll(final Collection<? extends I> inputs, final Function<I, String> namer, final Function<I, O> converter) {
        final Function<I, Pair<String, Callable<O>>> toCallable = (Function<I, Pair<String, Callable<O>>>)(i -> new Pair(namer.apply(i), () -> converter.apply(i)));
        return this.invokeAll((Collection<Pair<String, ? extends Callable<O>>>)inputs.stream().map((Function<? super I, ?>)toCallable).collect((Collector<? super Object, ?, Collection<Pair<String, ? extends Callable<O>>>>)Collectors.toList()));
    }
    
    public <O> List<O> invokeAll(final Collection<Pair<String, ? extends Callable<O>>> tasks) {
        final List<O> ret = new ArrayList<O>(tasks.size());
        final List<Pair<String, Future<O>>> processed = new ArrayList<Pair<String, Future<O>>>(tasks.size());
        for (final Pair<String, ? extends Callable<O>> task : tasks) {
            processed.add(new Pair<String, Future<O>>(task.getLeft(), this.exec.submit((Callable<O>)task.getRight())));
        }
        for (final Pair<String, Future<O>> future : processed) {
            try {
                final O done = future.getRight().get();
                if (done == null) {
                    continue;
                }
                ret.add(done);
            }
            catch (final InterruptedException | ExecutionException e) {
                throw new RuntimeException("Failed to execute task " + future.getLeft(), e);
            }
        }
        return ret;
    }
    
    public void shutdown() {
        this.exec.shutdown();
    }
}
