package madoku.craft.mixin.item;

import madoku.craft.java.items.ItemsCategoriesAPIManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FuelValues;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FuelValues.class)
public abstract class FuelValuesMixin {
	@Inject(method = "isFuel", at = @At("RETURN"), cancellable = true)
	private void madokuCraft$acceptConfiguredFuel(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
		if (ItemsCategoriesAPIManager.isConfiguredFuel(stack)) {
			callback.setReturnValue(true);
		}
	}

	@Inject(method = "burnDuration", at = @At("RETURN"), cancellable = true)
	private void madokuCraft$useConfiguredFuelDuration(ItemStack stack, CallbackInfoReturnable<Integer> callback) {
		int adjustedTicks = ItemsCategoriesAPIManager.adjustFuelTicks(stack, callback.getReturnValueI());
		callback.setReturnValue(adjustedTicks);
	}
}
