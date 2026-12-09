package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.TurnStep;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

import java.util.List;

//	Nhịp độ của lượt: BattleRunner gọi ở các mốc để giao diện làm chậm lại cho người chơi kịp xem (chạy trên luồng runner, được phép ngủ).
//	Không gắn pacer thì runner chạy hết tốc độ như cũ (chạy thử / test engine)
public interface TurnPacer {

	//	Lượt vừa chuyển sang step (START / STANDBY / PERFORM / END) và đã báo ra giao diện
	default void pause(BattleTurn turn, TurnStep step) {
	}

	//	Sắp thực hiện chiêu (engine chưa tính sát thương): giao diện chạy anim ra đòn + hiệu ứng và chờ tới lúc đòn chạm; hết hàm này engine mới trừ HP.
	//	Chiêu đã chọn / mục tiêu đã chốt ở turn.getSelectedCombatCommand() / turn.getSelectedTargets()
	default void beforeMove(BattleTurn turn) {
	}

	//	Sắp dùng tactic move của trainer (engine chưa thực hiện): giao diện hiện khung giới thiệu chiêu và chờ xong rồi engine mới thực hiện
	default void beforeTacticMove(BattleTurn turn, TacticMove move) {
	}

	//	Sắp dùng Star Nexus move (engine chưa tính sát thương): như beforeMove. targets rỗng = để engine tự chọn
	default void beforeStarNexus(BattleTurn turn, BattleUnit user, int phase, List<BattleUnit> targets) {
	}

	//	Chiêu vừa được thực hiện xong (kết quả đã báo ra giao diện): chờ anim ra đòn / số sát thương nổi chạy xong
	default void afterMove(BattleTurn turn) {
	}
}