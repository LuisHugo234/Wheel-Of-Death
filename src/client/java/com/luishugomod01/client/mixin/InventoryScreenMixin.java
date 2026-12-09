package com.luishugomod01.client.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.vidas.VidasClientState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    @Unique
    private static final Identifier[] RULETA_PESADILLAS_CAMAS = new Identifier[] {
            Ruleta_Hardcore.id("textures/gui/pesadillas_cama_0.png"),
            Ruleta_Hardcore.id("textures/gui/pesadillas_cama_1.png"),
            Ruleta_Hardcore.id("textures/gui/pesadillas_cama_2.png"),
            Ruleta_Hardcore.id("textures/gui/pesadillas_cama_3.png"),
            Ruleta_Hardcore.id("textures/gui/pesadillas_cama_4.png")
    };

    protected InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBook, Inventory playerInventory, Component title) {
        super(menu, recipeBook, playerInventory, title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void ruleta$renderIndicadorPesadillas(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        int pct = VidasClientState.getDescansoPct();
        if (pct < 0) {
            return;
        }

        int stage;
        int borderColor;
        int line2Color;
        String line2Text;
        if (pct >= 76) {
            stage = 0;
            borderColor = 0xFF373737;
            line2Color = 0xFF66E0FF;
            line2Text = "Descansado";
        } else if (pct >= 51) {
            stage = 1;
            borderColor = 0xFF373737;
            line2Color = 0xFFCCCCCC;
            line2Text = "Estable";
        } else if (pct >= 26) {
            stage = 2;
            borderColor = 0xFF8E44AD;
            line2Color = 0xFFCC66FF;
            line2Text = "Cansado — ve a descansar en una cama";
        } else if (pct >= 1) {
            stage = 3;
            borderColor = 0xFFAA33CC;
            line2Color = 0xFFFF7777;
            line2Text = "Al borde de las pesadillas — ve a descansar en una cama";
        } else {
            stage = 4;
            long pulse = (System.currentTimeMillis() / 260L) % 2L;
            borderColor = pulse == 0 ? 0xFFFF3333 : 0xFFAA1122;
            line2Color = 0xFFFF3333;
            line2Text = "¡Pesadillas activas! Ve a descansar en una cama";
        }

        int x = this.leftPos + 128;
        int y = this.topPos + 61;
        int size = 18;

        extractor.fill(x, y, x + size, y + size, 0xFF8B8B8B);
        extractor.fill(x, y, x + size - 1, y + 1, borderColor);
        extractor.fill(x, y, x + 1, y + size - 1, borderColor);
        extractor.fill(x + 1, y + size - 1, x + size, y + size, 0xFFFFFFFF);
        extractor.fill(x + size - 1, y + 1, x + size, y + size, 0xFFFFFFFF);
        extractor.outline(x, y, size, size, borderColor);

        int shakeX = 0;
        int shakeY = 0;
        if (stage == 4) {
            long tickSlice = System.currentTimeMillis() / 90L;
            if (tickSlice % 5L == 0L) {
                shakeX = (tickSlice % 2L == 0L) ? 1 : -1;
            }
            if (tickSlice % 7L == 0L) {
                shakeY = ((tickSlice / 7L) % 2L == 0L) ? 1 : -1;
            }
        }

        extractor.blit(
                RenderPipelines.GUI_TEXTURED,
                RULETA_PESADILLAS_CAMAS[stage],
                x + 1 + shakeX,
                y + 1 + shakeY,
                0.0F,
                0.0F,
                16,
                16,
                16,
                16
        );

        boolean hovered = mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
        if (hovered && this.font != null) {
            Component l1 = Component.literal("Pesadillas (Descanso: " + pct + "%)");
            Component l2 = Component.literal(line2Text);
            int w = Math.max(this.font.width(l1), this.font.width(l2)) + 12;
            int h = 26;
            int bx = Math.clamp(mouseX + 10, 4, Math.max(4, this.width - w - 4));
            int by = Math.clamp(mouseY - h - 4, 4, Math.max(4, this.height - h - 4));

            extractor.fill(bx - 2, by - 2, bx + w + 2, by + h + 2, 0xAA000000);
            extractor.fill(bx, by, bx + w, by + h, 0xF4101018);
            extractor.outline(bx, by, w, h, stage >= 2 ? borderColor : 0xFF7C55AA);
            extractor.text(this.font, l1, bx + 6, by + 5, 0xFFFFFFFF, true);
            extractor.text(this.font, l2, bx + 6, by + 15, line2Color, true);
        }
    }
}
