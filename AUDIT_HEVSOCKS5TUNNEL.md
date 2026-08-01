# Audit Report: `hev-socks5-tunnel` Foundation

This is the comprehensive audit report for the `hev-socks5-tunnel` integration based on the current project architecture.

## 1. Architecture Review
- The integration cleanly separates Android framework components (`HevVpnService.kt`) from the native engine logic (`NativeBridge.kt`).
- A centralized `TunnelBuilder` is utilized to establish the `VpnService` interface.
- Configuration generation (`ConfigBuilder`, `ConfigWriter`) is well-isolated.
- JNI interactions are encapsulated effectively via `NativeBridge.kt` mapping to `TProxyService.kt`.
- The architecture is robust, strictly following Separation of Concerns and Single Responsibility Principle. No structural flaws were found.

## 2. Duplicate Logic
- **Result:** CLEAR.
- No duplicate logic found across the architecture. `ConfigBuilder`, `TunnelBuilder`, `VpnController`, and `NativeBridge` serve as the single source of truth for their respective domains.

## 3. Duplicate Class
- **Result:** CLEAR.
- No duplicate classes exist. Legacy duplicate files from the original `hev-socks5-tunnel` repository (such as `TProxyService.java` or `Preferences.java`) are not present in the current codebase. The sole JNI class is `com.sivpn.cepat.TProxyService` written in Kotlin.

## 4. Duplicate JNI
- **Result:** CLEAR.
- Only one `hev-jni.c` wrapper exists. 
- JNI functions are properly mapped to the correct Kotlin signatures without duplicate definitions.
- `loadLibrary` is safely managed behind a `@Synchronized` block in `TProxyService.kt`.

## 5. Lifecycle Review
- `onStartCommand` accurately parses `ACTION_CONNECT` and `ACTION_DISCONNECT`.
- `onRevoke` successfully cascades into the disconnect sequence.
- **CRITICAL FINDING (Graceful Shutdown Issue):** In `HevVpnService.kt`, `onDestroy()` synchronously calls `kotlin.system.exitProcess(0)` immediately after calling `stopTunnel()`. However, `stopTunnel()` executes `NativeBridge.stopEngine()` and state broadcasts inside a background asynchronous coroutine (`CoroutineScope(Dispatchers.IO).launch`). Because the process is instantly killed by `exitProcess(0)`, the coroutine is brutally terminated before the C engine can shut down gracefully or the `DISCONNECTED` state broadcast is sent out.

## 6. Resource Leak
- **Result:** NO FD/MEMORY LEAKS, BUT POTENTIAL STATE LEAK.
- **File Descriptors:** Safe. `ParcelFileDescriptor` (`tunFd`) is closed safely and explicitly prior to stopping the native engine, gracefully unblocking native `poll()`/`read()` I/O operations. Configuration generation correctly uses the try-with-resources equivalent `use` block.
- **State Leak:** Due to the lifecycle finding above, if the system terminates the service, the `VpnState.DISCONNECTED` broadcast might not have enough time to emit. This leaves the `VpnController` in the main UI process permanently stuck in a `DISCONNECTING` or `CONNECTED` state.

## 7. Thread Safety
- **Result:** SAFE.
- `HevVpnService` utilizes coroutines to ensure `NativeBridge.startEngine` and `stopEngine` operations do not block the main thread.
- `hev-jni.c` implements `pthread_mutex_lock(&mutex)` preventing race conditions if Android attempts to start/stop the service concurrently.
- `StatsMonitor.kt` safely encapsulates polling logic using `Dispatchers.IO` and `MutableStateFlow`.

## 8. Memory Safety
- **Result:** SAFE.
- The JNI wrapper `native_start_service` properly allocates and frees `ThreadData`.
- JNI strings (`GetStringUTFChars`) are safely released (`ReleaseStringUTFChars`) immediately after string duplication.
- No JNI local reference leaks were detected.

## 9. Build Review
- `app/build.gradle` integrates the native code smoothly using `externalNativeBuild` and `Android.mk`.
- **FINDING (Dead Module):** The project references an Android Library module `:engine:hev-socks5-tunnel` in Gradle. However, this module contains no source code. The actual native compilation is handled purely by the `:app` module compiling `app/src/main/jni/Android.mk`.

## 10. Dead Code
- **Module:** `:engine:hev-socks5-tunnel` is an empty, dead Android Library module.
- **Makefile Target:** The `Android.mk` inside `app/src/main/jni/hev-socks5-tunnel` builds both a shared library (`BUILD_SHARED_LIBRARY`) and a standalone executable (`BUILD_EXECUTABLE` -> `hev-socks5-tunnel-bin`). The executable is never invoked within the Android application context.

## 11. Dependency Review
- **Result:** Mostly clean.
- The dependency graph cleanly maps local modules (`:core:common`, `:core:storage`, `:core:config`, `:core:vpnservice`, etc).
- The `:engine:hev-socks5-tunnel` dependency is completely redundant.

## 12. Prioritas Perbaikan
1. **Lifecycle Graceful Exit:** Refactor the `stopTunnel()` mechanism and `onDestroy()` in `HevVpnService.kt` to ensure the asynchronous coroutine fully completes the engine shutdown and broadcasts the `DISCONNECTED` state *before* `exitProcess(0)` terminates the `:native` process.
2. **Clean Dead Module:** Remove the `:engine:hev-socks5-tunnel` module from `settings.gradle`, remove its dependency from `app/build.gradle`, and delete its folder.
3. **Optimize Native Build:** Remove the standalone executable target (`hev-socks5-tunnel-bin`) from `app/src/main/jni/hev-socks5-tunnel/Android.mk` to speed up the NDK compilation time and eliminate unnecessary binaries.
