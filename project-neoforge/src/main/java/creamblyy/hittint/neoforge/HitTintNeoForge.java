// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.neoforge;

import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.ui.HitTintConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "hittint", dist = Dist.CLIENT)
public class HitTintNeoForge {
    public HitTintNeoForge(ModContainer container) {
        HitTintConfig.load(FMLPaths.CONFIGDIR.get().resolve("hittint.json").toFile());
        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (modContainer, parent) -> new HitTintConfigScreen(parent)
        );
    }
}
