package com.serilum.randomvillagenames.compat;

import com.natamus.collective.functions.BlockFunctions;
import com.natamus.collective.functions.CommandFunctions;
import com.natamus.collective.services.Services;
import com.serilum.randomvillagenames.config.ConfigHandler;
import com.serilum.randomvillagenames.data.Constants;
import com.serilum.randomvillagenames.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class ModCompatibility {
	public static boolean isVillageMarkerModLoaded() {
		return ConfigHandler.nameVillageWaystones && Services.MODLOADER.isModLoaded("waystones");
	}

	public static boolean isVillageMarker(Level level, BlockState blockState) {
		return isLowerWaystoneHalf(level, blockState);
	}

	public static boolean isVillageMarkerReady(ServerLevel serverLevel, BlockPos markerPos) {
		return isInitializedWaystone(serverLevel, markerPos);
	}

	public static void nameVillageMarker(ServerLevel serverLevel, BlockPos markerPos) {
		BlockEntity markerEntity = serverLevel.getBlockEntity(markerPos);
		if (markerEntity == null || hasWaystoneName(serverLevel, markerEntity)) {
			return;
		}

		String villageName = getVillageNameAt(serverLevel, markerPos);
		if (villageName == null) {
			return;
		}

		nameWaystone(serverLevel, markerPos, villageName);
	}

	private static String getVillageNameAt(ServerLevel serverLevel, BlockPos pos) {
		StructureStart villageStart = serverLevel.structureManager().getStructureWithPieceAt(pos, Constants.NAMED_VILLAGES);
		if (!villageStart.isValid()) {
			return null;
		}

		BlockPos villagePos = villageStart.getChunkPos().getWorldPosition();
		if (Util.isVillageSigned(serverLevel, villagePos) && !Util.hasVillageName(serverLevel, villagePos)) {
			return null;
		}

		return Util.getVillageName(serverLevel, villagePos);
	}

	private static boolean isLowerWaystoneHalf(Level level, BlockState blockState) {
		if (!blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER) {
			return false;
		}

		String blockId = BlockFunctions.getBlockId(level, blockState.getBlock());
		return blockId.startsWith("waystones:") && blockId.endsWith("waystone");
	}

	private static boolean isInitializedWaystone(ServerLevel serverLevel, BlockPos waystonePos) {
		BlockEntity waystoneEntity = serverLevel.getBlockEntity(waystonePos);
		if (waystoneEntity == null) {
			return false;
		}

		return waystoneEntity.saveWithoutMetadata(serverLevel.registryAccess()).contains("UUID");
	}

	private static boolean hasWaystoneName(ServerLevel serverLevel, BlockEntity waystoneEntity) {
		String nameJson = waystoneEntity.getUpdateTag(serverLevel.registryAccess()).getCompound("Waystone").getString("NameV2");
		if (nameJson.isEmpty()) {
			return false;
		}

		Component name = Component.Serializer.fromJson(nameJson, serverLevel.registryAccess());
		return name != null && !name.getString().isEmpty();
	}

	private static void nameWaystone(ServerLevel serverLevel, BlockPos waystonePos, String name) {
		BlockState lowerState = serverLevel.getBlockState(waystonePos);
		BlockState upperState = serverLevel.getBlockState(waystonePos.above());
		String waystoneType = BlockFunctions.getBlockId(serverLevel, lowerState.getBlock()).replace("waystones:", "");
		CommandFunctions.getRawCommandOutput(serverLevel, null, "waystones place " + waystonePos.getX() + " " + waystonePos.getY() + " " + waystonePos.getZ() + " " + waystoneType + " " + name);

		serverLevel.setBlockAndUpdate(waystonePos, lowerState);
		serverLevel.setBlockAndUpdate(waystonePos.above(), upperState);
	}
}
