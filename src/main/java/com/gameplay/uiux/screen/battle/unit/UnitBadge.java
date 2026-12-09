package com.gameplay.uiux.screen.battle.unit;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.turn.action.target.LineLayout;
import com.gameplay.data.masterdata.content.EnemyProfile;
import com.gameplay.data.masterdata.template.unit.type.enemy.EnemyRank;

import java.awt.*;

//	Quyết định kiểu hiển thị theo loại kẻ địch (EnemyRank): có thanh phase không, màu viền. Thêm kiểu cho hạng khác chỉ sửa ở đây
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

	//	Hạng của unit nếu là kẻ địch từ stage (EnemyProfile); bên mình hoặc profile khác thì null
	public static EnemyRank rankOf(BattleUnit unit) {
		return (unit.getUnitProfile() instanceof EnemyProfile enemy) ? enemy.getStarUnit().getEnemyRank() : null;
	}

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