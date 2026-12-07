package madoku.craft.mixin.itemstack;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PatchedDataComponentMap.class)
public interface PatchedDataComponentMapAccessor {
	@Accessor("prototype")
	DataComponentMap madokuCraft$getPrototype();

	@Mutable
	@Accessor("prototype")
	void madokuCraft$setPrototype(DataComponentMap prototype);
}
