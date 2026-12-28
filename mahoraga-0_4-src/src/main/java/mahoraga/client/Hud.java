package mahoraga.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import mahoraga.Attack;
import mahoraga.Damage;
import mahoraga.MahoragaConfig;
import mahoraga.State;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.boss.BossStatus;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

public class Hud {
    private double lagHp = -1;
    private long lastTime;
    private static final int[] COLORS = {0xFFFF7020, 0xFFFFB030, 0xFFD0D0D0, 0xFF80C0FF,
            0xFF90E060, 0xFFC060FF, 0xFFB09070, 0xFF3080FF, 0xFF909090};

    @SubscribeEvent
    public void pre(RenderGameOverlayEvent.Pre e) {
        State s = ClientProxy.local();
        if (s == null || s.phase != State.FORM) return;
        switch (e.type) {
            case HEALTH:
            case ARMOR:
            case FOOD:
            case AIR:
            case EXPERIENCE:
            case HOTBAR:
            case HEALTHMOUNT:
            case PLAYER_LIST:
                e.setCanceled(true);
                break;
            default:
        }
    }

    @SubscribeEvent
    public void post(RenderGameOverlayEvent.Post e) {
        State s = ClientProxy.local();
        if (e.type != RenderGameOverlayEvent.ElementType.ALL || s == null || s.phase != State.FORM) {
            if (s == null || s.phase != State.FORM) lagHp = -1;
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer f = mc.fontRenderer;
        int w = e.resolution.getScaledWidth(), h = e.resolution.getScaledHeight();

        if (s.current() == Attack.WORLD && s.attackTicks < Attack.WORLD.hit) Gui.drawRect(0, 0, w, h, 0x50000010);

        if (s.current() == Attack.WORLD && s.attackTicks >= Attack.WORLD.hit && s.attackTicks < Attack.WORLD.hit + 3)
            Gui.drawRect(0, 0, w, h, 0x40FFFFFF);

        // Boss bar, moved down if a vanilla boss bar is showing.
        int bw = (int) (w * 0.52F), bx = (w - bw) / 2;
        int top = BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? 30 : 6;
        long now = System.currentTimeMillis();
        if (lagHp < s.hp) lagHp = s.hp;
        lagHp = Math.max(s.hp, lagHp - Math.min(100, now - lastTime) * 0.15);
        lastTime = now;
        boolean critical = s.hp < MahoragaConfig.maxHp * 0.25;
        text(f, "MAHORAGA", w / 2, top, 0xFFFFFF);
        Gui.drawRect(bx - 1, top + 10, bx + bw + 1, top + 18, 0xFF8A8A8A);
        Gui.drawRect(bx, top + 11, bx + bw, top + 17, 0xFF151015);
        Gui.drawRect(bx, top + 11, bx + (int) (bw * lagHp / MahoragaConfig.maxHp), top + 17, 0xFFE0C070);
        Gui.drawRect(bx, top + 11, bx + (int) (bw * s.hp / MahoragaConfig.maxHp), top + 17, critical ? 0xFFFF1818 : 0xFF8E1020);
        text(f, String.format("%,d / %,d HP", (int) Math.ceil(s.hp), (int) MahoragaConfig.maxHp), w / 2, top + 20,
                critical ? 0xFF5050 : 0xDDDDDD);
        if (critical) {
            int a = (int) (50 + 40 * Math.sin(now / 200.0)) << 24;
            Gui.drawRect(0, 0, w, 3, a | 0xFF0000);
            Gui.drawRect(0, h - 3, w, h, a | 0xFF0000);
            Gui.drawRect(0, 0, 3, h, a | 0xFF0000);
            Gui.drawRect(w - 3, 0, w, h, a | 0xFF0000);
        }

        if (ClientProxy.noticeTicks > 0) notice(f, w, top + 34, now);
        panel(f, s);
        abilities(f, s, w, h);
        if (s.combo >= 2)
            text(f, s.combo >= 6 ? "COMBO x" + s.combo + " - FINISHER!" : "COMBO x" + s.combo, w / 2, h - 78,
                    s.combo >= 6 ? 0xFF4040 : s.combo >= 4 ? 0xFFB040 : 0xFFFFFF);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private void text(FontRenderer f, String s, int cx, int y, int color) {
        f.drawStringWithShadow(s, cx - f.getStringWidth(s) / 2, y, color);
    }

    private void notice(FontRenderer f, int w, int y, long now) {
        int t = ClientProxy.noticeTicks, pct = ClientProxy.noticePercent;
        String name = Damage.values()[ClientProxy.noticeCategory].name();
        String msg = pct >= 100 ? "ADAPTATION COMPLETE! " + name + " RESISTANCE: 95%"
                : pct == 0 ? "ADAPTATION DETECTED - ANALYZING: " + name : name + " ADAPTATION: " + pct + "%";
        int half = f.getStringWidth(msg) / 2 + 20;
        float slide = Math.min(1F, Math.min(t, 55 - t) / 6F);
        y -= (int) ((1 - slide) * 20);
        if (pct >= 100 && t > 49) Gui.drawRect(0, 0, w, 2000, 0x50FFFFFF);
        Gui.drawRect(w / 2 - half, y, w / 2 + half, y + 22, 0xC0101014);
        wheel(w / 2 - half + 9, y + 10, 6, now * (pct >= 100 ? 0.6F : 0.08F), COLORS[ClientProxy.noticeCategory]);
        text(f, msg, w / 2 + 6, y + 6, pct >= 100 ? 0xFFE060 : 0xFFFFFF);
        Gui.drawRect(w / 2 - half + 4, y + 18, w / 2 + half - 4, y + 20, 0xFF303030);
        Gui.drawRect(w / 2 - half + 4, y + 18, w / 2 - half + 4 + (half * 2 - 8) * pct / 100, y + 20, 0xFFD0B050);
    }

    /** A plain eight-spoke wheel drawn with lines. */
    private void wheel(int x, int y, int r, float angle, int color) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor3f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
        GL11.glBegin(GL11.GL_LINES);
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(angle + i * 45), b = Math.toRadians(angle + i * 45 + 45);
            GL11.glVertex2d(x, y);
            GL11.glVertex2d(x + Math.cos(a) * r * 1.3, y + Math.sin(a) * r * 1.3);
            GL11.glVertex2d(x + Math.cos(a) * r, y + Math.sin(a) * r);
            GL11.glVertex2d(x + Math.cos(b) * r, y + Math.sin(b) * r);
        }
        GL11.glEnd();
        GL11.glColor3f(1, 1, 1);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private void panel(FontRenderer f, State s) {
        int y = 60;
        for (Damage d : Damage.values()) {
            int i = d.ordinal();
            if (s.exposures[i] == 0) continue;
            int pct = s.percent(i);
            Gui.drawRect(3, y, 100, y + 14, 0xA0101014);
            Gui.drawRect(5, y + 3, 12, y + 10, COLORS[i]);
            f.drawString(d.name(), 15, y + 3, 0xFFFFFF);
            String v = pct >= 100 ? "DONE" : pct + "%";
            f.drawString(v, 98 - f.getStringWidth(v), y + 3, pct >= 100 ? 0xFFE060 : 0xBBBBBB);
            Gui.drawRect(3, y + 12, 3 + 97 * pct / 100, y + 14, COLORS[i]);
            y += 16;
        }
    }

    private void abilities(FontRenderer f, State s, int w, int h) {
        Attack[] list;
        String[] names;
        KeyBinding[] keys;
        if (s.sword) {
            list = new Attack[] {Attack.SLASH_H, Attack.SLASH_V, Attack.THRUST, Attack.COMBO, Attack.COUNTER};
            names = new String[] {"SLASH", "VERT", "STAB", "COMBO", "CNTR"};
            keys = new KeyBinding[] {InputHandler.punch, InputHandler.vertical, InputHandler.uppercut,
                    InputHandler.dbl, InputHandler.counter};
        } else {
            list = new Attack[] {Attack.PUNCH, Attack.HEAVY, Attack.UPPERCUT, Attack.DOUBLE, Attack.KICK, Attack.SWEEP,
                    Attack.CHARGE, Attack.SLAM, Attack.GRAB, Attack.THROW, Attack.COUNTER};
            names = new String[] {"PUNCH", "HEAVY", "UPPR", "DBL", "KICK", "SWEEP", "CHRG", "SLAM", "GRAB", "THROW", "CNTR"};
            keys = new KeyBinding[] {InputHandler.punch, InputHandler.heavy, InputHandler.uppercut, InputHandler.dbl,
                    InputHandler.kick, InputHandler.sweep, InputHandler.charge, InputHandler.slam, InputHandler.grab,
                    InputHandler.throwKey, InputHandler.counter};
        }
        int size = 30, x = (w - list.length * (size + 2)) / 2, y = h - size - 4;
        for (int i = 0; i < list.length; i++) icon(f, s, list[i], names[i], keys[i], x + i * (size + 2), y, size);
        icon(f, s, Attack.WORLD, "WORLD", InputHandler.world, w - 48, h - 82, 44);
        String state = s.block ? "BLOCKING" : s.sword ? "SWORD MODE" : "PHYSICAL MODE";
        text(f, state, w / 2, y - 12, s.sword ? 0x80C0FF : 0xFFFFFF);
        f.drawStringWithShadow("Hold " + name(InputHandler.desummon) + " to desummon", 4, y - 24, 0x999999);
    }

    private String name(KeyBinding k) {
        return k.getKeyCode() == -100 ? "LMB" : k.getKeyCode() == -99 ? "RMB"
                : GameSettings.getKeyDisplayString(k.getKeyCode());
    }

    private void icon(FontRenderer f, State s, Attack a, String label, KeyBinding key, int x, int y, int size) {
        int cd = s.cooldowns[a.ordinal()];
        Gui.drawRect(x - 1, y - 1, x + size + 1, y + size + 1, cd == 0 ? 0xFFD0B050 : 0xFF404040);
        Gui.drawRect(x, y, x + size, y + size, cd == 0 ? 0xE0302028 : 0xE0121014);
        text(f, label, x + size / 2, y + 4, cd == 0 ? 0xFFFFFF : 0x777777);
        if (cd > 0) {
            Gui.drawRect(x, y + size - size * cd / Math.max(1, a.cooldown), x + size, y + size, 0x90000000);
            text(f, String.format("%.1f", cd / 20F), x + size / 2, y + size - 11, 0xFF9060);
        } else {
            text(f, name(key), x + size / 2, y + size - 11, 0xD0B050);
        }
        if (a == Attack.WORLD && cd == 0) text(f, "READY", x + size / 2, y - 11, 0xFFE060);
    }
}
