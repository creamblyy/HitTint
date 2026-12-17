// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.fabric;

import creamblyy.hittint.config.HitTintConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class HitTintClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HitTintConfig.load(
            FabricLoader.getInstance().getConfigDir().resolve("hittint.json").toFile()
        );
    }
}
