package com.skyframework.storagepotiontable;

import com.skyframework.storagepotiontable.upgrade.PotionTableUpgradeItem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

public class PotionTableFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		PotionTableMod.Config.load(FabricLoader.getInstance().getConfigDir());
		ServerLifecycleEvents.SERVER_STARTING.register(server -> PotionTableMod.Config.load(FabricLoader.getInstance().getConfigDir()));
		PotionTableMod.UPGRADE_ITEM = Registry.register(BuiltInRegistries.ITEM, PotionTableMod.UPGRADE_ID, new PotionTableUpgradeItem());
		UpgradeContainerRegistry.register(PotionTableMod.UPGRADE_ID, PotionTableMod.CONTAINER_TYPE);
		ItemGroupEvents.modifyEntriesEvent(PotionTableMod.BASE_TAB).register(entries ->
				entries.addAfter(BuiltInRegistries.ITEM.get(PotionTableMod.CREATIVE_ANCHOR), PotionTableMod.UPGRADE_ITEM));
	}
}
