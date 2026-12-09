package com.gameplay.battle.engine.entity.turn.action.target;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.content.EnemyProfile;
import com.gameplay.data.masterdata.template.unit.type.enemy.EnemyRank;

import java.util.List;

public final class LineLayout {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	//	Từ hạng này trở lên luôn đứng giữa hàng; theo thứ tự khai báo của EnemyRank
	private static final EnemyRank CENTERED_FROM = EnemyRank.MONARCH;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	private LineLayout() {}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rules																											*/

	//	Unit có phải loại luôn đứng giữa hàng (và có thanh HP boss riêng) không
	public static boolean isCentered(BattleUnit unit) {
		return unit.getUnitProfile() instanceof EnemyProfile enemy
				&& enemy.getStarUnit().getEnemyRank().compareTo(CENTERED_FROM) >= 0;
	}

	//	Cột của từng unit trong line (cùng thứ tự với line)
	public static int[] columns(List<BattleUnit> line) {
		int count = line.size();
		int[] columns = new int[count];
		int centred = firstCentered(line);

		int slots = (centred >= 0 && count % 2 == 0) ? count + 1 : count;            //	Có boss thì phải có ô giữa (cột 0)
		int middle = (slots - 1) / 2;
		int slot = 0;

		for (int i = 0; i < count; i++) {
			if (i == centred) {
				columns[i] = 0;
				continue;
			}
			if (centred >= 0 && slot == middle) {                                    //	Bỏ ô giữa cho boss
				slot++;
			}
			columns[i] = slot * 2 - (slots - 1);
			slot++;
		}
		return columns;
	}

	//	Cột của unit trong line; null nếu unit không có trong line
	public static Integer columnOf(BattleUnit unit, List<BattleUnit> line) {
		int index = line.indexOf(unit);
		return index < 0 ? null : columns(line)[index];
	}

	private static int firstCentered(List<BattleUnit> line) {
		for (int i = 0; i < line.size(); i++) {
			if (isCentered(line.get(i))) {
				return i;
			}
		}
		return -1;
	}
}