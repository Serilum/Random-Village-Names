package com.serilum.randomvillagenames.data;

import com.serilum.randomvillagenames.util.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public class Constants {
	public static final TagKey<Structure> NAMED_VILLAGES = TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Reference.MOD_ID, "named_villages"));
}
