package com.gameplay.data.masterdata.template.move.combat;

import com.gameplay.battle.engine.event.effect.EffectSource;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.List;

//	Effect riêng của MỘT bậc thành thạo của một chiêu: chỉ hiệu lực khi đang dùng đúng chiêu đó ở đúng bậc đó
public class MoveRankEffectSource implements EffectSource {

	private final String moveId;
	private final int rank;
	private final List<String> effectIds;

	public MoveRankEffectSource(Move move, int rank, List<String> effectIds) {
		this.moveId = move.getMoveId();
		this.rank = rank;
		this.effectIds = List.copyOf(effectIds);
	}

	@Override
	public String effectSourceKey() {
		return moveId + "@R" + rank;
	}

	@Override
	public List<String> effectIds() {
		return effectIds;
	}

	//	Không biết bậc (không có chiêu hay bậc = 0) thì effect của bậc không kích
	@Override
	public boolean appliesTo(Move activeMove) {
		return false;
	}

	@Override
	public boolean appliesTo(Move activeMove, int activeRank) {
		return activeMove != null && moveId.equals(activeMove.getMoveId()) && activeRank == rank;
	}
}
