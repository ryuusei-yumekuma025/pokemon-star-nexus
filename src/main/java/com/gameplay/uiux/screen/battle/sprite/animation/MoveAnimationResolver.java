package com.gameplay.uiux.screen.battle.sprite.animation;

import com.gameplay.data.masterdata.template.move.Move;

import java.util.List;

public interface MoveAnimationResolver {

	List<String> animsOf(Move move);
}
