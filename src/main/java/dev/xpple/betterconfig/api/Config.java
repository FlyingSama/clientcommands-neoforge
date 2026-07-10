package dev.xpple.betterconfig.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Reimplementation of betterconfig's {@code @Config} annotation for the NeoForge port of
 * clientcommands. Marks a static field as a managed config value.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Config {
    /** Read-only values cannot be modified through the config command. */
    boolean readOnly() default false;

    /** Temporary values are not persisted and are reset when disconnecting. */
    boolean temporary() default false;

    /** Name of a {@code static void onChange(oldValue, newValue)} method invoked after a change. */
    String onChange() default "";

    /** Name of a {@code static boolean condition()} method; the value is only active when it returns true. */
    String condition() default "";

    /** Custom setter used instead of directly assigning the field. */
    Setter setter() default @Setter("");

    /** Names a {@code static void setter(value)} method used to apply changes (e.g. for clamping). */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Setter {
        String value();
    }
}
