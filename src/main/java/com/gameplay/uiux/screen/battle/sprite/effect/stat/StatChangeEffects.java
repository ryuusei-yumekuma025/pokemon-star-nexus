package com.gameplay.uiux.screen.battle.sprite.effect.stat;

import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;

import java.awt.Color;

//	Hiệu ứng hình khi chỉ số đổi bậc: hào quang quanh sprite.
//	Tăng: đỏ, hạt sáng bay lên. Giảm: xanh biển, hạt sáng rơi xuống. Đổi nhiều bậc thì hào quang lớn hơn một chút
public final class StatChangeEffects {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final EffectPalette RAISE = new EffectPalette(new Color(255, 232, 222), new Color(255, 105, 85), new Color(215, 40, 40));
	public static final EffectPalette LOWER = new EffectPalette(new Color(226, 240, 255), new Color(85, 155, 255), new Color(30, 80, 210));

	private static final double BASE_SIZE = 1.0;
	private static final double SIZE_PER_EXTRA_STAGE = 0.15;
	private static final int MAX_EXTRA_STAGES = 2;							//	Từ bậc thứ 4 trở đi không lớn thêm

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	private StatChangeEffects() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Factory																											*/

	//	stages > 0: tăng, < 0: giảm (số bậc tuyệt đối quyết định độ lớn)
	public static MoveEffect forStages(int stages) {
		int extra = Math.min(MAX_EXTRA_STAGES, Math.max(0, Math.abs(stages) - 1));
		double size = BASE_SIZE + SIZE_PER_EXTRA_STAGE * extra;
		return stages >= 0 ? new StatAuraEffect(RAISE, 1, size) : new StatAuraEffect(LOWER, -1, size);
	}
}