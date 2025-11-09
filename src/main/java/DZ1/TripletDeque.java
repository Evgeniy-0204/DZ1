package DZ1;

import java.util.*;
import java.util.Collection;

public class TripletDeque<E> implements Deque<E>, Containerable {

    private static class Container<T> {
        Object[] bucket;
        Container<T> following;
        Container<T> previous;
        int counter;

        Container(int capacity) {
            bucket = new Object[capacity];
            counter = 0;
        }

        T removeAt(int pos) {
            T item = (T) bucket[pos];
            for (int idx = pos; idx < counter - 1; idx++) {
                bucket[idx] = bucket[idx + 1];
            }
            bucket[counter - 1] = null;
            counter--;
            return item;
        }

        int findElement(Object o) {
            for (int idx = 0; idx < counter; idx++) {
                if (Objects.equals(o, bucket[idx])) {
                    return idx;
                }
            }
            return -1;
        }

        boolean isEmpty() {
            return counter == 0;
        }

        boolean isFull() {
            return counter == bucket.length;
        }

        T getLast() {
            if (counter == 0) {
                throw new NoSuchElementException();
            }
            return (T) bucket[counter - 1];
        }

        T getFirst() {
            if (counter == 0) {
                throw new NoSuchElementException();
            }
            return (T) bucket[0];
        }

        T removeLast() {
            if (counter == 0) {
                throw new NoSuchElementException();
            }
            T item = (T) bucket[counter - 1];
            bucket[counter - 1] = null;
            counter--;
            return item;
        }

        T removeFirst() {
            if (counter == 0) {
                throw new NoSuchElementException();
            }
            T item = (T) bucket[0];
            for (int idx = 0; idx < counter - 1; idx++) {
                bucket[idx] = bucket[idx + 1];
            }
            bucket[counter - 1] = null;
            counter--;
            return item;
        }

        void addLast(T element) {
            bucket[counter] = element;
            counter++;
        }

        void addFirst(T element) {
            for (int idx = counter; idx > 0; idx--) {
                bucket[idx] = bucket[idx - 1];
            }
            bucket[0] = element;
            counter++;
        }
    }

    private Container<E> head;
    private Container<E> tail;
    private int segmentSize;
    private int limit;
    private int total;

    public TripletDeque() {
        this(1000, 5);
    }

    public TripletDeque(int maxSize) {
        this(maxSize, 5);
    }

    public TripletDeque(int maxSize, int containerCapacity) {
        this.limit = maxSize;
        this.segmentSize = containerCapacity;
        this.total = 0;
        head = new Container<>(segmentSize);
        tail = head;
    }

    @Override
    public Object[] getContainerByIndex(int index) {
        Container<E> node = head;
        for (int step = 0; step < index; step++) {
            if (node == null) {
                return null;
            }
            node = node.following;
        }
        if (node != null) {
            return node.bucket;
        } else {
            return null;
        }
    }

    @Override
    public void addLast(E e) {
        if (e == null) {
            throw new NullPointerException();
        }
        if (total >= limit) {
            throw new IllegalStateException("Очередь заполнена!");
        }

        if (tail.isFull()) {
            Container<E> fresh = new Container<>(segmentSize);
            fresh.previous = tail;
            tail.following = fresh;
            tail = fresh;
        }

        tail.addLast(e);
        total++;
    }

    @Override
    public void addFirst(E e) {
        if (e == null) {
            throw new NullPointerException();
        }
        if (total >= limit) {
            throw new IllegalStateException("Deque is full");
        }

        if (head.isFull()) {
            Container<E> fresh = new Container<>(segmentSize);
            fresh.following = head;
            head.previous = fresh;
            head = fresh;
        }

        head.addFirst(e);
        total++;
    }

    @Override
    public boolean offerLast(E e) {
        if (e == null) {
            return false;
        }
        try {
            addLast(e);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public boolean offerFirst(E e) {
        if (e == null) {
            return false;
        }
        try {
            addFirst(e);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public E removeLast() {
        if (total == 0) {
            throw new NoSuchElementException();
        }

        E item = tail.removeLast();
        total--;

        if (tail.isEmpty() && tail.previous != null) {
            tail = tail.previous;
            tail.following = null;
        }

        return item;
    }

    @Override
    public E removeFirst() {
        if (total == 0) {
            throw new NoSuchElementException();
        }
        E item = head.removeFirst();
        total--;
        if (head.isEmpty() && head.following != null) {
            head = head.following;
            head.previous = null;
        }
        return item;
    }

    @Override
    public E pollLast() {
        if (total == 0) {
            return null;
        } else {
            return removeLast();
        }
    }

    @Override
    public E pollFirst() {
        if (total == 0) {
            return null;
        } else {
            return removeFirst();
        }
    }

    @Override
    public E getLast() {
        if (total == 0) {
            throw new NoSuchElementException();
        }
        return tail.getLast();
    }

    @Override
    public E getFirst() {
        if (total == 0) {
            throw new NoSuchElementException();
        }
        return head.getFirst();
    }

    @Override
    public E peekLast() {
        if (total == 0) {
            return null;
        } else {
            return tail.getLast();
        }
    }

    @Override
    public E peekFirst() {
        if (total == 0) {
            return null;
        } else {
            return head.getFirst();
        }
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        if (o == null) {
            return false;
        }

        Container<E> node = tail;
        while (node != null) {
            int pos = node.findElement(o);
            if (pos != -1) {
                node.removeAt(pos);
                total--;

                if (node.isEmpty()) {
                    detachContainer(node);
                }
                return true;
            }
            node = node.previous;
        }
        return false;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        if (o == null) {
            return false;
        }

        Container<E> node = head;
        while (node != null) {
            int pos = node.findElement(o);
            if (pos != -1) {
                node.removeAt(pos);
                total--;

                if (node.isEmpty()) {
                    detachContainer(node);
                }
                return true;
            }
            node = node.following;
        }
        return false;
    }

    private void detachContainer(Container<E> blk) {
        if (blk.previous != null) {
            blk.previous.following = blk.following;
        }
        if (blk.following != null) {
            blk.following.previous = blk.previous;
        }
        if (blk == head) {
            head = blk.following;
        }
        if (blk == tail) {
            tail = blk.previous;
        }

        if (head == null) {
            head = new Container<>(segmentSize);
            tail = head;
        }
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }

        Container<E> node = head;
        while (node != null) {
            if (node.findElement(o) != -1) {
                return true;
            }
            node = node.following;
        }
        return false;
    }

    @Override
    public int size() {
        return total;
    }

    @Override
    public boolean isEmpty() {
        return total == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Container<E> currNode = head;
            private int currIndex = 0;
            private int emitted = 0;

            @Override
            public boolean hasNext() {
                return emitted < total;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                while (currIndex >= currNode.counter) {
                    currNode = currNode.following;
                    currIndex = 0;
                    if (currNode == null) {
                        throw new NoSuchElementException();
                    }
                }

                E item = (E) currNode.bucket[currIndex];
                currIndex++;
                emitted++;
                return item;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException("Iterator.remove() не реализован");
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        throw new UnsupportedOperationException("Метод descendingIterator не реализован");
    }

    @Override
    public void clear() {
        head = new Container<>(segmentSize);
        tail = head;
        total = 0;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        for (E e : c) {
            addLast(e);
        }
        return true;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[total];
        Iterator<E> it = iterator();
        for (int idx = 0; idx < total; idx++) {
            result[idx] = it.next();
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < total) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), total);
        }

        Iterator<E> it = iterator();
        for (int idx = 0; idx < total; idx++) {
            a[idx] = (T) it.next();
        }

        if (a.length > total) {
            a[total] = null;
        }

        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            while (remove(o)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            E item = it.next();
            if (!c.contains(item)) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }
}