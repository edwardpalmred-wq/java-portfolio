package portfolio.collections;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.Objects;
import java.util.RandomAccess;

/**
 * An array-backed list with geometric growth. The live elements are in [0, size).
 * AbstractList provides iterators and views in terms of the indexed operations.
 */
public final class MyArrayList<E> extends AbstractList<E> implements RandomAccess {
    private Object[] elements;
    private int size;

    public MyArrayList() {
        this(10);
    }

    public MyArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Negative capacity");
        }
        elements = new Object[initialCapacity];
    }

    @Override
    public int size() {
        return size;
    }

    public int capacity() {
        return elements.length;
    }

    public void ensureCapacity(int minimum) {
        if (minimum > capacity()) {
            // Use a long so doubling a large capacity cannot wrap to a negative size.
            long doubled = 2L * capacity();
            int target = (int) Math.min(Integer.MAX_VALUE, Math.max(minimum, doubled));
            elements = Arrays.copyOf(elements, target);
        }
    }

    public void trimToSize() {
        if (size < capacity()) {
            elements = Arrays.copyOf(elements, size);
        }
    }

    @Override
    @SuppressWarnings("unchecked") // Only add and set write values, both of type E.
    public E get(int index) {
        Objects.checkIndex(index, size);
        return (E) elements[index];
    }

    @Override
    public E set(int index, E element) {
        E previous = get(index);
        elements[index] = element;
        return previous;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(index);
        }
        ensureCapacity(Math.addExact(size, 1));
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }
        elements[index] = element;
        size++;
        modCount++;
    }

    @Override
    public E remove(int index) {
        E removed = get(index);
        removeRange(index, index + 1);
        return removed;
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        Objects.checkFromToIndex(fromIndex, toIndex, size);
        int count = toIndex - fromIndex;
        if (count == 0) {
            return;
        }
        for (int i = fromIndex; i < size - count; i++) {
            elements[i] = elements[i + count];
        }
        // Release references in the slots that are no longer part of the list.
        Arrays.fill(elements, size - count, size, null);
        size -= count;
        modCount++;
    }

    @Override
    public int indexOf(Object value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(value, elements[i])) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elements, size);
    }

    /** Return a shallow copy with its own backing array. */
    public MyArrayList<E> copy() {
        MyArrayList<E> result = new MyArrayList<>(size);
        result.addAll(this);
        return result;
    }
}
