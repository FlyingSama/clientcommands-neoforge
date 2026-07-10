package net.fabricmc.fabric.api.event;

/**
 * Minimal reimplementation of Fabric API's {@code Event} for the NeoForge port of clientcommands.
 *
 * <p>Only the surface used by clientcommands is provided: {@link #invoker()} and
 * {@link #register(Object)}. Events are fired from mixins via {@code EVENT.invoker()}.
 */
public abstract class Event<T> {
    /**
     * The invoker field. Called to notify all registered listeners. Always kept non-null by
     * implementations so that {@link #invoker()} never returns {@code null}.
     */
    protected volatile T invoker;

    /**
     * Returns the invoker instance used to execute the callback on all registered listeners.
     */
    public final T invoker() {
        return invoker;
    }

    /**
     * Registers a listener to this event.
     */
    public abstract void register(T listener);
}
