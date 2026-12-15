package com.gameplay.battle.engine.event.effect.action;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.EventContext;

//	Những gì action cần: sự kiện đang xét, chủ effect, bộ hệ số sát thương của hit này, và cổng làm việc với game
public record ActionContext(EventContext event, BattleUnit owner, HitModifiers modifiers, ActionGateway gateway) {
}
