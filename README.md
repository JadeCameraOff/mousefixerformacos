# Mouse macOS Fixer (by jade)

Client-side Forge mod for Minecraft 1.8.9 that restores separate bindings for the two side buttons on macOS mice.

## Install

Download the mod JAR from this repository or from the Build mod workflow artifact. Copy it to the mods folder of a Forge 1.8.9 profile, then restart Minecraft. In Options → Controls, bind the two side buttons separately.

## How it works

Minecraft 1.8.9 uses LWJGL 2 on macOS. Its Cocoa mouse view reports both side buttons as button ID 2. This mod observes the original Cocoa NSEvent.buttonNumber values and maps them back into Minecraft's mouse input path.

## Source and build

All Java sources, the Objective-C native source, mod metadata, logo, and build script are in the repository root. The build script downloads pinned Forge, LaunchWrapper, ASM, Log4j API, and LWJGL dependencies and verifies their SHA-256 hashes before compiling Java 8 bytecode and a universal ARM64/x86_64 macOS native library.

To build locally, use macOS with JDK 21 and Xcode command line tools, then run python3 build.py from the repository root. The resulting JAR is written to build/libs/Mouse-macOS-Fixer-by-jade-1.8.9-0.2.2.jar.

Every push to main runs the same build in GitHub Actions on macOS 15. The workflow logs the JAR SHA-256 and uploads the JAR as a downloadable artifact.
