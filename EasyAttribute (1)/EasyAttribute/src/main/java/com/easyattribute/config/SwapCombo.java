package com.easyattribute.config;

/** One hotbar swap combination: slots are stored 1-9 (as the player sees them). */
public class SwapCombo {
    public int slotA = 1;
    public int slotB = 9;
    /** GLFW key code, or -1 when unbound. */
    public int keyCode = -1;
    public boolean enabled = true;

    public SwapCombo() {
    }

    public SwapCombo(int slotA, int slotB, int keyCode, boolean enabled) {
        this.slotA = slotA;
        this.slotB = slotB;
        this.keyCode = keyCode;
        this.enabled = enabled;
    }
}
