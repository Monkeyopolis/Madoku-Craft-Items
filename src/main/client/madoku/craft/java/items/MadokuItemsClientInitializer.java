package madoku.craft.java.items;

import madoku.craft.java.core.module.MadokuClientRuntime;
import madoku.craft.java.core.module.MadokuModule;
import madoku.craft.java.core.module.MadokuModuleIds;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entrypoint for the standalone Items jar. */
public final class MadokuItemsClientInitializer implements ClientModInitializer, MadokuModule {
	@Override public net.minecraft.resources.ResourceLocation id() { return MadokuModuleIds.ITEMS; }
	@Override public void onInitializeClient() { MadokuClientRuntime.initialize(this); }
	@Override public void initialize() { MadokuItemsClient.initialize(); }
}
