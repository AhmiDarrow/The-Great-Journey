package com.ninjacat.greatjourney.clanlands.client;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client settings for Clanlands, in {@code config/clanlands-client.toml}.
 */
public final class ClientConfig {
    private ClientConfig() {}

    public static final ModConfigSpec SPEC;
    /** {@code auto}, {@code on} or {@code off}: whether the dialogue window draws a live bust of the speaker. */
    public static final ModConfigSpec.ConfigValue<String> LIVE_DIALOGUE_PORTRAITS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        LIVE_DIALOGUE_PORTRAITS = b.comment(
                        "How the dialogue window draws the speaking cat: \"auto\", \"on\" or \"off\".",
                        "auto: a live bust on Windows and Linux; on macOS the Clan-coloured medallion, because Apple's OpenGL 4.1",
                        "driver can close the game while a live Warrior Cats Events cat is drawn in the window.",
                        "on: always draw the live bust.",
                        "off: always draw the Clan medallion.")
                .define("liveDialoguePortraits", "auto",
                        v -> v instanceof String s && (s.equals("auto") || s.equals("on") || s.equals("off")));
        SPEC = b.build();
    }

    public static void init() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.CLIENT, SPEC, "clanlands-client.toml");
    }

    /** The configured portrait mode, or {@code auto} before the client config has loaded. */
    static String liveDialoguePortraits() {
        try {
            return SPEC.isLoaded() ? LIVE_DIALOGUE_PORTRAITS.get() : "auto";
        } catch (IllegalStateException e) {
            return "auto";
        }
    }
}
