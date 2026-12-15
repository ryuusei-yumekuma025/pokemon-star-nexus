package com.gameplay.battle.engine.event.effect.action;

//	Việc effect làm khi kích hoạt (giảm sát thương, đổi chỉ số, hồi máu...). Mỗi loại là một class riêng trong type/
@FunctionalInterface
public interface Action {

	public void run(ActionContext context);
}
