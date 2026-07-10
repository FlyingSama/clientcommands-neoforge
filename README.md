# clientcommands (NeoForge port)

A **NeoForge port of [clientcommands](https://github.com/Earthcomputer/clientcommands)** by Earthcomputer,
targeting **Minecraft 1.21.11 / NeoForge 21.11.42**.

clientcommands adds 60+ useful **client-side** commands (all prefixed with `c`), e.g. `/ccalc`, `/cpos`,
`/cgive`, `/cenchant`, `/cglow`, `/cfindblock`, `/cconfig`, and more. This repository ports the original
Fabric mod to NeoForge.

> ⚠️ **Work in progress.** The foundation is complete: the mod builds, loads, and most commands work
> in-game. Some features are still being ported — see [`docs/NEOFORGE_PORT_TESTING.md`](docs/NEOFORGE_PORT_TESTING.md)
> for the full command reference, a minimal test set, and the list of known limitations.

## How the port works

The original mod is deeply coupled to Fabric. Rather than rewriting every file, this port introduces a thin
**Fabric-API compatibility layer** so the ~85 command files compile almost unchanged:

- **Build:** `fabric-loom` → **ModDevGradle**; access widener → NeoForge **access transformer**.
- **Client command API:** Fabric's client command system (`FabricClientCommandSource`, `ClientCommandManager`,
  the command input hook) is reimplemented on top of vanilla `ClientSuggestionProvider` + a custom dispatcher.
- **Arguments:** [clientarguments](https://github.com/xpple/clientarguments) (xpple) is vendored from its
  Mojmap source.
- **Config:** [betterconfig](https://github.com/xpple/betterconfig) (xpple) is reimplemented internally
  (incl. the `/cconfig` command). **Waypoints** ([simplewaypoints](https://github.com/xpple/simplewaypoints))
  are currently stubbed.
- **Everything else** (events, networking, creative tabs, rendering hooks, loader utilities) is shimmed to
  NeoForge equivalents.

## Building & running

Requires **JDK 21**.

```bash
./gradlew build        # produce the mod jar in build/libs/
./gradlew runClient    # launch a dev client
```

> **Behind a TLS-inspecting proxy** (e.g. a corporate network) the JVM may not trust the download certs.
> Prefix Gradle with the Windows root truststore so it trusts the proxy CA:
> ```bash
> JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStoreType=Windows-ROOT" ./gradlew runClient
> ```

## Known limitations (1.21.11)

- A handful of RNG/debug mixins whose injection points drifted are temporarily non-required (they no-op
  rather than crash); the affected niche features may be inactive.
- `/cbook` and `/cfish` are version-gated upstream and **do not register** on 1.21.11.
- **C2C** games (`/cchess`, `/cconnectfour`, `/ctictactoe`) and `/cwe` require online accounts with signed
  profile keys — they cannot be used in offline/dev mode.
- Waypoints (`/cwaypoint`) are stubbed.

See [`docs/NEOFORGE_PORT_TESTING.md`](docs/NEOFORGE_PORT_TESTING.md) for details.

## Credits & license

- Original mod: **[clientcommands](https://github.com/Earthcomputer/clientcommands)** by **Earthcomputer**
  and contributors (cortex, haykam, xpple, …).
- Vendored / reimplemented libraries by **[xpple](https://github.com/xpple)**: clientarguments, betterconfig,
  simplewaypoints.

Licensed under **LGPL-3.0-or-later**, the same license as upstream clientcommands. See [`LICENSE`](LICENSE).
This is a derivative work; the primary change is porting the mod from the Fabric loader to NeoForge.
