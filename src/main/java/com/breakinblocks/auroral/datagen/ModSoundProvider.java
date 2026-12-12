package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class ModSoundProvider extends SoundDefinitionsProvider {
    public ModSoundProvider(PackOutput output) {
        super(output);
    }

    @Override
    public void registerSounds() {
        register("aurora_ambient", sound(Auroral.id("aurora/ambient")).stream());
        register("aurora_music", sound(Auroral.id("aurora/ambient")).stream());
        register("aurora_start", sound(Auroral.id("aurora/start")));
        register("aurora_end", sound(Auroral.id("aurora/end")));
        register("basin_infuse", sound(Auroral.id("block/basin_infuse")));
        register("basin_fill", sound(Auroral.id("block/basin_fill")));
        register("star_shot_fire", sound(Auroral.id("item/star_shot_fire")));
        register("star_shot_impact", sound(Auroral.id("item/star_shot_impact")));
        register("nautilus_ambient", sound(Auroral.id("entity/nautilus/ambient1")), sound(Auroral.id("entity/nautilus/ambient2")));
        register("nautilus_spawn", sound(Auroral.id("entity/nautilus/spawn")));
        register("nautilus_death", sound(Auroral.id("entity/nautilus/death")));
        register("hearthwood_log_crackle", sound(Auroral.id("block/hearthwood_log_crackle")).stream());
        register("hearthwood_log_ignite", sound(Auroral.id("block/hearthwood_log_ignite")));
        register("skates_slide", sound(Auroral.id("item/skates_slide")));
    }

    private void register(String name, SoundDefinition.Sound... sounds) {
        add(Auroral.id(name), definition().subtitle("subtitles.auroral." + name).with(sounds));
    }
}
