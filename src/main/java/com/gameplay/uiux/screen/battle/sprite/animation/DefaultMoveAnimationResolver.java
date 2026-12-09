package com.gameplay.uiux.screen.battle.sprite.animation;

import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.uiux.screen.battle.sprite.UnitSprite;

import java.util.List;
import java.util.Map;

public class DefaultMoveAnimationResolver implements MoveAnimationResolver {

	private static final List<String> DEFAULT = List.of(UnitSprite.ATTACK);

	private final Map<String, List<String>> overrides;

	public DefaultMoveAnimationResolver(Map<String, List<String>> overrides) {
		this.overrides = Map.copyOf(overrides);
	}

	public DefaultMoveAnimationResolver() {
		this(Map.of());
	}

	@Override
	public List<String> animsOf(Move move) {
		return (move == null) ? List.of() : overrides.getOrDefault(String.valueOf(move.getMoveId()), DEFAULT);
	}
}
