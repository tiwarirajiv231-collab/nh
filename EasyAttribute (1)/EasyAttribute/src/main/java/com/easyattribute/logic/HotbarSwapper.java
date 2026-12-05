package com.easyattribute.logic;

import com.easyattribute.config.EasyAttributeConfig;
import com.easyattribute.config.SwapCombo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Polls the configured keys once per client tick and performs swaps through the normal
 * inventory click (SlotActionType.SWAP) - the same action vanilla sends when you hover a
 * slot in your inventory and press a number key.
 */
public final class HotbarSwapper {
    /** Combos whose key is currently held (so a swap fires once per key press). */
    private static final Set<SwapCombo> DOWN = Collections.newSetFromMap(new IdentityHashMap<>());

    private HotbarSwapper() {
    }

    public static void resetState() {
        DOWN.clear();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) {
            DOWN.clear();
            return;
        }
        List<SwapCombo> combos = EasyAttributeConfig.get().combos;
        if (combos.isEmpty()) {
            return;
        }

        long window = client.getWindow().getHandle();
        boolean canAct = client.currentScreen == null;

        for (SwapCombo combo : combos) {
            if (combo.keyCode < 0) {
                DOWN.remove(combo);
                continue;
            }
            if (!InputUtil.isKeyPressed(window, combo.keyCode)) {
                DOWN.remove(combo);
                continue;
            }
            // add() is true only on the first tick the key is down
            if (DOWN.add(combo) && canAct && combo.enabled) {
                swap(client, player, combo);
            }
        }
    }

    private static void swap(MinecraftClient client, ClientPlayerEntity player, SwapCombo combo) {
        if (player.isSpectator() || player.currentScreenHandler != player.playerScreenHandler) {
            return;
        }
        int a = combo.slotA - 1;
        int b = combo.slotB - 1;
        if (a == b || a < 0 || b < 0 || a > 8 || b > 8) {
            return;
        }

        ItemStack stackA = player.getInventory().getStack(a).copy();
        ItemStack stackB = player.getInventory().getStack(b).copy();
        if (stackA.isEmpty() && stackB.isEmpty()) {
            notify(client, Text.literal("Slots " + combo.slotA + " and " + combo.slotB + " are both empty").formatted(Formatting.GRAY));
            return;
        }

        // Player screen handler: hotbar slots are indices 36-44. Button = hotbar slot to swap with.
        client.interactionManager.clickSlot(player.playerScreenHandler.syncId, 36 + a, b, SlotActionType.SWAP, player);

        MutableText msg = Text.literal("Swapped slot " + combo.slotA + " (").formatted(Formatting.GREEN)
                .append(describe(stackA))
                .append(Text.literal(") <-> slot " + combo.slotB + " (").formatted(Formatting.GREEN))
                .append(describe(stackB))
                .append(Text.literal(")").formatted(Formatting.GREEN));
        notify(client, msg);
    }

    private static Text describe(ItemStack stack) {
        return stack.isEmpty() ? Text.literal("empty").formatted(Formatting.GRAY) : stack.getName();
    }

    private static void notify(MinecraftClient client, Text text) {
        if (EasyAttributeConfig.get().showNotifications) {
            client.inGameHud.setOverlayMessage(text, false);
        }
    }
}
