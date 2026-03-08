package com.mjukvare.simpleappsettings.core;

import java.lang.annotation.*;

/**
 * Scopes an event handler to a specific setting by enum constant name.
 *
 * <p>Place on any handler implementation class to receive events only for the named setting.
 * Without this annotation, the handler receives events for all settings of its event type.
 *
 * <pre><code>
 *  &#64;Component
 *  &#64;ForSetting("DARK_MODE")
 *  class DarkModeEnabledHandler implements OnFeatureEnabledHandler {
 *      &#64;Override
 *      public void handle(OnFeatureEnabledContext ctx) { ... }
 *  }
 * </code></pre>
 *
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ForSetting {

    /**
     * The enum constant name of the setting this handler is scoped to (e.g. {@code "DARK_MODE"}).
     */
    String value();
}