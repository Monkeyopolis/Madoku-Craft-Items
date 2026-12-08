package madoku.craft.java.items;

import com.mojang.blaze3d.platform.InputConstants;
import madoku.craft.java.core.menu.MenuScreen;
import madoku.craft.java.core.menu.MenuSoundManager;
import madoku.craft.java.items.ItemPayloadAPIManager.UpgradeItemPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Dedicated screen for item-level upgrade inputs. */
public final class ItemMenuScreen extends AbstractContainerScreen<ItemMenu> {
	private static final ResourceLocation CONTAINER_TEXTURE = texture("madoku-menu/items-menu-container.png");
	private static final ResourceLocation[] ITEM_SLOT_TEXTURES = {
		texture("shared-ui/chestplate-slot.png"),
		texture("shared-ui/pickaxe-slot.png"),
		texture("shared-ui/sword-slot.png")
	};
	private static final ResourceLocation UPGRADE_TEXTURE = texture("shared-ui/upgrade-button.png");
	private static final ResourceLocation UPGRADE_HIGHLIGHTED_TEXTURE = texture("shared-ui/upgrade-button-highlighted.png");
	private static final ResourceLocation UPGRADE_LOCKED_TEXTURE = texture("shared-ui/upgrade-button-locked.png");
	private static final ResourceLocation EXIT_TEXTURE = texture("shared-ui/exit-button.png");
	private static final ResourceLocation EXIT_HIGHLIGHTED_TEXTURE = texture("shared-ui/exit-button-highlighted.png");
	private static final int PANEL_WIDTH = 176;
	private static final int PANEL_HEIGHT = 224;
	private static final int UPGRADE_BUTTON_X = 61;
	private static final int UPGRADE_BUTTON_Y = 103;
	private static final int UPGRADE_BUTTON_WIDTH = 54;
	private static final int UPGRADE_BUTTON_HEIGHT = 14;
	private static final int EXIT_X = 157;
	private static final int EXIT_Y = 7;
	private static final int EXIT_SIZE = 12;
	private static final int HEADER_CENTER_X = 88;
	private static final int HEADER_TEXT_COLOR = 0xFF404040;
	private static final float HEADER_TEXT_SCALE = 0.8F;
	private int placeholderTick;

	public ItemMenuScreen(ItemMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = PANEL_WIDTH;
		this.imageHeight = PANEL_HEIGHT;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void containerTick() {
		super.containerTick();
		placeholderTick++;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit( CONTAINER_TEXTURE, leftPos, topPos, 0.0F, 0.0F, 256, 256, 256, 256);

		if (!getMenu().slots.get(ItemMenu.UPGRADE_SLOT_START).hasItem()) {
			blitSlotIcon(graphics, itemPlaceholderTexture(), ItemMenu.TARGET_SLOT_X, ItemMenu.TARGET_SLOT_Y);
		}

		ItemMenu.UpgradeRequirements requirements = getMenu().getUpgradeRequirements();
		drawUpgradeRequirements(graphics, requirements);

		boolean upgradeHovered = requirements.canUpgrade()
			&& contains(leftPos + UPGRADE_BUTTON_X, topPos + UPGRADE_BUTTON_Y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, mouseX, mouseY);
		ResourceLocation upgradeTexture = !requirements.canUpgrade()
			? UPGRADE_LOCKED_TEXTURE
			: upgradeHovered ? UPGRADE_HIGHLIGHTED_TEXTURE : UPGRADE_TEXTURE;
		graphics.blit(
			
			upgradeTexture,
			leftPos + UPGRADE_BUTTON_X,
			topPos + UPGRADE_BUTTON_Y,
			0.0F,
			0.0F,
			UPGRADE_BUTTON_WIDTH,
			UPGRADE_BUTTON_HEIGHT,
			UPGRADE_BUTTON_WIDTH,
			UPGRADE_BUTTON_HEIGHT
		);
		drawTextCenteredInButton(graphics, Component.translatable("menu.madoku-craft.items.upgrade").getString());

		boolean exitHovered = contains(leftPos + EXIT_X, topPos + EXIT_Y, EXIT_SIZE, EXIT_SIZE, mouseX, mouseY);
		graphics.blit(
			
			exitHovered ? EXIT_HIGHLIGHTED_TEXTURE : EXIT_TEXTURE,
			leftPos + EXIT_X,
			topPos + EXIT_Y,
			0.0F,
			0.0F,
			EXIT_SIZE,
			EXIT_SIZE,
			EXIT_SIZE,
			EXIT_SIZE
		);
		drawCenteredText(graphics, Component.translatable("menu.madoku-craft.items.title").getString(), HEADER_CENTER_X, 7);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// The background art supplies the inventory layout; only the custom heading is shown.
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
		for (Slot slot : getMenu().slots) {
			if (!slot.isActive() || !slot.hasItem()) {
				continue;
			}
			if (contains(leftPos + slot.x, topPos + slot.y, 16, 16, mouseX, mouseY)) {
				graphics.renderTooltip(this.font, slot.getItem(), mouseX, mouseY);
				return;
			}
		}

		ItemMenu.UpgradeRequirements requirements = getMenu().getUpgradeRequirements();
		int[] ingredientX = {ItemMenu.ITEM_REQUIREMENT_SLOT_X, ItemMenu.EXPERIENCE_REQUIREMENT_SLOT_X, ItemMenu.ESSENCE_REQUIREMENT_SLOT_X};
		for (int index = 0; index < requirements.ingredients().size() && index < ingredientX.length; index++) {
			if (contains(leftPos + ingredientX[index], topPos + ItemMenu.REQUIREMENT_SLOT_Y, 16, 16, mouseX, mouseY)) {
				graphics.renderTooltip(this.font, new ItemStack(requirements.ingredients().get(index).item()), mouseX, mouseY);
				return;
			}
		}

		super.renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
		if (contains(leftPos + EXIT_X, topPos + EXIT_Y, EXIT_SIZE, EXIT_SIZE, (int) mouseX, (int) mouseY)) {
			MenuSoundManager.playButtonClick();
			super.onClose();
			Minecraft.getInstance().setScreen(new MenuScreen());
			return true;
		}
		if (contains(leftPos + UPGRADE_BUTTON_X, topPos + UPGRADE_BUTTON_Y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, (int) mouseX, (int) mouseY)) {
			if (getMenu().getUpgradeRequirements().canUpgrade()) {
				MenuSoundManager.playButtonClick();
				ClientPlayNetworking.send(new UpgradeItemPayload());
			}
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private void drawUpgradeRequirements(GuiGraphics graphics, ItemMenu.UpgradeRequirements requirements) {
		int itemX = ItemMenu.ITEM_REQUIREMENT_SLOT_X;
		int bottleX = ItemMenu.EXPERIENCE_REQUIREMENT_SLOT_X;
		int essenceX = ItemMenu.ESSENCE_REQUIREMENT_SLOT_X;
		int slotY = ItemMenu.REQUIREMENT_SLOT_Y;
		if (!requirements.hasTarget()) {
			return;
		}

		int[] ingredientX = { itemX, bottleX, essenceX };
		for (int index = 0; index < requirements.ingredients().size() && index < ingredientX.length; index++) {
			ItemMenu.IngredientRequirement requirement = requirements.ingredients().get(index);
			drawRequirement(graphics, new ItemStack(requirement.item()), requirement, ingredientX[index], slotY);
		}
	}

	private void drawRequirement(
		GuiGraphics graphics,
		ItemStack requiredItem,
		ItemMenu.IngredientRequirement requirement,
		int slotX,
		int slotY
	) {
		graphics.renderItem(requiredItem, leftPos + slotX, topPos + slotY);
		drawRequirementText(graphics, requirement, slotX, slotY);
	}

	private void drawRequirementText(
		GuiGraphics graphics,
		ItemMenu.IngredientRequirement requirement,
		int slotX,
		int slotY
	) {
		String text = requirement.displayText();
		float scale = Math.min(0.7F, 14.0F / Math.max(1, this.font.width(text)));
		float textWidth = this.font.width(text) * scale;
		float textHeight = this.font.lineHeight * scale;
		int x = Math.round(leftPos + slotX + 8.0F - textWidth / 2.0F);
		int y = Math.round(topPos + slotY + 16.0F - textHeight);
		int color = requirement.isMet() ? 0xFF55FF55 : 0xFFFF5555;
		graphics.pose().pushPose();
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.drawString(this.font, text, Math.round(x / scale), Math.round(y / scale), color, true);
		graphics.pose().popPose();
	}

	private void drawTextCenteredInButton(GuiGraphics graphics, String text) {
		float scale = HEADER_TEXT_SCALE;
		float textWidth = this.font.width(text) * scale;
		float textHeight = this.font.lineHeight * scale;
		int x = Math.round(leftPos + UPGRADE_BUTTON_X + UPGRADE_BUTTON_WIDTH / 2.0F - textWidth / 2.0F);
		int y = Math.round(topPos + UPGRADE_BUTTON_Y + UPGRADE_BUTTON_HEIGHT / 2.0F - textHeight / 2.0F) + 1;
		graphics.pose().pushPose();
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.drawString(this.font, text, Math.round(x / scale), Math.round(y / scale), HEADER_TEXT_COLOR, false);
		graphics.pose().popPose();
	}

	private void drawCenteredText(GuiGraphics graphics, String text, int centerX, int y) {
		int textWidth = Math.round(this.font.width(text) * HEADER_TEXT_SCALE);
		int x = leftPos + centerX - textWidth / 2;
		graphics.pose().pushPose();
		graphics.pose().scale(HEADER_TEXT_SCALE, HEADER_TEXT_SCALE, 1.0F);
		graphics.drawString(this.font, text, Math.round(x / HEADER_TEXT_SCALE), Math.round((topPos + y) / HEADER_TEXT_SCALE), HEADER_TEXT_COLOR, false);
		graphics.pose().popPose();
	}

	private void blitSlotIcon(GuiGraphics graphics, ResourceLocation texture, int x, int y) {
		graphics.blit( texture, leftPos + x, topPos + y, 0.0F, 0.0F, 16, 16, 16, 16);
	}

	private ResourceLocation itemPlaceholderTexture() {
		return ITEM_SLOT_TEXTURES[(placeholderTick / 40) % ITEM_SLOT_TEXTURES.length];
	}

	private static boolean contains(int x, int y, int width, int height, int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private static ResourceLocation texture(String path) {
		return ResourceLocation.fromNamespaceAndPath("madoku-craft", "textures/" + path);
	}
}
