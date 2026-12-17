// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.hittint.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import creamblyy.hittint.logic.HitTintLogic;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;

public class HitTintConfig {
    public enum TargetMode {
        ALL,
        PLAYERS_ONLY
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final AtomicLong REVISION = new AtomicLong(1L);
    private static volatile HitTintConfig instance = new HitTintConfig();
    private static volatile File configFile;

    public boolean enabled = true;
    public int hitColor = HitTintLogic.DEFAULT_COLOR_RGB;
    public int opacity = HitTintLogic.DEFAULT_OPACITY;
    public TargetMode targetMode = TargetMode.ALL;
    public boolean tintSelf = true;
    public boolean tintArmor = false;

    public static HitTintConfig getInstance() {
        return instance;
    }

    public static long getRevision() {
        return REVISION.get();
    }

    public static void markDirty() {
        REVISION.incrementAndGet();
    }

    public TargetMode getTargetMode() {
        return this.targetMode != null ? this.targetMode : TargetMode.ALL;
    }

    public void normalize() {
        this.hitColor = HitTintLogic.clampColor(this.hitColor);
        this.opacity = HitTintLogic.clampOpacity(this.opacity);
        if (this.targetMode == null) {
            this.targetMode = TargetMode.ALL;
        }
    }

    public static void load(File file) {
        configFile = file;
        if (file != null && file.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                HitTintConfig loaded = GSON.fromJson(reader, HitTintConfig.class);
                if (loaded != null) {
                    loaded.normalize();
                    instance = loaded;
                }
            } catch (Exception ignored) {
            }
        }
        instance.normalize();
        markDirty();
        save();
    }

    public static void save() {
        instance.normalize();
        markDirty();
        File file = configFile;
        if (file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(instance, writer);
        } catch (Exception ignored) {
        }
    }
}
