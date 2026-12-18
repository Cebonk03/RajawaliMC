// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.collection;

import java.util.Spliterators;
import java.util.Spliterator;
import ca.spottedleaf.concurrentutil.util.ThrowUtil;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.function.Predicate;
import java.util.NoSuchElementException;
import java.util.Iterator;
import java.util.Objects;
import java.lang.invoke.VarHandle;
import java.util.Queue;

public class MultiThreadedQueue<E> implements Queue<E>
{
    protected volatile LinkedNode<E> head;
    protected volatile LinkedNode<E> tail;
    protected static final VarHandle HEAD_HANDLE;
    protected static final VarHandle TAIL_HANDLE;
    
    protected final void setHeadPlain(final LinkedNode<E> newHead) {
        MultiThreadedQueue.HEAD_HANDLE.set(this, (LinkedNode)newHead);
    }
    
    protected final void setHeadOpaque(final LinkedNode<E> newHead) {
        MultiThreadedQueue.HEAD_HANDLE.setOpaque(this, (LinkedNode)newHead);
    }
    
    protected final LinkedNode<E> getHeadPlain() {
        return MultiThreadedQueue.HEAD_HANDLE.get(this);
    }
    
    protected final LinkedNode<E> getHeadOpaque() {
        return MultiThreadedQueue.HEAD_HANDLE.getOpaque(this);
    }
    
    protected final LinkedNode<E> getHeadAcquire() {
        return MultiThreadedQueue.HEAD_HANDLE.getAcquire(this);
    }
    
    protected final void setTailPlain(final LinkedNode<E> newTail) {
        MultiThreadedQueue.TAIL_HANDLE.set(this, (LinkedNode)newTail);
    }
    
    protected final void setTailOpaque(final LinkedNode<E> newTail) {
        MultiThreadedQueue.TAIL_HANDLE.setOpaque(this, (LinkedNode)newTail);
    }
    
    protected final LinkedNode<E> getTailPlain() {
        return MultiThreadedQueue.TAIL_HANDLE.get(this);
    }
    
    protected final LinkedNode<E> getTailOpaque() {
        return MultiThreadedQueue.TAIL_HANDLE.getOpaque(this);
    }
    
    public MultiThreadedQueue() {
        final LinkedNode<E> value = new LinkedNode<E>(null, null);
        this.setHeadPlain(value);
        this.setTailPlain(value);
    }
    
    public MultiThreadedQueue(final Iterable<? extends E> collection) {
        final Iterator<? extends E> elements = collection.iterator();
        if (!elements.hasNext()) {
            final LinkedNode<E> value = new LinkedNode<E>(null, null);
            this.setHeadPlain(value);
            this.setTailPlain(value);
            return;
        }
        LinkedNode<E> tail;
        final LinkedNode<E> head = tail = new LinkedNode<E>(Objects.requireNonNull((Object)elements.next(), "Null element"), null);
        while (elements.hasNext()) {
            final LinkedNode<E> next = new LinkedNode<E>(Objects.requireNonNull(elements.next(), "Null element"), null);
            tail.setNextPlain(next);
            tail = next;
        }
        this.setHeadPlain(head);
        this.setTailPlain(tail);
    }
    
    @Override
    public E remove() throws NoSuchElementException {
        final E ret = this.poll();
        if (ret == null) {
            throw new NoSuchElementException();
        }
        return ret;
    }
    
    @Override
    public boolean add(final E element) {
        return this.offer(element);
    }
    
    public boolean forceAdd(final E element) {
        final LinkedNode<E> node = new LinkedNode<E>(element, null);
        return !this.forceAppendList(node, node);
    }
    
    @Override
    public E element() throws NoSuchElementException {
        final E ret = this.peek();
        if (ret == null) {
            throw new NoSuchElementException();
        }
        return ret;
    }
    
    @Override
    public boolean offer(final E element) {
        Objects.requireNonNull(element, "Null element");
        final LinkedNode<E> node = new LinkedNode<E>(element, null);
        return this.appendList(node, node);
    }
    
    @Override
    public E peek() {
        LinkedNode<E> curr;
        final LinkedNode<E> head = curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                if (this.getHeadOpaque() == head && curr != head) {
                    this.setHeadOpaque(curr);
                }
                return element;
            }
            if (next == null || curr == next) {
                return null;
            }
            curr = next;
        }
    }
    
    @Override
    public E poll() {
        return this.removeHead();
    }
    
    public E pollIf(final Predicate<E> predicate) {
        return this.removeHead(Objects.requireNonNull(predicate, "Null predicate"));
    }
    
    @Override
    public void clear() {
        while (this.poll() != null) {}
    }
    
    public boolean preventAdds() {
        final LinkedNode<E> deadEnd = new LinkedNode<E>(null, null);
        deadEnd.setNextPlain(deadEnd);
        if (!this.appendList(deadEnd, deadEnd)) {
            return false;
        }
        this.setTailPlain(deadEnd);
        return true;
    }
    
    public void allowAdds() {
        LinkedNode<E> tail = this.getTailPlain();
        while (tail != (tail = tail.getNextPlain())) {}
        tail.setNextVolatile(null);
    }
    
    public boolean tryAllowAdds() {
        LinkedNode<E> tail = this.getTailPlain();
        int failures = 0;
        while (true) {
            if (tail != (tail = tail.getNextAcquire())) {
                if (tail == null) {
                    return false;
                }
                continue;
            }
            else {
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
                if (tail == (tail = tail.compareExchangeNextVolatile(tail, null))) {
                    return true;
                }
                if (tail == null) {
                    return false;
                }
                ++failures;
            }
        }
    }
    
    public boolean addOrAllowAdds(final E element) {
        Objects.requireNonNull(element, "Null element");
        int failures = 0;
        final LinkedNode<E> append = new LinkedNode<E>(element, null);
        LinkedNode<E> curr;
        LinkedNode<E> currTail = curr = this.getTailOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (next == null) {
                final LinkedNode<E> compared = curr.compareExchangeNextVolatile(null, append);
                if (compared == null) {
                    if (this.getTailOpaque() == currTail) {
                        this.setTailOpaque(append);
                    }
                    return false;
                }
                ++failures;
                curr = compared;
            }
            else if (next == curr) {
                final LinkedNode<E> compared = curr.compareExchangeNextVolatile(curr, null);
                if (compared == curr) {
                    return true;
                }
                ++failures;
                if (compared == null) {
                    continue;
                }
                curr = compared;
            }
            else if (curr == currTail) {
                curr = next;
            }
            else if (currTail == (currTail = this.getTailOpaque())) {
                curr = next;
            }
            else {
                curr = currTail;
            }
        }
    }
    
    public boolean isAddBlocked() {
        LinkedNode<E> tail = this.getTailOpaque();
        while (true) {
            final LinkedNode<E> next = tail.getNextVolatile();
            if (next == null) {
                return false;
            }
            if (next == tail) {
                return true;
            }
            tail = next;
        }
    }
    
    public E pollOrBlockAdds() {
        int failures = 0;
        LinkedNode<E> curr;
        LinkedNode<E> head = curr = this.getHeadOpaque();
        while (true) {
            final E currentVal = curr.getElementVolatile();
            final LinkedNode<E> next = curr.getNextOpaque();
            if (next == curr) {
                return null;
            }
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (currentVal != null) {
                if (curr.getAndSetElementVolatile(null) != null) {
                    if (this.getHeadOpaque() == head) {
                        this.setHeadOpaque((next != null) ? next : curr);
                    }
                    return currentVal;
                }
                ++failures;
            }
            else if (next == null) {
                if (curr != head && this.getHeadOpaque() == head) {
                    this.setHeadOpaque(curr);
                }
                final LinkedNode<E> compared = curr.compareExchangeNextVolatile(null, curr);
                if (compared == null) {
                    return null;
                }
                curr = compared;
                ++failures;
            }
            else if (head == curr) {
                curr = next;
            }
            else if (head == (head = this.getHeadOpaque())) {
                curr = next;
            }
            else {
                curr = head;
            }
        }
    }
    
    @Override
    public boolean remove(final Object object) {
        Objects.requireNonNull(object, "Null object to remove");
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null && (element == object || element.equals(object)) && curr.getAndSetElementVolatile(null) == element) {
                return true;
            }
            if (next == curr || next == null) {
                return false;
            }
            curr = next;
        }
    }
    
    @Override
    public boolean removeIf(final Predicate<? super E> filter) {
        Objects.requireNonNull(filter, "Null filter");
        boolean ret = false;
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret |= (filter.test(element) && curr.getAndSetElementVolatile(null) == element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret;
    }
    
    @Override
    public boolean removeAll(final Collection<?> collection) {
        Objects.requireNonNull(collection, "Null collection");
        boolean ret = false;
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret |= (collection.contains(element) && curr.getAndSetElementVolatile(null) == element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret;
    }
    
    @Override
    public boolean retainAll(final Collection<?> collection) {
        Objects.requireNonNull(collection, "Null collection");
        boolean ret = false;
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret |= (!collection.contains(element) && curr.getAndSetElementVolatile(null) == element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret;
    }
    
    @Override
    public Object[] toArray() {
        final List<E> ret = new ArrayList<E>();
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret.add(element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret.toArray();
    }
    
    @Override
    public <T> T[] toArray(final T[] array) {
        final List<T> ret = new ArrayList<T>();
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret.add((T)element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret.toArray(array);
    }
    
    @Override
    public <T> T[] toArray(final IntFunction<T[]> generator) {
        Objects.requireNonNull(generator, "Null generator");
        final List<T> ret = new ArrayList<T>();
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ret.add((T)element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return ret.toArray(generator);
    }
    
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder();
        builder.append("MultiThreadedQueue: {elements: {");
        int deadEntries = 0;
        int totalEntries = 0;
        int aliveEntries = 0;
        boolean addLocked = false;
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element == null) {
                ++deadEntries;
            }
            else {
                ++aliveEntries;
            }
            if (totalEntries != 0) {
                builder.append(", ");
            }
            builder.append(totalEntries).append(": \"").append(element).append('\"');
            if (next == null) {
                break;
            }
            if (curr == next) {
                addLocked = true;
                break;
            }
            curr = next;
            ++totalEntries;
        }
        builder.append("}, total_entries: \"").append(totalEntries).append("\", alive_entries: \"").append(aliveEntries).append("\", dead_entries:").append(deadEntries).append("\", add_locked: \"").append(addLocked).append("\"}");
        return builder.toString();
    }
    
    @Override
    public boolean addAll(final Collection<? extends E> collection) {
        return this.addAll((Iterable<? extends E>)collection);
    }
    
    public boolean addAll(final Iterable<? extends E> iterable) {
        Objects.requireNonNull(iterable, "Null iterable");
        final Iterator<? extends E> elements = iterable.iterator();
        if (!elements.hasNext()) {
            return false;
        }
        LinkedNode<E> tail;
        final LinkedNode<E> head = tail = new LinkedNode<E>(Objects.requireNonNull((Object)elements.next(), "Null element"), null);
        while (elements.hasNext()) {
            final LinkedNode<E> next = new LinkedNode<E>(Objects.requireNonNull(elements.next(), "Null element"), null);
            tail.setNextPlain(next);
            tail = next;
        }
        return this.appendList(head, tail);
    }
    
    public boolean addAll(final E[] items) {
        return this.addAll(items, 0, items.length);
    }
    
    public boolean addAll(final E[] items, final int off, final int len) {
        Objects.checkFromIndexSize(off, len, items.length);
        if (len == 0) {
            return false;
        }
        LinkedNode<E> tail;
        final LinkedNode<E> head = tail = new LinkedNode<E>(Objects.requireNonNull(items[off], "Null element"), null);
        for (int i = 1; i < len; ++i) {
            final LinkedNode<E> next = new LinkedNode<E>(Objects.requireNonNull(items[off + i], "Null element"), null);
            tail.setNextPlain(next);
            tail = next;
        }
        return this.appendList(head, tail);
    }
    
    @Override
    public boolean containsAll(final Collection<?> collection) {
        Objects.requireNonNull(collection, "Null collection");
        for (final Object element : collection) {
            if (!this.contains(element)) {
                return false;
            }
        }
        return false;
    }
    
    @Override
    public Iterator<E> iterator() {
        return (Iterator<E>)new MultiThreadedQueue.LinkedIterator((LinkedNode)this.getHeadOpaque());
    }
    
    @Override
    public int size() {
        int size = 0;
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                ++size;
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
        return size;
    }
    
    @Override
    public boolean isEmpty() {
        return this.peek() == null;
    }
    
    @Override
    public boolean contains(final Object object) {
        Objects.requireNonNull(object, "Null object");
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null && (element == object || element.equals(object))) {
                return true;
            }
            if (next == null || next == curr) {
                return false;
            }
            curr = next;
        }
    }
    
    public E find(final Predicate<E> predicate) {
        Objects.requireNonNull(predicate, "Null predicate");
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null && predicate.test(element)) {
                return element;
            }
            if (next == null || next == curr) {
                return null;
            }
            curr = next;
        }
    }
    
    @Override
    public void forEach(final Consumer<? super E> action) {
        Objects.requireNonNull(action, "Null action");
        LinkedNode<E> curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E element = curr.getElementPlain();
            if (element != null) {
                action.accept(element);
            }
            if (next == null || next == curr) {
                break;
            }
            curr = next;
        }
    }
    
    protected final boolean forceAppendList(final LinkedNode<E> head, final LinkedNode<E> tail) {
        int failures = 0;
        LinkedNode<E> curr;
        LinkedNode<E> currTail = curr = this.getTailOpaque();
        LinkedNode<E> next;
        while (true) {
            next = curr.getNextVolatile();
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (next == null || next == curr) {
                final LinkedNode<E> compared = curr.compareExchangeNextVolatile(next, head);
                if (compared == next) {
                    break;
                }
                ++failures;
                curr = compared;
            }
            else if (curr == currTail) {
                curr = next;
            }
            else if (currTail == (currTail = this.getTailOpaque())) {
                curr = next;
            }
            else {
                curr = currTail;
            }
        }
        if (this.getTailOpaque() == currTail) {
            this.setTailOpaque(tail);
        }
        return next != curr;
    }
    
    protected final boolean appendList(final LinkedNode<E> head, final LinkedNode<E> tail) {
        int failures = 0;
        LinkedNode<E> curr;
        LinkedNode<E> currTail = curr = this.getTailOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            if (next == curr) {
                return false;
            }
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (next == null) {
                final LinkedNode<E> compared = curr.compareExchangeNextVolatile(null, head);
                if (compared == null) {
                    if (this.getTailOpaque() == currTail) {
                        this.setTailOpaque(tail);
                    }
                    return true;
                }
                ++failures;
                curr = compared;
            }
            else if (curr == currTail) {
                curr = next;
            }
            else if (currTail == (currTail = this.getTailOpaque())) {
                curr = next;
            }
            else {
                curr = currTail;
            }
        }
    }
    
    protected final E removeHead(final Predicate<E> predicate) {
        int failures = 0;
        LinkedNode<E> curr;
        LinkedNode<E> head = curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E currentVal = curr.getElementPlain();
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (currentVal != null) {
                if (!predicate.test(currentVal)) {
                    if (curr != head && this.getHeadOpaque() == head) {
                        this.setHeadOpaque(curr);
                    }
                    return null;
                }
                if (curr.getAndSetElementVolatile(null) != null) {
                    if (this.getHeadOpaque() == head) {
                        this.setHeadOpaque((next != null) ? next : curr);
                    }
                    return currentVal;
                }
                if (curr == (curr = next) || next == null) {
                    return null;
                }
                ++failures;
            }
            else {
                if (curr == next || next == null) {
                    if (curr != head && this.getHeadOpaque() == head) {
                        this.setHeadOpaque(curr);
                    }
                    return null;
                }
                if (head == curr) {
                    curr = next;
                }
                else if (head == (head = this.getHeadOpaque())) {
                    curr = next;
                }
                else {
                    curr = head;
                }
            }
        }
    }
    
    protected final E removeHead() {
        int failures = 0;
        LinkedNode<E> curr;
        LinkedNode<E> head = curr = this.getHeadOpaque();
        while (true) {
            final LinkedNode<E> next = curr.getNextVolatile();
            final E currentVal = curr.getElementPlain();
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
            if (currentVal != null) {
                if (curr.getAndSetElementVolatile(null) != null) {
                    if (this.getHeadOpaque() == head) {
                        this.setHeadOpaque((next != null) ? next : curr);
                    }
                    return currentVal;
                }
                if (curr == (curr = next) || next == null) {
                    return null;
                }
                ++failures;
            }
            else {
                if (curr == next || next == null) {
                    if (curr != head && this.getHeadOpaque() == head) {
                        this.setHeadOpaque(curr);
                    }
                    return null;
                }
                if (head == curr) {
                    curr = next;
                }
                else if (head == (head = this.getHeadOpaque())) {
                    curr = next;
                }
                else {
                    curr = head;
                }
            }
        }
    }
    
    public int drain(final Consumer<E> consumer) {
        return this.drain(consumer, false, ThrowUtil::throwUnchecked);
    }
    
    public int drain(final Consumer<E> consumer, final boolean preventAdds) {
        return this.drain(consumer, preventAdds, ThrowUtil::throwUnchecked);
    }
    
    public int drain(final Consumer<E> consumer, final boolean preventAdds, final Consumer<Throwable> exceptionHandler) {
        Objects.requireNonNull(consumer, "Null consumer");
        Objects.requireNonNull(exceptionHandler, "Null exception handler");
        int total = 0;
        LinkedNode<E> curr;
        final LinkedNode<E> head = curr = this.getHeadAcquire();
        while (true) {
            final E currentVal = curr.getElementPlain();
            LinkedNode<E> next = curr.getNextVolatile();
            if (next == curr) {
                break;
            }
            if (currentVal == null) {
                if (next == null) {
                    if (!preventAdds || (next = curr.compareExchangeNextVolatile(null, curr)) == null) {
                        break;
                    }
                    curr = next;
                }
                else {
                    curr = next;
                }
            }
            else {
                try {
                    consumer.accept(currentVal);
                }
                catch (final Exception ex) {
                    this.setHeadOpaque((next != null) ? next : curr);
                    curr.setElementOpaque(null);
                    exceptionHandler.accept(ex);
                }
                curr.setElementOpaque(null);
                ++total;
                if (next == null) {
                    if (!preventAdds || (next = curr.compareExchangeNextVolatile(null, curr)) == null) {
                        break;
                    }
                    curr = next;
                }
                else {
                    curr = next;
                }
            }
        }
        if (curr != head) {
            this.setHeadOpaque(curr);
        }
        return total;
    }
    
    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator((Collection<? extends E>)this, 4368);
    }
    
    static {
        HEAD_HANDLE = ConcurrentUtil.getVarHandle(MultiThreadedQueue.class, "head", LinkedNode.class);
        TAIL_HANDLE = ConcurrentUtil.getVarHandle(MultiThreadedQueue.class, "tail", LinkedNode.class);
    }
    
    protected static final class LinkedNode<E>
    {
        protected volatile Object element;
        protected volatile LinkedNode<E> next;
        protected static final VarHandle ELEMENT_HANDLE;
        protected static final VarHandle NEXT_HANDLE;
        
        protected LinkedNode(final Object element, final LinkedNode<E> next) {
            LinkedNode.ELEMENT_HANDLE.set(this, element);
            LinkedNode.NEXT_HANDLE.set(this, (LinkedNode)next);
        }
        
        protected final E getElementPlain() {
            return (E)LinkedNode.ELEMENT_HANDLE.get(this);
        }
        
        protected final E getElementVolatile() {
            return (E)LinkedNode.ELEMENT_HANDLE.getVolatile(this);
        }
        
        protected final void setElementPlain(final E update) {
            LinkedNode.ELEMENT_HANDLE.set(this, (Object)update);
        }
        
        protected final void setElementOpaque(final E update) {
            LinkedNode.ELEMENT_HANDLE.setOpaque(this, (Object)update);
        }
        
        protected final void setElementVolatile(final E update) {
            LinkedNode.ELEMENT_HANDLE.setVolatile(this, (Object)update);
        }
        
        protected final E getAndSetElementVolatile(final E update) {
            return (E)LinkedNode.ELEMENT_HANDLE.getAndSet(this, (Object)update);
        }
        
        protected final E compareExchangeElementVolatile(final E expect, final E update) {
            return (E)LinkedNode.ELEMENT_HANDLE.compareAndExchange(this, (Object)expect, (Object)update);
        }
        
        protected final LinkedNode<E> getNextPlain() {
            return LinkedNode.NEXT_HANDLE.get(this);
        }
        
        protected final LinkedNode<E> getNextOpaque() {
            return LinkedNode.NEXT_HANDLE.getOpaque(this);
        }
        
        protected final LinkedNode<E> getNextAcquire() {
            return LinkedNode.NEXT_HANDLE.getAcquire(this);
        }
        
        protected final LinkedNode<E> getNextVolatile() {
            return LinkedNode.NEXT_HANDLE.getVolatile(this);
        }
        
        protected final void setNextPlain(final LinkedNode<E> next) {
            LinkedNode.NEXT_HANDLE.set(this, (LinkedNode)next);
        }
        
        protected final void setNextVolatile(final LinkedNode<E> next) {
            LinkedNode.NEXT_HANDLE.setVolatile(this, (LinkedNode)next);
        }
        
        protected final LinkedNode<E> compareExchangeNextVolatile(final LinkedNode<E> expect, final LinkedNode<E> set) {
            return LinkedNode.NEXT_HANDLE.compareAndExchange(this, (LinkedNode)expect, (LinkedNode)set);
        }
        
        static {
            ELEMENT_HANDLE = ConcurrentUtil.getVarHandle(LinkedNode.class, "element", Object.class);
            NEXT_HANDLE = ConcurrentUtil.getVarHandle(LinkedNode.class, "next", LinkedNode.class);
        }
    }
}
