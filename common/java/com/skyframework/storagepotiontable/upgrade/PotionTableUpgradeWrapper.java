package com.skyframework.storagepotiontable.upgrade;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Sophisticated llama a tick() mientras llevas la mochila / el almacén está cargado. */
public class PotionTableUpgradeWrapper extends UpgradeWrapperBase<PotionTableUpgradeWrapper, PotionTableUpgradeItem> implements ITickableUpgrade {

	private static final int IDLE_COOLDOWN = 20;

	private final BrewingLogic brewingLogic;

	protected PotionTableUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
		this.brewingLogic = new BrewingLogic(upgrade, upgradeSaveHandler);
	}

	public BrewingLogic getBrewingLogic() {
		return brewingLogic;
	}

	@Override
	public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
		if (level.isClientSide || isInCooldown(level)) {
			return;
		}
		boolean busy = brewingLogic.tick(level);
		setCooldown(level, busy ? BrewingLogic.STEP : IDLE_COOLDOWN);
	}
}
