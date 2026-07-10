package net.fabricmc.fabric.api.event;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.function.Function;

/**
 * Minimal reimplementation of Fabric API's {@code EventFactory} for the NeoForge port of
 * clientcommands. Only {@link #createArrayBacked(Class, Function)} is provided, matching the
 * single factory method clientcommands uses.
 */
public final class EventFactory {
    private EventFactory() {
    }

    public static <T> Event<T> createArrayBacked(Class<T> type, Function<T[], T> invokerFactory) {
        return new ArrayBackedEvent<>(type, invokerFactory);
    }

    private static final class ArrayBackedEvent<T> extends Event<T> {
        private final Class<T> type;
        private final Function<T[], T> invokerFactory;
        private final Object lock = new Object();
        private T[] handlers;

        @SuppressWarnings("unchecked")
        ArrayBackedEvent(Class<T> type, Function<T[], T> invokerFactory) {
            this.type = type;
            this.invokerFactory = invokerFactory;
            this.handlers = (T[]) Array.newInstance(type, 0);
            update();
        }

        @Override
        public void register(T listener) {
            if (listener == null) {
                throw new NullPointerException("Tried to register a null listener!");
            }
            synchronized (lock) {
                T[] newHandlers = Arrays.copyOf(handlers, handlers.length + 1);
                newHandlers[handlers.length] = listener;
                handlers = newHandlers;
                update();
            }
        }

        private void update() {
            this.invoker = invokerFactory.apply(handlers);
        }
    }
}
