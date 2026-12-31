package cn.aurorian.ers.api.guide;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

/** Shared translation keys for the screen and language data generators. */
public final class GuideText {
    private GuideText() {}

    public static final List<String> TOPICS = List.of("spawn", "taming", "riding", "habits", "skills");

    public static String key(ResourceLocation id, String topic) {
        return "gui.ers.riding_guide." + id.getNamespace() + "." + id.getPath() + "." + topic;
    }

    public static void add(BiConsumer<String, String> add, ResourceLocation id, String spawn,
                           String taming, String riding, String habits, String skills) {
        var paragraphs = List.of(spawn, taming, riding, habits, skills);
        for (int i = 0; i < TOPICS.size(); i++) {
            add.accept(key(id, TOPICS.get(i)), paragraphs.get(i));
        }
    }
}
