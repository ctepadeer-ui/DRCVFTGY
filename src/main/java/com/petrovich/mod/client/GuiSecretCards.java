package com.petrovich.mod.client;

import com.petrovich.mod.network.ModNetwork;
import com.petrovich.mod.network.PacketPickCard;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GuiSecretCards extends GuiScreen {
    private final List<ItemStack> cards = new ArrayList<>();
    private boolean revealed = false;

    @Override
    public void initGui() {
        this.buttonList.clear();
        if (cards.isEmpty()) {
            rollThreeCards();
        }

        int cardWidth = 90;
        int spacing = 14;
        int totalWidth = cardWidth * 3 + spacing * 2;
        int startX = (this.width - totalWidth) / 2;
        int y = this.height / 2 + 30;

        for (int i = 0; i < 3; i++) {
            this.buttonList.add(new GuiButton(i, startX + i * (cardWidth + spacing), y, cardWidth, 20,
                "Обрати #" + (i + 1)));
        }
        this.buttonList.add(new GuiButton(10, this.width / 2 - 55, y + 32, 110, 20,
            revealed ? "Сховати карти" : "Відкрити карти"));
    }

    private void rollThreeCards() {
        cards.clear();
        List<Item> pool = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS.getValuesCollection()) {
            if (item != null && item != Items.AIR && item.getRegistryName() != null) {
                pool.add(item);
            }
        }
        Random rand = new Random();
        for (int i = 0; i < 3; i++) {
            if (!pool.isEmpty()) {
                Item picked = pool.get(rand.nextInt(pool.size()));
                cards.add(new ItemStack(picked, 1));
            } else {
                cards.add(new ItemStack(Items.NETHER_STAR, 1));
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 10) {
            revealed = !revealed;
            button.displayString = revealed ? "Сховати карти" : "Відкрити карти";
            return;
        }
        if (button.id >= 0 && button.id < cards.size()) {
            ItemStack chosen = cards.get(button.id);
            if (chosen.getItem().getRegistryName() != null) {
                ModNetwork.INSTANCE.sendToServer(new PacketPickCard(chosen.getItem().getRegistryName().toString()));
            }
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        this.drawCenteredString(this.fontRenderer,
            TextFormatting.GOLD + "" + TextFormatting.BOLD + "3 Секретні Карти — Пікова Чекушка 67",
            this.width / 2, this.height / 2 - 75, 0xFFFFFF);

        this.drawCenteredString(this.fontRenderer,
            TextFormatting.GRAY + "За кожною картою ховається випадковий предмет з гри",
            this.width / 2, this.height / 2 - 60, 0xCCCCCC);

        int cardWidth = 90;
        int cardHeight = 76;
        int spacing = 14;
        int totalWidth = cardWidth * 3 + spacing * 2;
        int startX = (this.width - totalWidth) / 2;
        int cardY = this.height / 2 - 48;

        for (int i = 0; i < 3; i++) {
            int cx = startX + i * (cardWidth + spacing);
            int borderColor = revealed ? 0xFFFFD700 : 0xFFAA55FF;
            drawRect(cx - 2, cardY - 2, cx + cardWidth + 2, cardY + cardHeight + 2, borderColor);
            drawRect(cx, cardY, cx + cardWidth, cardY + cardHeight, 0xEE1E1630);

            if (revealed) {
                ItemStack stack = cards.get(i);
                RenderHelper.enableGUIStandardItemLighting();
                this.itemRender.renderItemAndEffectIntoGUI(stack, cx + cardWidth / 2 - 8, cardY + 18);
                RenderHelper.disableStandardItemLighting();

                String name = stack.getDisplayName();
                if (name.length() > 14) name = name.substring(0, 13) + "…";
                this.drawCenteredString(this.fontRenderer, name, cx + cardWidth / 2, cardY + 50, 0xFFFFFF);
            } else {
                this.drawCenteredString(this.fontRenderer,
                    TextFormatting.LIGHT_PURPLE + "" + TextFormatting.BOLD + "?",
                    cx + cardWidth / 2, cardY + 26, 0xFFFFFF);
                this.drawCenteredString(this.fontRenderer,
                    TextFormatting.GRAY + "Секрет #" + (i + 1),
                    cx + cardWidth / 2, cardY + 50, 0xAAAAAA);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
