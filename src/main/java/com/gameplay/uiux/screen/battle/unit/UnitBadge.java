package com.gameplay.uiux.screen.battle.unit;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.turn.action.target.LineLayout;

import java.awt.*;

public final class UnitBadge {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final Color BORDER_ALLY = new Color(120, 200, 255);
	private static final Color BORDER_OPPONENT = new Color(255, 140, 120);
	private static final Color BORDER_BOSS = new Color(255, 205, 80);

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	private UnitBadge() {}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rules																											*/

	public static boolean isBoss(BattleUnit unit) {
		return LineLayout.isCentered(unit);						//	Cùng ngưỡng với vị trí giữa hàng của engine
	}

	//	Boss có thanh HP riêng (BossBar), panel của nó không vẽ thanh HP nữa
	public static boolean hasOwnHpBar(BattleUnit unit) {
		return isBoss(unit);
	}

	//	Thanh phase chỉ cho boss có từ 2 phase trở lên
	public static boolean showsPhaseBar(BattleUnit unit) {
		return isBoss(unit) && unit.getUnitProfile().getStarUnit().getAllPhases().size() > 1;
	}

	public static Color borderColor(BattleUnit unit) {
		if (unit.isAlly()) {
			return BORDER_ALLY;
		}
		return isBoss(unit) ? BORDER_BOSS : BORDER_OPPONENT;
	}
}