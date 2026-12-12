package com.skyframework.storagepotiontable.client;

import com.skyframework.storagepotiontable.PotionTableMod;

import net.fabricmc.api.ClientModInitializer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

public class PotionTableFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpgradeGuiManager.registerTab(PotionTableMod.CONTAINER_TYPE, PotionTableUpgradeTab::new);
	}
}
