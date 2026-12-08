package madoku.craft.java.items;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.food.FoodProperties;
import java.util.List;
import java.util.Optional;

/** Registers Items-owned custom item types. */
public final class CustomItemsManager {
	private static final ResourceLocation SWEET_BERRY_COOKIE_ID = ResourceLocation.fromNamespaceAndPath(
		"madoku-craft",
		"sweet-berry-cookie"
	);
	private static final ResourceLocation COOKED_TROPICAL_FISH_ID = ResourceLocation.fromNamespaceAndPath(
		"madoku-craft",
		"cooked-tropical-fish"
	);
	private static final ResourceLocation BOWL_OF_MELON_ID = ResourceLocation.fromNamespaceAndPath(
		"madoku-craft",
		"bowl-of-melon"
	);
	private static final ResourceLocation GLOWBERRY_PIE_ID = ResourceLocation.fromNamespaceAndPath(
		"madoku-craft",
		"glowberry-pie"
	);

	public static final Item SWEET_BERRY_COOKIE = register(SWEET_BERRY_COOKIE_ID);
	public static final Item COOKED_TROPICAL_FISH = register(COOKED_TROPICAL_FISH_ID);
	public static final Item BOWL_OF_MELON = register(
		BOWL_OF_MELON_ID,
		new Item.Properties()
			.food(new FoodProperties(6, 0.0F, false, 1.6F, Optional.of(Items.BOWL.getDefaultInstance()), List.of()))
			.craftRemainder(Items.BOWL)
	);
	public static final Item GLOWBERRY_PIE = register(GLOWBERRY_PIE_ID);
	private static boolean initialized;

	private CustomItemsManager() { }

	public static void initialize() {
		if (initialized) return;
		initialized = true;
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(output -> {
			output.accept(SWEET_BERRY_COOKIE);
			output.accept(COOKED_TROPICAL_FISH);
			output.accept(BOWL_OF_MELON);
			output.accept(GLOWBERRY_PIE);
		});
	}

	private static Item register(ResourceLocation itemId) {
		return register(itemId, new Item.Properties());
	}

	private static Item register(ResourceLocation itemId, Item.Properties properties) {
		return Registry.register(
			BuiltInRegistries.ITEM,
			itemId,
			new Item(properties.stacksTo(64))
		);
	}
}
