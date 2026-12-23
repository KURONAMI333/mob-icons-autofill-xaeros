# Mob Icons Autofill for Xaero's Minimap

Xaero's Minimap draws a coloured dot for every mob it cannot give an icon:
mobs from mods without an icon pack, GeckoLib models, and anything a resource
pack does not cover. This add-on fills those gaps on the client.

When Xaero returns no icon for a living mob, the mob is rendered once into a
vertex-capturing buffer with a neutral pose, and a 64x64 portrait is
rasterized on the CPU. The portrait is uploaded to a plain dynamic texture and
handed back to Xaero as a normal icon, so the minimap keeps drawing it with
its own code.

- Only missing icons are replaced. A working icon from Xaero or a resource
  pack is never touched, and an explicit `dot` from a pack stays a dot by
  default.
- No framebuffer, shader or GL program is used, which keeps it independent of
  shader pipelines such as Iris.
- One icon per frame with a small time budget; the work is spread over frames.
- Client-side only. It is safe to leave installed on a dedicated server.

Requires Xaero's Minimap (NeoForge, Minecraft 1.21.1).

Debug commands: `/mobiconfill stats`, `/mobiconfill dump`, `/mobiconfill test30`.

## Build

```
./gradlew build
```

The output jar is in `build/libs/`.
