#!/usr/bin/env python3

from pathlib import Path
import hashlib
import os
import platform
import shutil
import subprocess
import urllib.request

ROOT = Path(__file__).resolve().parent
BUILD = ROOT / "build"
DEPENDENCIES = {
    "forge-1.8.9.jar": (
        "https://maven.minecraftforge.net/net/minecraftforge/forge/1.8.9-11.15.1.2318-1.8.9/forge-1.8.9-11.15.1.2318-1.8.9-universal.jar",
        "596512ad5f12f95d8a3170321543d4455d23b8fe649c68580c5f828fe74f6668",
    ),
    "launchwrapper-1.12.jar": (
        "https://libraries.minecraft.net/net/minecraft/launchwrapper/1.12/launchwrapper-1.12.jar",
        "57f402b626d16cc2705bf2a37add7adbb074f0ca3b3102fa6e23aa303dae682f",
    ),
    "asm-all-5.0.3.jar": (
        "https://repo.maven.apache.org/maven2/org/ow2/asm/asm-all/5.0.3/asm-all-5.0.3.jar",
        "09d44e6adddaab9fd89ea3164c439f71c755769fa8d3a940352ab3d2003b98ff",
    ),
    "log4j-api-2.0-beta9.jar": (
        "https://repo.maven.apache.org/maven2/org/apache/logging/log4j/log4j-api/2.0-beta9/log4j-api-2.0-beta9.jar",
        "eb0ca9bdd938f80711152a758d6bc331a8b0d769199d457294dc67ed03f73498",
    ),
    "lwjgl-2.9.4-nightly-20150209.jar": (
        "https://libraries.minecraft.net/org/lwjgl/lwjgl/lwjgl/2.9.4-nightly-20150209/lwjgl-2.9.4-nightly-20150209.jar",
        "833e721817f70d1445eec13d8ce5a86e12af70efac5014356302e2bbc68b3fe2",
    ),
}


def dependency_path(name, url, expected_hash):
    path = BUILD / "dependencies" / name
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.is_file() and hashlib.sha256(path.read_bytes()).hexdigest() == expected_hash:
        return path
    request = urllib.request.Request(url, headers={"User-Agent": "MouseMacOSFixer build"})
    try:
        with urllib.request.urlopen(request, timeout=60) as response, path.open("wb") as output:
            shutil.copyfileobj(response, output)
    except Exception as error:
        raise SystemExit("Unable to download " + name + " from " + url + ": " + str(error)) from error
    actual_hash = hashlib.sha256(path.read_bytes()).hexdigest()
    if actual_hash != expected_hash:
        path.unlink(missing_ok=True)
        raise SystemExit("SHA-256 mismatch for " + name)
    return path


if platform.system() != "Darwin" or not shutil.which("clang") or not shutil.which("javac") or not shutil.which("xcrun"):
    raise SystemExit("Build requires macOS, a JDK, and Xcode command line tools.")

dependencies = [dependency_path(name, *details) for name, details in DEPENDENCIES.items()]
classes = BUILD / "classes"
if BUILD.exists():
    for item in (classes, BUILD / "libs"):
        if item.exists():
            shutil.rmtree(item)
classes.mkdir(parents=True)
sources = sorted(path for path in ROOT.rglob("*.java") if "build" not in path.relative_to(ROOT).parts)
classpath = os.pathsep.join(map(str, dependencies))
subprocess.run([
    "javac", "--release", "8", "-proc:none", "-encoding", "UTF-8", "-cp", classpath,
    "-d", str(classes), *map(str, sources),
], check=True)

java_home = Path(shutil.which("javac")).resolve().parent.parent
sdk = subprocess.check_output(["xcrun", "--sdk", "macosx", "--show-sdk-path"], text=True).strip()
native_dir = classes / "native/macos"
native_dir.mkdir(parents=True)
subprocess.run([
    "clang", "-dynamiclib", "-fobjc-arc", "-fblocks", "-O2",
    "-arch", "arm64", "-arch", "x86_64", "-mmacosx-version-min=10.13", "-isysroot", sdk,
    "-I", str(java_home / "include"), "-I", str(java_home / "include/darwin"),
    "-framework", "Cocoa", str(next(ROOT.rglob("RawMouseMonitor.m"))),
    "-o", str(native_dir / "libmacmousebuttonfix.dylib"),
], check=True)

resource_root = ROOT / "src/main/resources"
if not resource_root.is_dir():
    resource_root = ROOT
for resource_name in ("logo.jpg", "mcmod.info"):
    shutil.copy2(resource_root / resource_name, classes / resource_name)
(BUILD / "libs").mkdir(parents=True, exist_ok=True)
manifest = BUILD / "MANIFEST.MF"
manifest.write_text(
    "Manifest-Version: 1.0\n"
    "FMLCorePlugin: ru.bestlion.mousefix.MouseFixCorePlugin\n"
    "FMLCorePluginContainsFMLMod: true\n\n",
    encoding="utf-8",
)
output = BUILD / "libs/Mouse-macOS-Fixer-by-jade-1.8.9-0.2.2.jar"
subprocess.run(["jar", "cfm", str(output), str(manifest), "-C", str(classes), "."], check=True)
print(output)
