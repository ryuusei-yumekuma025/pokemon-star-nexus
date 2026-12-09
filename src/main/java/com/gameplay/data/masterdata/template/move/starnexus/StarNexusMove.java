package com.gameplay.data.masterdata.template.move.starnexus;

import com.gameplay.data.masterdata.attribute.move.MoveCategory;
import com.gameplay.data.masterdata.attribute.move.MoveTag;
import com.gameplay.data.masterdata.attribute.move.MoveTarget;
import com.gameplay.data.masterdata.attribute.move.MoveTier;
import com.gameplay.data.masterdata.attribute.type.PokemonType;
import com.gameplay.data.masterdata.data.master.registry.unit.starpartner.StandbyStarPartnerRegistry;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.pokemon.PokemonMove;
import com.gameplay.data.masterdata.template.move.starnexus.phase.AsterismPhase;
import com.gameplay.data.masterdata.template.move.starnexus.phase.ConstellationPhase;
import com.gameplay.data.masterdata.template.move.starnexus.phase.NovaPhase;
import com.gameplay.data.masterdata.template.move.starnexus.phase.StarNexusPhase;
import com.gameplay.data.masterdata.template.unit.type.playable.standby.StandbyStarPartner;
import com.utils.StringUtils;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class StarNexusMove extends Move {

	/*------------------------------------------------------------------------------------------------------------------
	1.	Fields																											*/

	private final String starPartnerId;
	private final PokemonMove movePrototype;
	private final PokemonType moveType;
	private final MoveCategory moveCategory;
	private final NovaPhase novaPhase;
	private final AsterismPhase asterismPhase;
	private final ConstellationPhase constellationPhase;

	/*------------------------------------------------------------------------------------------------------------------
	2.	Constructor																										*/

	private StarNexusMove(Builder builder) {
		super(builder);
		this.starPartnerId = builder.starPartnerId;
		this.movePrototype = builder.movePrototype;
		this.moveType = builder.moveType;
		this.moveCategory = builder.moveCategory;
		this.novaPhase = builder.novaPhase;
		this.asterismPhase = builder.asterismPhase;
		this.constellationPhase = builder.constellationPhase;
	}

	/*------------------------------------------------------------------------------------------------------------------
	3.	Getters																											*/

	@Override
	public int getMoveIdNo() {
		return Integer.parseInt(getMoveId().substring(getMoveId().length() - 3));
	}

	public StandbyStarPartner getStarPartner() {
		return StandbyStarPartnerRegistry.getStarPartnerById(starPartnerId);
	}

	public PokemonMove getMovePrototype() {
		return movePrototype;
	}

	@Override
	public PokemonType getMoveType() {
		return moveType;
	}

	@Override
	public MoveCategory getMoveCategory() {
		return moveCategory;
	}

	//	Phase 1 (Nova) / 2 (Asterism) / 3 (Constellation) đã được gắn dữ liệu chưa (getter theo phase sẽ lỗi nếu chưa gắn)
	public boolean hasPhase(int phase) {
		return switch (phase) {
			case 1 -> novaPhase != null;
			case 2 -> asterismPhase != null;
			case 3 -> constellationPhase != null;
			default -> false;
		};
	}

	public int getBasePower(int phase) {
		return switch (phase) {
			case 1 -> novaPhase.getBasePower();
			case 2 -> asterismPhase.getBasePower();
			case 3 -> constellationPhase.getBasePower();
			default -> 0;
		};
	}

	public MoveTarget getMoveTarget(int phase) {
		return switch (phase) {
			case 1 -> novaPhase.getMoveTarget();
			case 2 -> asterismPhase.getMoveTarget();
			case 3 -> constellationPhase.getMoveTarget();
			default -> null;
		};
	}

	public Set<MoveTag> getMoveTagSet(int phase) {
		return switch (phase) {
			case 1 -> novaPhase.getMoveTagSet();
			case 2 -> asterismPhase.getMoveTagSet();
			case 3 -> constellationPhase.getMoveTagSet();
			default -> EnumSet.noneOf(MoveTag.class);
		};
	}

	public boolean hasTag(int phase, MoveTag moveTag) {
		return switch (phase) {
			case 1 -> novaPhase.hasTag(moveTag);
			case 2 -> asterismPhase.hasTag(moveTag);
			case 3 -> constellationPhase.hasTag(moveTag);
			default -> false;
		};
	}

	/*------------------------------------------------------------------------------------------------------------------
	4.	Builder																											*/

	public static class Builder extends Move.Builder<Builder> {
		private final String starPartnerId;
		private final PokemonMove movePrototype;
		private final PokemonType moveType;
		private final MoveCategory moveCategory;
		private NovaPhase novaPhase;
		private AsterismPhase asterismPhase;
		private ConstellationPhase constellationPhase;

		public Builder(String starPartnerId, int moveId, String moveCode, PokemonMove movePrototype) {
			super("SNM_" + starPartnerId + movePrototype.getMoveId().substring(3) + String.format("%03d", moveId), moveCode);
			this.starPartnerId = StringUtils.upperSnakeCase(starPartnerId);
			this.movePrototype = movePrototype;
			this.moveType = movePrototype.getMoveType();
			this.moveCategory = movePrototype.getMoveCategory();
		}

		public Builder addNovaPhase(NovaPhase novaPhase) {
			if (novaPhase != null) {
				this.novaPhase = novaPhase;
			}
			return this;
		}

		public Builder addAsterismPhase(AsterismPhase asterismPhase) {
			if (asterismPhase != null) {
				this.asterismPhase = asterismPhase;
			}
			return this;
		}

		public Builder addConstellationPhase(ConstellationPhase constellationPhase) {
			if (constellationPhase != null) {
				this.constellationPhase = constellationPhase;
			}
			return this;
		}

		@Override
		public StarNexusMove build() {
			return new StarNexusMove(this);
		}
	}
}