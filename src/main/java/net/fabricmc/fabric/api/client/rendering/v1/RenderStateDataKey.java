package net.fabricmc.fabric.api.client.rendering.v1;

import net.minecraft.client.renderer.state.LevelRenderState;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * Shim of Fabric API's {@code RenderStateDataKey}, which lets custom data be attached to a
 * {@link LevelRenderState} during render-state extraction and read back later in the same frame.
 *
 * <p>Fabric adds {@code setData}/{@code getData} to the render state itself; here the storage lives
 * in the key (a {@link WeakHashMap} keyed by render-state instance) to avoid a mixin. Call
 * {@link #set(LevelRenderState, Object)} / {@link #get(LevelRenderState)} instead of
 * {@code state.setData(...)} / {@code state.getData(...)}.
 */
public final class RenderStateDataKey<T> {
    private final Map<LevelRenderState, T> store = Collections.synchronizedMap(new WeakHashMap<>());

    private RenderStateDataKey() {
    }

    public static <T> RenderStateDataKey<T> create(Supplier<String> debugName) {
        return new RenderStateDataKey<>();
    }

    public void set(LevelRenderState state, T value) {
        store.put(state, value);
    }

    public T get(LevelRenderState state) {
        return store.get(state);
    }
}
