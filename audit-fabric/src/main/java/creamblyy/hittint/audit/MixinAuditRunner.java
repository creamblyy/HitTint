// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.audit;

import creamblyy.hittint.config.HitTintConfig;
import creamblyy.hittint.logic.HitTintLogic;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MixinAuditRunner implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        if (!Boolean.getBoolean("hittint.mixinAudit")) {
            return;
        }
        try {
            System.out.println("[HitTint] Starting Fabric Mixin audit...");
            MixinEnvironment.getCurrentEnvironment().audit();

            File dir = Files.createTempDirectory("hittint-audit-cfg").toFile();
            File cfg = new File(dir, "hittint.json");
            Files.write(cfg.toPath(), "{\"hitColor\":65535,\"opacity\":60}\n".getBytes(StandardCharsets.UTF_8));
            HitTintConfig.load(cfg);
            if (HitTintConfig.getInstance().hitColor != 0x00FFFF || HitTintConfig.getInstance().opacity != 60) {
                throw new AssertionError("Unexpected config load result");
            }
            if (HitTintLogic.resolveCustomPixelARGB(HitTintConfig.getInstance()) != 0x6600FFFF) {
                throw new AssertionError("Unexpected custom ARGB pixel");
            }

            System.out.println("[HitTint] Mixin audit PASSED.");
            System.out.flush();
            System.exit(0);
        } catch (Throwable t) {
            System.err.println("[HitTint] Mixin audit FAILED:");
            t.printStackTrace(System.err);
            System.err.flush();
            System.exit(1);
        }
    }
}
