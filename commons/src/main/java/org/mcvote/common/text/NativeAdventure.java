package org.mcvote.common.text;

import java.lang.reflect.Method;

public final class NativeAdventure {

    private static final String PACKAGE = "net_kyori_adventure".replace('_', '.');

    private final Class<?> audienceClass;
    private final Object miniMessage;
    private final Method deserialize;
    private final Method sendMessage;

    private NativeAdventure(Class<?> audienceClass, Object miniMessage, Method deserialize, Method sendMessage) {
        this.audienceClass = audienceClass;
        this.miniMessage = miniMessage;
        this.deserialize = deserialize;
        this.sendMessage = sendMessage;
    }

    public static NativeAdventure detect(ClassLoader loader) {
        try {
            Class<?> component = Class.forName(PACKAGE + ".text.Component", false, loader);
            Class<?> audience = Class.forName(PACKAGE + ".audience.Audience", false, loader);
            Class<?> mini = Class.forName(PACKAGE + ".text.minimessage.MiniMessage", true, loader);
            Object instance = mini.getMethod("miniMessage").invoke(null);
            Method deserialize = mini.getMethod("deserialize", String.class);
            Method send = audience.getMethod("sendMessage", component);

            return new NativeAdventure(audience, instance, deserialize, send);
        } catch (Throwable t) {
            return null;
        }
    }

    public boolean isAudience(Object target) {
        return audienceClass.isInstance(target);
    }

    public void send(Object audience, String raw) {
        if (raw == null || raw.isEmpty()) {
            return;
        }

        try {
            sendMessage.invoke(audience, deserialize.invoke(miniMessage, MiniMessageText.prepare(raw)));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not send a message through the platform's Adventure", e);
        }
    }
}
