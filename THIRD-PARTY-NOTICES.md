# Third-Party Notices

Mob Spawn Tweak (MIT→LGPL-3.0, Copyright (C) 2026 Elenisil) links against the following third-party software at runtime.

## MaLiLib

- License: GNU Lesser General Public License v3.0 (LGPL-3.0)
- Source: https://github.com/maruohon/malilib
- Author: Matti Ruohonen (masa)
- Usage: runtime dependency only. MaLiLib is **not bundled** with this mod and is **not modified** by it. Users install MaLiLib separately, so the LGPL requirement of being able to replace the library is satisfied by design.

## Fabric Loader

- License: Apache-2.0
- Source: https://github.com/FabricMC/fabric-loader
- Usage: mod loader, not bundled.

## Mod Menu (optional, compile-time API only)

- License: MIT
- Source: https://github.com/TerraformersMC/ModMenu
- Usage: the `modmenu` entrypoint links against its API at compile time. Mod Menu is not bundled; when it is absent, the integration class is simply never loaded.
