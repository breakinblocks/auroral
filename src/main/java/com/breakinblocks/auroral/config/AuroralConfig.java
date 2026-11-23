package com.breakinblocks.auroral.config;

import com.breakinblocks.auroral.block.GlacialBasinBlock;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public class AuroralConfig {
    public static final ModConfigSpec clientSpec;
    public static final ClientConfig CLIENT;

    public static final ModConfigSpec serverSpec;
    public static final ServerConfig SERVER;

    public static final ModConfigSpec startupSpec;
    public static final StartupConfig STARTUP;

    static {
        final Pair<ClientConfig, ModConfigSpec> clientPair = new ModConfigSpec.Builder().configure(ClientConfig::new);
        clientSpec = clientPair.getRight();
        CLIENT = clientPair.getLeft();

        final Pair<ServerConfig, ModConfigSpec> serverPair = new ModConfigSpec.Builder().configure(ServerConfig::new);
        serverSpec = serverPair.getRight();
        SERVER = serverPair.getLeft();

        final Pair<StartupConfig, ModConfigSpec> startupPair = new ModConfigSpec.Builder().configure(StartupConfig::new);
        startupSpec = startupPair.getRight();
        STARTUP = startupPair.getLeft();
    }

    public static class ClientConfig {
        public final ModConfigSpec.BooleanValue showAuroraEffect;
        public final ModConfigSpec.BooleanValue showAuroraParticles;
        public final ModConfigSpec.DoubleValue auroraIntensity;
        public final ModConfigSpec.BooleanValue playAuroraAmbientSound;
        public final ModConfigSpec.BooleanValue showFootprints;

        ClientConfig(ModConfigSpec.Builder builder) {
            builder.comment("Auroral Client Configuration")
                   .push("aurora_visuals");

            showAuroraEffect = builder
                .comment("Show the aurora borealis sky effect. Does not affect aurora sounds or gameplay.")
                .translation("auroral.configuration.show_aurora_effect")
                .define("show_aurora_effect", true);

            showAuroraParticles = builder
                .comment("Show particle effects during aurora events")
                .define("show_aurora_particles", true);

            auroraIntensity = builder
                .comment("Visual intensity of the aurora effect (0.0 to 2.0)")
                .defineInRange("aurora_intensity", 1.0, 0.0, 2.0);

            playAuroraAmbientSound = builder
                .comment("Play aurora music and start/end sounds. Independent of the sky effect.")
                .translation("auroral.configuration.play_aurora_ambient_sound")
                .define("play_aurora_ambient_sound", true);

            builder.pop().push("footprints");

            showFootprints = builder
                .comment("Show snow footprints when walking on snow")
                .define("show_footprints", true);

            builder.pop();
        }
    }

    public static class ServerConfig {
        // Aurora settings
        public final ModConfigSpec.DoubleValue auroraChance;
        public final ModConfigSpec.IntValue auroraMinDuration;
        public final ModConfigSpec.IntValue auroraMaxDuration;
        public final ModConfigSpec.IntValue auroraRepairRate;
        public final ModConfigSpec.ConfigValue<List<? extends String>> auroraDimensions;

        // Combat settings
        public final ModConfigSpec.DoubleValue executeThreshold;
        public final ModConfigSpec.DoubleValue swordFrostbiteDuration;

        // Equipment settings
        public final ModConfigSpec.IntValue gogglesGlowingRadius;
        public final ModConfigSpec.DoubleValue skatesIceSpeedBoost;
        public final ModConfigSpec.DoubleValue skatesPackedIceSpeedBoost;
        public final ModConfigSpec.IntValue skatesFrostWalkerRadius;
        public final ModConfigSpec.IntValue skatesLavaFallScanDepth;
        public final ModConfigSpec.DoubleValue leggingsSnowSpeedBoost;
        public final ModConfigSpec.DoubleValue leggingsSoulSpeedBoost;

        // Nautilus settings
        public final ModConfigSpec.IntValue nautilusBoostDuration;
        public final ModConfigSpec.DoubleValue nautilusBoostStrength;
        public final ModConfigSpec.IntValue nautilusDespawnDelay;

        // Hearthwood Log settings
        public final ModConfigSpec.IntValue hearthwoodLogBurnTime;
        public final ModConfigSpec.IntValue hearthwoodLogFrostbiteRadius;
        public final ModConfigSpec.DoubleValue hearthwoodLogVillagerDiscount;

        // Basin settings
        public final ModConfigSpec.IntValue basinFillRate;
        public final ModConfigSpec.IntValue basinMaxAura;

        ServerConfig(ModConfigSpec.Builder builder) {
            builder.comment("Auroral Server Configuration")
                   .push("aurora");

            auroraChance = builder
                .comment("Chance of an aurora occurring each night in cold biomes (0.0 to 1.0)")
                .defineInRange("aurora_chance", 0.33, 0.0, 1.0);

            auroraMinDuration = builder
                .comment("Minimum duration of an aurora in ticks (20 ticks = 1 second)")
                .defineInRange("aurora_min_duration", 6000, 1000, 24000);

            auroraMaxDuration = builder
                .comment("Maximum duration of an aurora in ticks")
                .defineInRange("aurora_max_duration", 12000, 1000, 24000);

            auroraRepairRate = builder
                .comment("Durability repaired per second on Shimmersteel/Shimmerweave gear during aurora")
                .defineInRange("aurora_repair_rate", 1, 0, 10);

            auroraDimensions = builder
                .comment("Dimensions where auroras can occur, by dimension ID (for example minecraft:overworld). Auroras follow the night of each dimension's own day cycle, and the sky ribbons only show in dimensions that have a sky")
                .defineListAllowEmpty("aurora_dimensions", List.of("minecraft:overworld"), () -> "minecraft:overworld",
                    o -> o instanceof String s && Identifier.tryParse(s) != null);

            builder.pop().push("combat");

            executeThreshold = builder
                .comment("Health percentage threshold for Shimmersteel Sword execute (0.0 to 1.0)")
                .defineInRange("execute_threshold", 0.15, 0.0, 0.5);

            swordFrostbiteDuration = builder
                .comment("Duration in seconds of Frostbite applied by Shimmersteel Sword hits")
                .defineInRange("sword_frostbite_duration", 3.0, 0.5, 10.0);

            builder.pop().push("equipment");

            gogglesGlowingRadius = builder
                .comment("Radius in blocks for Shimmerweave Goggles to apply Glowing effect to hostile mobs")
                .defineInRange("goggles_glowing_radius", 32, 8, 64);

            skatesIceSpeedBoost = builder
                .comment("Speed multiplier for Shimmerweave Skates on regular ice (1.0 = +100% speed)")
                .defineInRange("skates_ice_speed_boost", 1.05, 0.0, 5.0);

            skatesPackedIceSpeedBoost = builder
                .comment("Speed multiplier for Shimmerweave Skates on packed/blue ice (2.0 = +200% speed)")
                .defineInRange("skates_packed_ice_speed_boost", 2.1, 0.0, 10.0);

            skatesFrostWalkerRadius = builder
                .comment("Radius in blocks for Shimmerweave Skates frost walker and lava walker effect")
                .defineInRange("skates_frost_walker_radius", 2, 1, 5);

            skatesLavaFallScanDepth = builder
                .comment("Minimum distance in blocks below a falling player wearing Shimmerweave Skates to check for lava and turn it into obsidian before they land. Scales up with fall speed. 0 disables")
                .defineInRange("skates_lava_fall_scan_depth", 16, 0, 64);

            leggingsSnowSpeedBoost = builder
                .comment("Speed multiplier for Shimmerweave Leggings on snow (0.2 = +20% speed)")
                .defineInRange("leggings_snow_speed_boost", 0.2, 0.0, 2.0);

            leggingsSoulSpeedBoost = builder
                .comment("Speed multiplier for Shimmerweave Leggings on soul sand/soil (0.3 = +30% speed)")
                .defineInRange("leggings_soul_speed_boost", 0.3, 0.0, 2.0);

            builder.pop().push("nautilus");

            nautilusBoostDuration = builder
                .comment("Duration of charge boost in ticks (10 = 0.5 seconds)")
                .defineInRange("nautilus_boost_duration", 10, 5, 40);

            nautilusBoostStrength = builder
                .comment("Maximum boost strength multiplier at full charge (3.0 = 3x velocity)")
                .defineInRange("nautilus_boost_strength", 3.0, 1.0, 10.0);

            nautilusDespawnDelay = builder
                .comment("Ticks before wild nautili despawn after aurora ends (600 = 30 seconds)")
                .defineInRange("nautilus_despawn_delay", 600, 100, 6000);

            builder.pop().push("hearthwood_log");

            hearthwoodLogBurnTime = builder
                .comment("How long the Hearthwood Log burns in ticks (168000 = 7 in-game days)")
                .defineInRange("hearthwood_log_burn_time", 168000, 24000, 672000);

            hearthwoodLogFrostbiteRadius = builder
                .comment("Radius for Hearthwood Log frostbite protection")
                .defineInRange("hearthwood_log_frostbite_radius", 16, 4, 32);

            hearthwoodLogVillagerDiscount = builder
                .comment("Trade discount percentage for villagers near Hearthwood Log (0.0 to 1.0)")
                .defineInRange("hearthwood_log_villager_discount", 0.2, 0.0, 0.5);

            builder.pop().push("basin");

            basinFillRate = builder
                .comment("Ticks between each aura fill during aurora (lower = faster)")
                .defineInRange("basin_fill_rate", 100, 20, 1200);

            basinMaxAura = builder
                .comment("Maximum aura levels a basin can hold (1 to 3)")
                .defineInRange("basin_max_aura", 3, 1, GlacialBasinBlock.MAX_AURA_LEVEL);

            builder.pop();
        }
    }

    /**
     * Startup config - loaded before server startup.
     * Used for settings that affect item registration/components.
     */
    public static class StartupConfig {
        public final ModConfigSpec.IntValue snowballMaxStackSize;
        public final ModConfigSpec.BooleanValue frozenPetalsAwkwardPotion;
        public final ModConfigSpec.BooleanValue glowLeekNightVisionPotion;

        StartupConfig(ModConfigSpec.Builder builder) {
            builder.comment("Auroral Startup Configuration",
                           "These settings are loaded early and require a game restart to change.")
                   .push("items");

            snowballMaxStackSize = builder
                .comment("Maximum stack size for snowballs (vanilla default is 16)")
                .defineInRange("snowball_max_stack_size", 64, 16, 64);

            builder.pop().push("brewing");

            frozenPetalsAwkwardPotion = builder
                .comment("Allow brewing a Water Bottle with Frozen Petals to make an Awkward Potion")
                .define("frozen_petals_awkward_potion", true);

            glowLeekNightVisionPotion = builder
                .comment("Allow brewing an Awkward Potion with a Glow Leek to make a Potion of Night Vision")
                .define("glow_leek_night_vision_potion", true);

            builder.pop();
        }
    }
}
