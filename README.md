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

Requires Xaero's Minimap on the same Minecraft version and loader.

Debug commands: `/mobiconfill stats`, `/mobiconfill dump`, `/mobiconfill test30`.

## Cells

| Cell | Minecraft | Loader | Jar |
|---|---|---|---|
| `.` (root) | 1.21.1 | NeoForge | `mob_icons_autofill_xaeros-0.1.0+neoforge-1.21.1.jar` |
| `fabric-1.21.1/` | 1.21.1 | Fabric | `mob_icons_autofill_xaeros-0.1.0+fabric-1.21.1.jar` |
| `forge-1.20.1/` | 1.20.1 | Forge | `mob_icons_autofill_xaeros-0.1.0+forge-1.20.1.jar` |
| `fabric-1.20.1/` | 1.20.1 | Fabric | `mob_icons_autofill_xaeros-0.1.0+fabric-1.20.1.jar` |

## Build

Each cell is an independent Gradle project. From the repository root:

```
_tools/gw mod-203-mob-icons-autofill-xaeros build                    # NeoForge 1.21.1
_tools/gw mod-203-mob-icons-autofill-xaeros/fabric-1.21.1 build      # Fabric 1.21.1
_tools/gw mod-203-mob-icons-autofill-xaeros/forge-1.20.1 build       # Forge 1.20.1
_tools/gw mod-203-mob-icons-autofill-xaeros/fabric-1.20.1 build      # Fabric 1.20.1
```

The output jar is in each cell's `build/libs/`.
