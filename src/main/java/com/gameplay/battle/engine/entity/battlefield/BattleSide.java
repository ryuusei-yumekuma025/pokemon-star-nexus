package com.gameplay.battle.engine.entity.battlefield;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.unit.starnexus.StardustTuning;

import java.util.ArrayList;
import java.util.List;

public class BattleSide {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int MAX_ALLIED_UNITS = 3;
	public static final int MAX_OPPOSING_UNITS = 5;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final BattleField battleField;
	private final boolean isAlliedSide;
	private final int maxUnits;
	private final List<BattleUnit> units = new ArrayList<>();

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public BattleSide(BattleField battleField, boolean isAlliedSide) {
		this.battleField = battleField;
		this.isAlliedSide = isAlliedSide;
		this.maxUnits = isAlliedSide ? MAX_ALLIED_UNITS : MAX_OPPOSING_UNITS;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Getters																											*/

	public BattleField getBattleField() {
		return battleField;
	}

	public boolean isAlliedSide() {
		return isAlliedSide;
	}

	public int getMaxUnits() {
		return maxUnits;
	}

	public List<BattleUnit> getUnits() {
		return units;
	}

	public List<BattleUnit> getActiveUnits() {
		return units.stream().filter(u -> !u.isFainted()).toList();
	}

	public boolean onSide(BattleUnit battleUnit) {
		return units.contains(battleUnit);
	}

	public boolean isEmpty() {
		return units.isEmpty();
	}

	public boolean isDefeated() {
		return !isEmpty() && units.stream().allMatch(BattleUnit::isFainted);
	}

	public boolean isFull() {
		return units.size() >= maxUnits;
	}

	public boolean canEnter(BattleUnit battleUnit) {
		return battleUnit != null && battleUnit.isAlly() == isAlliedSide && !onSide(battleUnit) && !isFull();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Enter and Leave Side																							*/

	public boolean enterBattleSide(BattleUnit battleUnit) {
		if (!canEnter(battleUnit)) {
			return false;
		}

		units.add(battleUnit);
		return true;
	}

	public boolean leaveBattleSide(BattleUnit battleUnit) {
		return units.remove(battleUnit);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Stardust																										*/

	//	Một unit nạp thì cả bên được nạp; unit đang khoá nạp (isChargeLocked) chỉ nhận khi chính nó là người nạp
	public void addStardust(BattleUnit source, int amount) {
		for (BattleUnit battleUnit : units) {
			if (battleUnit == source || !battleUnit.getStardustTuning().isChargeLocked()) {
				battleUnit.getStardustTuning().addStardust(amount);
			}
		}
	}

	//	Một unit dùng thì cả bên bị trừ; unit đang khoá dùng (isUseLocked) không bị đồng đội trừ, và nếu chính nó dùng thì chỉ trừ mình nó
	public void consumeStardust(BattleUnit user, int phase) {
		StardustTuning own = user.getStardustTuning();
		own.consume(phase);
		if (own.isUseLocked()) {
			return;
		}

		for (BattleUnit battleUnit : units) {
			if (battleUnit != user && !battleUnit.getStardustTuning().isUseLocked()) {
				battleUnit.getStardustTuning().consume(phase);
			}
		}
	}
}