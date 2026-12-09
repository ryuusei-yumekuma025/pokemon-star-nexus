package com.gameplay.uiux.screen.battle.sprite.effect;

import com.gameplay.data.masterdata.template.move.Move;

public interface MoveEffectResolver {

	MoveEffect effectOf(Move move);
}