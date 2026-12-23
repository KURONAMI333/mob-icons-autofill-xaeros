Xaero's Minimap falls back to a plain coloured dot for every mob an icon pack does not cover; this add-on draws a real portrait for exactly those mobs.

Modded mobs, GeckoLib models and anything a resource pack misses are the usual gaps. The mob is captured from its own renderer once, the model is projected into a small 64x64 portrait on the CPU, and the result is handed back to Xaero as a normal icon.

## Features

- **Only missing icons are filled** — an icon from Xaero's Minimap, Icon Xaero's, Icon Fresh or any resource pack is never touched, and an explicit dot stays a dot unless you allow overriding it.
- **Modded mobs, GeckoLib models and Fresh Animations** — the portrait comes from the actually rendered model, so custom models and animation packs are covered.
- **Works under Iris and Sodium** — no framebuffer, shader or GL program is used; the portrait is rasterized on the CPU and uploaded to a plain dynamic texture.
- **No stutter** — one icon per frame inside a small time budget, with the rest queued for later frames.
- **Pure client, zero setup** — safe to leave in a modpack that is also played on a server, and the defaults need no configuration. A client config exists for tuning if you want it.

## Dependencies

Needs [Xaero's Minimap](https://www.curseforge.com/minecraft/mc-mods/xaeros-minimap) on the same Minecraft version and loader. Available for NeoForge and Fabric on 1.21.1, and for Forge and Fabric on 1.20.1.

## Compatibility and limits

- Coexists with Icon Xaero's and Icon Fresh: those packs answer first, and this add-on only steps in when the result is still missing.
- A mob whose model exposes no usable texture is skipped and keeps its dot.

<p><a href="https://www.patreon.com/KURONAMI333"><img src="https://media.forgecdn.net/attachments/description/1564253/description_0b5d69f3-bf0d-4a38-8894-6883abaa65e9.png" width="250" height="100" alt="Support my mods on Patreon"></a> <a href="https://x.com/kuronami333"><img src="https://media.forgecdn.net/attachments/description/1564253/description_0ed421f9-f6e1-4334-8e1e-fac25c804fe6.png" width="250" height="100" alt="Follow @kuronami333 on X"></a> <a href="https://www.youtube.com/channel/UCoimycJCVZmxNKyX9Vr7Apg"><img src="https://media.forgecdn.net/attachments/description/1564253/description_b953be14-e0c1-4290-b5d3-5ae75107ce90.png" width="250" height="100" alt="Watch KURONAMI on YouTube"></a></p>

<p><img src="https://media.forgecdn.net/attachments/description/1537959/description_582d8b5a-1840-40ee-b403-c361b7f74006.png" alt="Need a custom mod?" width="776" height="95"></p>

<p align="center" style="text-align: center;">Paid commissions for videos, streams and servers. Send me your idea: <a href="mailto:kuronami.mods@gmail.com">kuronami.mods@gmail.com</a></p>

<p><img src="https://media.forgecdn.net/attachments/description/1537959/description_a7712950-22d2-40cb-94f6-b8edc51870b9.png" alt="" width="776" height="56"></p>

Licensed under the MIT License. Free to include in any modpack, on any platform, monetised or not; no permission or credit needed.

Bugs and questions: comment on the CurseForge page, or DM [@kuronami333 on X](https://x.com/kuronami333).
