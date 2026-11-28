package hu.steez.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.*;
import java.util.function.Function;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();
    public static boolean rainbow = true;
    private static final String INFO = "Info", WORLD = "World", PLAYER = "Player";

    /** ÚJ MODUL = EGY SOR ITT. */
    public static void init() {
        add("FPS",       INFO,   mc -> "FPS " + mc.getCurrentFps());
        add("Clock",     INFO,   mc -> java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        add("Ping",      INFO,   mc -> {
            if (mc.player == null || mc.getNetworkHandler() == null) return null;
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return e == null ? null : "Ping " + e.getLatency() + "ms";
        });
        add("Memory",    INFO,   mc -> {
            Runtime r = Runtime.getRuntime();
            return "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + "/" + r.maxMemory() / 1048576 + "MB";
        });
        add("Coords",    WORLD,  mc -> mc.player == null ? null :
                String.format("XYZ %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        add("Direction", WORLD,  mc -> mc.player == null ? null :
                "Facing " + mc.player.getHorizontalFacing().asString().toUpperCase());
        add("Day",       WORLD,  mc -> mc.world == null ? null : "Day " + (mc.world.getTimeOfDay() / 24000L));
        add("Entities",  WORLD,  mc -> mc.world == null ? null : "Entities " + mc.world.getEntityCount());
        add("Speed",     PLAYER, mc -> {
            if (mc.player == null) return null;
            double dx = mc.player.getX() - mc.player.lastX, dz = mc.player.getZ() - mc.player.lastZ;
            return String.format("%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20);
        });
        add("Health",    PLAYER, mc -> mc.player == null ? null : String.format("HP %.1f", mc.player.getHealth()));
        add("Held Item", PLAYER, mc -> {
            if (mc.player == null) return null;
            ItemStack s = mc.player.getMainHandStack();
            if (s.isEmpty()) return null;
            String n = s.getName().getString();
            return s.isDamageable() ? n + " " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : n;
        });
        MODULES.add(new Module("Armor", PLAYER, true, null) {
            @Override public void render(DrawContext ctx, MinecraftClient mc) {
                if (mc.player == null) return;
                int x = ctx.getScaledWindowWidth() / 2 + 95, y = ctx.getScaledWindowHeight() - 55;
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < 4; i++) {
                    ItemStack st = mc.player.getEquippedStack(slots[i]);
                    ctx.drawItem(st, x + i * 18, y);
                    ctx.drawStackOverlay(mc.textRenderer, st, x + i * 18, y);
                }
            }
        });
    }

    private static void add(String n, String c, Function<MinecraftClient, String> f) {
        MODULES.add(new Module(n, c, true, f));
    }

    public static int color(int index) {
        if (!rainbow) return 0xFFB06AFF;
        float h = ((System.currentTimeMillis() / 20 + index * 15) % 360) / 360f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(h, 0.65f, 1f);
    }

    public static void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.options.hudHidden) return;
        int ww = mc.textRenderer.getWidth("Steez Client");
        ctx.fill(4, 4, 4 + ww + 12, 16, 0x90000000);
        ctx.fill(4, 4, 6, 16, color(0));
        ctx.drawTextWithShadow(mc.textRenderer, "Steez Client", 10, 6, color(0));
        int y = 20, i = 1;
        for (Module m : MODULES) {
            if (!m.enabled) continue;
            if (m.isCustom()) { m.render(ctx, mc); continue; }
            String t = m.text(mc);
            if (t == null) continue;
            int w = mc.textRenderer.getWidth(t);
            ctx.fill(4, y - 1, 4 + w + 12, y + 10, 0x80000000);
            ctx.fill(4, y - 1, 6, y + 10, color(i));
            ctx.drawTextWithShadow(mc.textRenderer, t, 10, y, 0xFFFFFFFF);
            y += 12; i++;
        }
    }
}
