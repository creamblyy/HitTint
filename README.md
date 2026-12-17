<div align="center">

<img src="assets/banner.png" alt="HitTint" width="100%">

<br>

[![Modrinth](https://img.shields.io/badge/Modrinth-HitTint-000000?style=for-the-badge)](https://modrinth.com/mod/hit-tint)
[![License](https://img.shields.io/badge/License-LGPL--3.0--or--later-000000?style=for-the-badge)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Join%20Server-000000?style=for-the-badge)](https://discord.gg/mVmcVgmpV3)
[![Fabric](https://img.shields.io/badge/Fabric-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/hit-tint/versions?l=fabric)
[![Quilt](https://img.shields.io/badge/Quilt-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/hit-tint/versions?l=quilt)
[![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/hit-tint/versions?l=neoforge)

</div>

---

## what this mod does

changes the hit flash color and opacity on entities and players instead of the vanilla bright red. comes with a built-in hsv color picker (sv square, hue bar, opacity slider on checkerboard, before/after preview, 7 presets, and `#RRGGBB` input), plus toggles for all entities vs players only, tinting yourself, and tinting armor.

<img src="assets/demo.gif" alt="HitTint demo" width="100%">

> **zero dependencies** - works 100% client side on **Fabric**, **Quilt**, and **NeoForge**. no Fabric API or Cloth Config needed, the settings screen and color palette are built right into the mod.

## supported versions

| loader | versions | required | optional |
| :--- | :--- | :--- | :--- |
| **Fabric / Quilt** | `1.21.1`, `1.21.4`, `1.21.11`, `26.2` | **None** | [Mod Menu](https://modrinth.com/mod/modmenu) |
| **NeoForge** | `1.21.1`, `1.21.4`, `1.21.11`, `26.2` | **None** | **None** |

## building from source

```bash
cd project-26
gradle clean build -Pmc=26.2

cd ../project-fabric
gradle clean build -Pmc=1.21.11

cd ../project-neoforge
gradle clean build -Pmc=26.2
```

## license

Copyright © 2026 **creamblyy**.

Licensed under **LGPL-3.0-or-later**. See [LICENSE](LICENSE).
