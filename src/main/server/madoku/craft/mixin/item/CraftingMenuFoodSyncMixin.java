package madoku.craft.mixin.item;

import madoku.craft.java.items.ItemsCategoriesManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class CraftingMenuFoodSyncMixin {
	@Inject(method = "clicked", at = @At("HEAD"))
	private void madokuCraft$normalizeFoodStacksBeforeClick(
		int slotId,
		int button,
		ClickType clickType,
		Player player,
		CallbackInfo callback
	) {
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		if (slotId != 0 || (!(menu instanceof CraftingMenu) && !(menu instanceof InventoryMenu))) {
			return;
		}

		Slot resultSlot = menu.getSlot(0);
		ItemStack result = resultSlot.getItem();
		ItemStack carried = menu.getCarried();
		ItemsCategoriesManager.normalizeManagedFoodStack(result);
		ItemsCategoriesManager.normalizeManagedFoodStack(carried);
	}
}
