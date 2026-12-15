package com.gameplay.battle.engine.event;

//	Bên nhận sự kiện từ BattleEventBus (effect, bộ cập nhật bộ đếm, log...). Effect cũng chỉ là một handler
@FunctionalInterface
public interface EventHandler {

	public void handle(EventContext context);
}
