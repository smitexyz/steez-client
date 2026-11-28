package hu.steez.gui;

import hu.steez.module.Module;
import hu.steez.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.*;

/** Kategóriás panelek; kattintás = modul ki/be. */
public class ClickGui extends Screen {
    private static final int W = 110, H = 14;

    public ClickGui() { super(Text.literal("Steez")); }

    private Map<String, List<Module>> byCategory() {
        Map<String, List<Module>> map = new LinkedHashMap<>();
        for (Module m : ModuleManager.MODULES) map.computeIfAbsent(m.category, k -> new ArrayList<>()).add(m);
        return map;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
        int x = 30, idx = 0;
        for (var e : byCategory().entrySet()) {
            ctx.fill(x, 30, x + W, 30 + H, ModuleManager.color(idx * 4));
            ctx.drawCenteredTextWithShadow(textRenderer, e.getKey(), x + W / 2, 33, 0xFF000000);
            int y = 30 + H;
            for (Module m : e.getValue()) {
                boolean hover = mx >= x && mx <= x + W && my >= y && my < y + H;
                ctx.fill(x, y, x + W, y + H, hover ? 0xE0303040 : 0xE0181820);
                if (m.enabled) ctx.fill(x, y, x + 2, y + H, ModuleManager.color(idx * 4 + 2));
                ctx.drawTextWithShadow(textRenderer, m.name, x + 6, y + 3, m.enabled ? 0xFFFFFFFF : 0xFF888888);
                y += H;
            }
            x += W + 8; idx++;
        }
        ctx.drawTextWithShadow(textRenderer, "Rainbow: " + (ModuleManager.rainbow ? "ON" : "OFF") + "  (R)", 30, height - 20, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = 30;
        for (var e : byCategory().entrySet()) {
            int y = 30 + H;
            for (Module m : e.getValue()) {
                if (click.x() >= x && click.x() <= x + W && click.y() >= y && click.y() < y + H) {
                    m.enabled = !m.enabled; return true;
                }
                y += H;
            }
            x += W + 8;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_R) { ModuleManager.rainbow = !ModuleManager.rainbow; return true; }
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
