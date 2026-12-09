package com.luishugomod01.client.parasito;

import com.luishugomod01.network.ParasitoSculkSyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

public class ParasitoSculkClientState {

    private static boolean active = false;
    private static int parasitoEntityId = -1;
    private static final int[] sequence = new int[6];
    private static int currentIndex = 0;
    private static int errorFlashTicks = 0;
    private static int successFlashTicks = 0;
    private static float steerX = 0.0F;
    private static float steerZ = 0.0F;
    private static boolean steerJump = false;
    private static float steerYawDelta = 0.0F;
    private static int pulseTicks = 0;
    private static int clearInputTicks = 0;

    public static void updateFromPayload(ParasitoSculkSyncPayload payload) {
        int oldIndex = currentIndex;
        boolean wasActive = active;
        active = payload.active();
        parasitoEntityId = payload.parasitoEntityId();
        if (!wasActive && active) {
            clearInputTicks = 0;
            steerX = 0.0F;
            steerZ = 0.0F;
            steerJump = false;
            steerYawDelta = 0.0F;
            KeyMapping.releaseAll();
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.gui != null) {
                Screen current = mc.gui.screen();
                if (current != null && !(current instanceof PauseScreen) && !(current instanceof DeathScreen)) {
                    mc.gui.setScreen(null);
                }
            }
        }
        String codes = payload.sequenceCodes();
        if (codes != null && codes.length() >= 6) {
            for (int i = 0; i < 6; i++) {
                int v = codes.charAt(i) - '0';
                sequence[i] = (v >= 0 && v <= 7) ? v : 0;
            }
        }
        currentIndex = Math.clamp(payload.currentIndex(), 0, 6);
        if (payload.errorFlash()) {
            errorFlashTicks = 10;
            successFlashTicks = 0;
        } else if (active && wasActive && currentIndex > oldIndex) {
            successFlashTicks = 8;
        }
        steerX = payload.steerX();
        steerZ = payload.steerZ();
        steerJump = payload.steerJump();
        steerYawDelta = payload.steerYawDelta();
        if (!active) {
            errorFlashTicks = 0;
            successFlashTicks = 0;
            pulseTicks = 0;
            steerX = 0.0F;
            steerZ = 0.0F;
            steerJump = false;
            steerYawDelta = 0.0F;
            if (wasActive) {
                clearInputTicks = 2;
                KeyMapping.releaseAll();
            }
        }
    }

    public static void tick(Minecraft client) {
        if (!active) {
            if (clearInputTicks > 0) {
                clearInputTicks--;
            }
            return;
        }
        pulseTicks++;
        if (errorFlashTicks > 0) {
            errorFlashTicks--;
        }
        if (successFlashTicks > 0) {
            successFlashTicks--;
        }
        if (client != null && client.player != null && !client.isPaused() && client.mouseHandler.isMouseGrabbed()) {
            client.player.setYRot(client.player.getYRot() + steerYawDelta);
        }
    }

    public static int mapGlfwKeyToQteIndex(int glfwKey) {
        return switch (glfwKey) {
            case InputConstants.KEY_W -> 0;
            case InputConstants.KEY_A -> 1;
            case InputConstants.KEY_S -> 2;
            case InputConstants.KEY_D -> 3;
            case InputConstants.KEY_Q -> 4;
            case InputConstants.KEY_E -> 5;
            case InputConstants.KEY_F -> 6;
            case InputConstants.KEY_SPACE -> 7;
            default -> -1;
        };
    }

    public static String labelForKey(int idx) {
        return switch (idx) {
            case 0 -> "W";
            case 1 -> "A";
            case 2 -> "S";
            case 3 -> "D";
            case 4 -> "Q";
            case 5 -> "E";
            case 6 -> "F";
            case 7 -> "ESPACIO";
            default -> "?";
        };
    }

    public static boolean isActive() { return active; }
    public static int getParasitoEntityId() { return parasitoEntityId; }
    public static int getSequenceKey(int index) { return (index >= 0 && index < 6) ? sequence[index] : 0; }
    public static int getCurrentIndex() { return currentIndex; }
    public static int getErrorFlashTicks() { return errorFlashTicks; }
    public static int getSuccessFlashTicks() { return successFlashTicks; }
    public static float getSteerX() { return steerX; }
    public static float getSteerZ() { return steerZ; }
    public static boolean isSteerJump() { return steerJump; }
    public static float getSteerYawDelta() { return steerYawDelta; }
    public static int getPulseTicks() { return pulseTicks; }
    public static boolean shouldClearInput() { return !active && clearInputTicks > 0; }

    public static void reset() {
        active = false;
        parasitoEntityId = -1;
        currentIndex = 0;
        errorFlashTicks = 0;
        successFlashTicks = 0;
        steerX = 0.0F;
        steerZ = 0.0F;
        steerJump = false;
        steerYawDelta = 0.0F;
        pulseTicks = 0;
        clearInputTicks = 0;
        KeyMapping.releaseAll();
    }
}
