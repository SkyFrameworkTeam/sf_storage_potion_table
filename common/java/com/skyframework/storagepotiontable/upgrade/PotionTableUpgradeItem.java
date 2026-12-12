package com.skyframework.storagepotiontable.upgrade;

import com.skyframework.storagepotiontable.PotionTableMod;

import net.minecraft.resources.ResourceLocation;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem.UpgradeConflictDefinition;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PotionTableUpgradeItem extends UpgradeItemBase<PotionTableUpgradeWrapper> {

	private static final UpgradeType<PotionTableUpgradeWrapper> TYPE = new UpgradeType<>(PotionTableUpgradeWrapper::new);

	/** Una por almacén, y solo en los tipos de almacén de su mod base (ver PotionTableMod#allowedIn). */
	private static final IUpgradeCountLimitConfig LIMITS = new IUpgradeCountLimitConfig() {
		@Override
		public int getMaxUpgradesPerStorage(String storageType, @Nullable ResourceLocation upgradeRegistryName) {
			return PotionTableMod.allowedIn(storageType) ? 1 : 0;
		}

		@Override
		public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
			return Integer.MAX_VALUE;
		}
	};

	public PotionTableUpgradeItem() {
		super(LIMITS);
	}

	@Override
	public UpgradeType<PotionTableUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of();
	}
}
