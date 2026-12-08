package madoku.craft.mixin.item;

import madoku.craft.java.items.ItemsCategoriesAPIManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Uses the 1.21.1 furnace fuel API while preserving configured fuel values. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FuelValuesMixin {
	@Inject(method = "isFuel", at = @At("RETURN"), cancellable = true)
	private static void madokuCraft$acceptConfiguredFuel(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
		if (ItemsCategoriesAPIManager.isConfiguredFuel(stack)) {
			callback.setReturnValue(true);
		}
	}

	@Inject(method = "getBurnDuration", at = @At("RETURN"), cancellable = true)
	private void madokuCraft$useConfiguredFuelDuration(ItemStack stack, CallbackInfoReturnable<Integer> callback) {
		callback.setReturnValue(ItemsCategoriesAPIManager.adjustFuelTicks(stack, callback.getReturnValueI()));
	}
}
