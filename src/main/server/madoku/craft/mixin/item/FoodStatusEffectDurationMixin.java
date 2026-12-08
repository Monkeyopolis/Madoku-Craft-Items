package madoku.craft.mixin.item;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/** Food effects are represented by FoodProperties in the 1.21.1 item API. */
@Mixin(Item.class)
public abstract class FoodStatusEffectDurationMixin {
}
