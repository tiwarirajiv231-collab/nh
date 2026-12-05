package com.easyattribute.gui;

import com.easyattribute.config.EasyAttributeConfig;
import com.easyattribute.config.SwapCombo;
import com.easyattribute.logic.HotbarSwapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Paged list editor for hotbar swap combinations. Every change is saved immediately. */
public class EasyAttributeScreen extends Screen {
    private static final int ROW_H = 24;
    private static final int ROW_W = 306;
    private static final int TOP = 42;

    private final Screen parent;
    private final EasyAttributeConfig config = EasyAttributeConfig.get();

    private int page = 0;
    private int rowsPerPage = 5;
    private SwapCombo listening = null;
    private Text status = Text.empty();

    public EasyAttributeScreen(Screen parent) {
        super(Text.literal("Easy Attribute - Hotbar Swaps"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<SwapCombo> combos = config.combos;
        rowsPerPage = Math.max(1, (height - TOP - 72) / ROW_H);
        int pages = pageCount();
        page = Math.max(0, Math.min(page, pages - 1));

        int left = width / 2 - ROW_W / 2;
        int start = page * rowsPerPage;
        int end = Math.min(combos.size(), start + rowsPerPage);

        for (int i = start; i < end; i++) {
            final SwapCombo c = combos.get(i);
            int y = TOP + (i - start) * ROW_H;

            // Slot A
            addDrawableChild(ButtonWidget.builder(slotText(c.slotA), b -> {
                        c.slotA = nextSlot(c.slotA, c.slotB, Screen.hasShiftDown() ? -1 : 1);
                        b.setMessage(slotText(c.slotA));
                        changed();
                    })
                    .dimensions(left + 20, y, 50, 20)
                    .tooltip(Tooltip.of(Text.literal("First slot. Click = next, Shift+click = previous")))
                    .build());

            // Slot B
            addDrawableChild(ButtonWidget.builder(slotText(c.slotB), b -> {
                        c.slotB = nextSlot(c.slotB, c.slotA, Screen.hasShiftDown() ? -1 : 1);
                        b.setMessage(slotText(c.slotB));
                        changed();
                    })
                    .dimensions(left + 94, y, 50, 20)
                    .tooltip(Tooltip.of(Text.literal("Second slot. Click = next, Shift+click = previous")))
                    .build());

            // Key
            addDrawableChild(ButtonWidget.builder(keyText(c), b -> {
                        listening = c;
                        setStatus(Text.literal("Press a key for combination #" + (config.combos.indexOf(c) + 1)
                                + "  (Esc = cancel, Backspace = unbind)").formatted(Formatting.YELLOW));
                        clearAndInit();
                    })
                    .dimensions(left + 148, y, 90, 20)
                    .tooltip(Tooltip.of(Text.literal("Click, then press the key you want to use")))
                    .build());

            // Enabled toggle
            addDrawableChild(ButtonWidget.builder(onOff(c.enabled), b -> {
                        c.enabled = !c.enabled;
                        b.setMessage(onOff(c.enabled));
                        changed();
                    })
                    .dimensions(left + 242, y, 40, 20)
                    .tooltip(Tooltip.of(Text.literal("Enable / disable this combination")))
                    .build());

            // Remove
            addDrawableChild(ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), b -> {
                        config.combos.remove(c);
                        if (listening == c) {
                            listening = null;
                        }
                        changed();
                        setStatus(Text.literal("Combination removed").formatted(Formatting.GRAY));
                        clearAndInit();
                    })
                    .dimensions(left + 286, y, 20, 20)
                    .tooltip(Tooltip.of(Text.literal("Remove this combination")))
                    .build());
        }

        int cx = width / 2;
        int by = height - 28;

        addDrawableChild(ButtonWidget.builder(Text.literal("Swap notifications: " + (config.showNotifications ? "ON" : "OFF")), b -> {
                    config.showNotifications = !config.showNotifications;
                    b.setMessage(Text.literal("Swap notifications: " + (config.showNotifications ? "ON" : "OFF")));
                    changed();
                })
                .dimensions(cx - 100, height - 52, 200, 20)
                .build());

        addDrawableChild(ButtonWidget.builder(Text.literal("+ Add Combination"), b -> {
                    config.combos.add(new SwapCombo(1, 9, -1, true));
                    page = pageCount() - 1;
                    changed();
                    setStatus(Text.literal("Added. Click its key button to assign a key.").formatted(Formatting.GREEN));
                    clearAndInit();
                })
                .dimensions(cx - 155, by, 90, 20)
                .build());

        ButtonWidget prev = addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
                    page--;
                    clearAndInit();
                })
                .dimensions(cx - 58, by, 20, 20)
                .build());
        prev.active = page > 0;

        ButtonWidget next = addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
                    page++;
                    clearAndInit();
                })
                .dimensions(cx + 38, by, 20, 20)
                .build());
        next.active = page < pages - 1;

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx + 65, by, 90, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, 26, 0xFFFFFF);

        int left = width / 2 - ROW_W / 2;
        int start = page * rowsPerPage;
        int end = Math.min(config.combos.size(), start + rowsPerPage);
        for (int i = start; i < end; i++) {
            int y = TOP + (i - start) * ROW_H;
            context.drawTextWithShadow(textRenderer, "#" + (i + 1), left, y + 6, 0xAAAAAA);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("<->"), left + 82, y + 6, 0xFFFFFF);
        }

        if (config.combos.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("No combinations yet - click \"+ Add Combination\""), width / 2, TOP + 8, 0xAAAAAA);
        }

        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal((page + 1) + "/" + pageCount()), width / 2, height - 22, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Click slot to cycle (Shift = back). Settings save automatically."),
                width / 2, height - 66, 0x888888);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            SwapCombo c = listening;
            if (keyCode == GLFW.GLFW_KEY_UNKNOWN) {
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                listening = null;
                setStatus(Text.literal("Cancelled").formatted(Formatting.GRAY));
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                c.keyCode = -1;
                listening = null;
                changed();
                setStatus(Text.literal("Key unbound").formatted(Formatting.GRAY));
            } else {
                Text conflict = findConflict(c, keyCode);
                if (conflict != null) {
                    // keep listening so the player can try another key
                    setStatus(conflict.copy().formatted(Formatting.RED));
                } else {
                    c.keyCode = keyCode;
                    listening = null;
                    changed();
                    setStatus(Text.literal("Key set to ").formatted(Formatting.GREEN)
                            .append(keyName(keyCode)));
                }
            }
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (listening != null) {
            listening = null;
            setStatus(Text.literal("Cancelled").formatted(Formatting.GRAY));
            clearAndInit();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        EasyAttributeConfig.save();
        HotbarSwapper.resetState();
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ---- helpers -------------------------------------------------------------------------

    private void changed() {
        EasyAttributeConfig.save();
        HotbarSwapper.resetState();
    }

    private void setStatus(Text text) {
        this.status = text;
    }

    private int pageCount() {
        return Math.max(1, (config.combos.size() + rowsPerPage - 1) / rowsPerPage);
    }

    private static int nextSlot(int current, int other, int dir) {
        int v = current;
        do {
            v += dir;
            if (v > 9) {
                v = 1;
            }
            if (v < 1) {
                v = 9;
            }
        } while (v == other);
        return v;
    }

    private static Text slotText(int slot) {
        return Text.literal("Slot " + slot);
    }

    private static Text onOff(boolean on) {
        return on ? Text.literal("ON").formatted(Formatting.GREEN) : Text.literal("OFF").formatted(Formatting.RED);
    }

    private static Text keyName(int keyCode) {
        return InputUtil.Type.KEYSYM.createFromCode(keyCode).getLocalizedText();
    }

    private Text keyText(SwapCombo c) {
        if (listening == c) {
            return Text.literal("> press a key <").formatted(Formatting.YELLOW);
        }
        if (c.keyCode < 0) {
            return Text.literal("Unbound").formatted(Formatting.GRAY);
        }
        return keyName(c.keyCode);
    }

    /** Returns a message if the key is already used by another combination or a Minecraft control. */
    private Text findConflict(SwapCombo self, int keyCode) {
        List<SwapCombo> combos = config.combos;
        for (int i = 0; i < combos.size(); i++) {
            SwapCombo o = combos.get(i);
            if (o != self && o.keyCode == keyCode) {
                return Text.literal("That key is already used by combination #" + (i + 1) + ". Pick another key.");
            }
        }
        String translationKey = InputUtil.Type.KEYSYM.createFromCode(keyCode).getTranslationKey();
        for (KeyBinding kb : client.options.allKeys) {
            if (!kb.isUnbound() && kb.getBoundKeyTranslationKey().equals(translationKey)) {
                return Text.literal("That key is already used by Minecraft: ")
                        .append(Text.translatable(kb.getTranslationKey()))
                        .append(Text.literal(". Pick another key."));
            }
        }
        return null;
    }
}
