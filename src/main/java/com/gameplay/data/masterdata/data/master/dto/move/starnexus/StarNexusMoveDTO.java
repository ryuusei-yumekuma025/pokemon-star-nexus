package com.gameplay.data.masterdata.data.master.dto.move.starnexus;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gameplay.data.masterdata.data.master.registry.move.combat.PokemonMoveRegistry;
import com.gameplay.data.masterdata.template.move.combat.pokemon.PokemonMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.data.masterdata.template.move.starnexus.phase.AsterismPhase;
import com.gameplay.data.masterdata.template.move.starnexus.phase.ConstellationPhase;
import com.gameplay.data.masterdata.template.move.starnexus.phase.NovaPhase;
import com.utils.JsonParse;
import com.utils.ListUtils;
import com.utils.StringUtils;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StarNexusMoveDTO(
		@JsonProperty("id")
		int id,
		@JsonProperty("code")
		String code,
		@JsonProperty("prototype")
		String prototype,
		@JsonProperty("base_power") @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
		List<Integer> basePower,
		@JsonProperty("target") @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
		List<String> target,
		@JsonProperty("tags") @JsonDeserialize(using = JsonParse.TagsDeserializer.class)
		List<List<String>> tags
) {
	public StarNexusMoveDTO {
		code = StringUtils.requireUpperSnakeCase(code, "Resonance Move Code");

		prototype = StringUtils.requireUpperSnakeCase(prototype, "Resonance Move Prototype");

		basePower = ListUtils.normalizedMoveDataList(basePower, -1, "BasePower");
		target = ListUtils.normalizedMoveDataList(target, "SELF", "Target");
		tags = ListUtils.normalizedMoveDataList(tags, List.of(), "Tags");
	}

	public StarNexusMove create(String starPartnerId) {
		PokemonMove movePrototype = PokemonMoveRegistry.getByCode(prototype);

		NovaPhase.Builder novaPhase = new NovaPhase.Builder()
				.setBasePower(basePower.getFirst())
				.setTarget(target.getFirst())
				.setTags(tags.getFirst());

		AsterismPhase.Builder asterismPhase = new AsterismPhase.Builder()
				.setBasePower(basePower.get(1))
				.setTarget(target.get(1))
				.setTags(tags.get(1));

		ConstellationPhase.Builder constellationPhase = new ConstellationPhase.Builder()
				.setBasePower(basePower.get(2))
				.setTarget(target.get(2))
				.setTags(tags.get(2));

		StarNexusMove.Builder builder = new StarNexusMove.Builder(starPartnerId, id, code, movePrototype)
				.addNovaPhase(novaPhase.build())
				.addAsterismPhase(asterismPhase.build())
				.addConstellationPhase(constellationPhase.build());

		return builder.build();
	}
}
