package com.skyframework.storagepotiontable;

import com.skyframework.storagepotiontable.client.PotionTableUpgradeTab;
import com.skyframework.storagepotiontable.upgrade.PotionTableUpgradeItem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;

@Mod(PotionTableMod.MOD_ID)
public class PotionTableNeoForge {
	public PotionTableNeoForge(IEventBus modBus) {
		PotionTableMod.Config.load(FMLPaths.CONFIGDIR.get());
		NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> PotionTableMod.Config.load(FMLPaths.CONFIGDIR.get()));
		modBus.addListener((RegisterEvent event) -> event.register(Registries.ITEM, helper -> {
			PotionTableMod.UPGRADE_ITEM = new PotionTableUpgradeItem();
			helper.register(PotionTableMod.UPGRADE_ID, PotionTableMod.UPGRADE_ITEM);
		}));
		modBus.addListener((FMLCommonSetupEvent event) ->
				event.enqueueWork(() -> UpgradeContainerRegistry.register(PotionTableMod.UPGRADE_ID, PotionTableMod.CONTAINER_TYPE)));
		modBus.addListener(PotionTableNeoForge::onBuildCreativeTabs);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			// Mismo evento en el que Sophisticated registra sus pestañas.
			modBus.addListener((RegisterMenuScreensEvent event) ->
					UpgradeGuiManager.registerTab(PotionTableMod.CONTAINER_TYPE, PotionTableUpgradeTab::new));
		}
	}

	private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (!event.getTabKey().equals(PotionTableMod.BASE_TAB)) {
			return;
		}
		Item anchorItem = BuiltInRegistries.ITEM.get(PotionTableMod.CREATIVE_ANCHOR);
		ItemStack anchor = event.getParentEntries().stream().filter(stack -> stack.is(anchorItem)).findFirst().orElse(null);
		ItemStack ours = new ItemStack(PotionTableMod.UPGRADE_ITEM);
		if (anchor != null) {
			event.insertAfter(anchor, ours, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else {
			event.accept(ours);
		}
	}
}
