package ru.bestlion.mousefix;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class RawButtonBridge {
    private static final Logger LOGGER = LogManager.getLogger("MouseMacOSFixer");
    private static boolean initialized;
    private static long cachedEventNanos = Long.MIN_VALUE;
    private static int cachedEventButton;
    private static int largestButton = 2;

    private RawButtonBridge() { }

    public static synchronized boolean initialize() {
        if (initialized) return true;
        if (!System.getProperty("os.name", "").toLowerCase().contains("mac")) return false;
        String arch = System.getProperty("os.arch", "").toLowerCase();
        if (!(arch.contains("aarch64") || arch.contains("arm64") || arch.contains("x86_64") || arch.contains("amd64"))) {
            LOGGER.warn("Unsupported macOS architecture for raw input bridge: {}", arch);
            return false;
        }
        String resource = "/native/macos/libmacmousebuttonfix.dylib";
        try {
            File nativeFile = File.createTempFile("macmousebuttonfix-", ".dylib");
            nativeFile.deleteOnExit();
            InputStream input = RawButtonBridge.class.getResourceAsStream(resource);
            if (input == null) throw new IllegalStateException("Missing native resource " + resource);
            try (InputStream in = input; FileOutputStream out = new FileOutputStream(nativeFile)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            System.load(nativeFile.getAbsolutePath());
            install0();
            initialized = true;
            LOGGER.info("Installed Cocoa local mouse monitor ({}); raw NSEvent buttonNumber values will be used.", arch);
            return true;
        } catch (Throwable failure) {
            LOGGER.error("Could not initialize native mouse bridge", failure);
            return false;
        }
    }

    private static native void install0();
    private static native int poll0();

    public static int getEventButton() {
        int original = Mouse.getEventButton();
        long eventNanos = Mouse.getEventNanoseconds();
        if (eventNanos == cachedEventNanos) return cachedEventButton;
        cachedEventNanos = eventNanos;
        cachedEventButton = original;
        if (!initialized || original != 2) return original;
        int raw = poll0();
        if (raw < 0) return original;
        int button = raw >>> 1;
        boolean down = (raw & 1) != 0;
        largestButton = Math.max(largestButton, button);
        cachedEventButton = button;
        LOGGER.info("Raw Cocoa mouse event: buttonNumber={} state={} (LWJGL2 had collapsed it to 2)", button, down ? "down" : "up");
        return button;
    }

    public static String getButtonName(int button) {
        if (button <= 2) return Mouse.getButtonName(button);
        return "Button " + (button + 1);
    }

    public static int getButtonCount() {
        return Math.max(Mouse.getButtonCount(), largestButton + 1);
    }

}
