// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.audit;

import creamblyy.hittint.config.HitTintConfig;
import net.neoforged.fml.common.Mod;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Mod("hittint_audit")
public class NeoForgeMixinAuditMod {
    public NeoForgeMixinAuditMod() {
        if (!Boolean.getBoolean("hittint.mixinAudit")) {
            return;
        }
        try {
            System.out.println("[HitTint] Starting NeoForge Mixin audit...");
            MixinEnvironment.getCurrentEnvironment().audit();

            File dir = Files.createTempDirectory("hittint-audit-cfg").toFile();
            File cfg = new File(dir, "hittint.json");
            Files.write(cfg.toPath(), "{\"targetMode\":\"PLAYERS_ONLY\"}\n".getBytes(StandardCharsets.UTF_8));
            HitTintConfig.load(cfg);
            if (HitTintConfig.getInstance().getTargetMode() != HitTintConfig.TargetMode.PLAYERS_ONLY) {
                throw new AssertionError("Expected PLAYERS_ONLY target mode");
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
