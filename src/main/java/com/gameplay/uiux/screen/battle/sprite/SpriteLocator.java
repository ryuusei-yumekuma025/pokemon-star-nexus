package com.gameplay.uiux.screen.battle.sprite;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.List;

public interface SpriteLocator {

	List<String> foldersOf(BattleUnit unit);
}
