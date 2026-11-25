# Mouse macOS Fixer (by jade)

This client-only Forge mod fixes macOS side buttons being reported as the same mouse button in Minecraft 1.8.9.

## Install

Copy `dist/Mouse-macOS-Fixer-by-jade-1.8.9-0.2.2.jar` into the `mods` folder for a Forge 1.8.9 instance, then restart Minecraft. The JAR includes a universal macOS native library for Apple Silicon and Intel Macs and the mod logo.

In Options → Controls, assign each side button independently. The mod logs the original Cocoa `buttonNumber` values in the Minecraft log to help diagnose other mice.

## Why this is needed

Minecraft 1.8.9 uses LWJGL 2 on macOS. Its native Cocoa view hardcodes every `otherMouseDown` and `otherMouseUp` event to button ID `2`. Newer Minecraft uses GLFW, whose Cocoa backend forwards `NSEvent.buttonNumber`. The mod observes those Cocoa events before LWJGL 2 collapses the ID, then substitutes the original ID in Minecraft's mouse input consumers.

## Build

Run `python3 build.py` on macOS with JDK 21 and Xcode command line tools. The script downloads the exact Forge, LaunchWrapper, ASM, Log4j API, and LWJGL compile libraries and checks each SHA-256 digest before use. It compiles Java 8 bytecode and builds the universal ARM64/x86_64 Cocoa bridge from `src/main/native/macos/RawMouseMonitor.m`.

Every push to `main` also runs the GitHub Actions build on macOS. Open the repository's Actions tab and select the latest **Build mod** run to see the build log and download its JAR artifact.

The version 0.2.2 JAR published on Modrinth is included in this repository for comparison. The Java class files, manifest, and resources from a local rebuild with JDK 21 match that JAR. The native library is compiled from the included Objective-C source by the macOS toolchain.
