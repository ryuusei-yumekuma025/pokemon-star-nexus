package com.gameplay.battle.engine.event.effect.condition;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.function.ToIntFunction;

//	Cách đọc chỉ số của unit, tách khỏi GameAccessors để GameAccessors cũ không đổi.
//	loweredStageTotal   tổng số bậc đang bị giảm, cộng mọi chỉ số (ATK -2, DEF -1 -> 3); chỉ số tăng không bù trừ
//	loweredStatCount    số chỉ số đang bị giảm (ATK -2, DEF -1 -> 2)
public record StatAccessors(ToIntFunction<BattleUnit> loweredStageTotal, ToIntFunction<BattleUnit> loweredStatCount) {
}
