package hu.steez.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.function.Function;

/** Egy HUD modul. Szöveges modulhoz elég egy lambda. */
public class Module {
    public final String name;
    public final String category;
    public boolean enabled;
    private final Function<MinecraftClient, String> text;

    public Module(String name, String category, boolean enabled, Function<MinecraftClient, String> text) {
        this.name = name; this.category = category; this.enabled = enabled; this.text = text;
    }

    public String text(MinecraftClient mc) { return text == null ? null : text.apply(mc); }

    /** Egyedi rajzoláshoz (armor stb.) felülírható. */
    public void render(DrawContext ctx, MinecraftClient mc) {}
    public boolean isCustom() { return text == null; }
}
