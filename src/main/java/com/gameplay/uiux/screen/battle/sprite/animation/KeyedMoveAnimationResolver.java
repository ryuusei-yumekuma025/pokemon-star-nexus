package com.gameplay.uiux.screen.battle.sprite.animation;

import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveIds;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//	Khai anim sprite riêng cho từng chiêu theo id (chuẩn hoá, xem MoveIds), chiêu nào không khai thì hỏi resolver dự phòng.
//	Dùng khi cần ghi đè mà không muốn sửa DefaultMoveAnimationResolver (vd. "eruption" -> Charge rồi Shoot)
public class KeyedMoveAnimationResolver implements MoveAnimationResolver {

	private static final boolean FORCE_CHARGE_SHOOT = true;							//	TẠM THỜI để kiểm tra: mọi chiêu đều chạy Charge rồi Shoot (loại trừ lỗi nhận id chiêu). Tắt (false) khi đã chạy đúng

	private final Map<String, List<String>> anims = new HashMap<>();
	private final MoveAnimationResolver fallback;

	public KeyedMoveAnimationResolver(Map<String, List<String>> anims, MoveAnimationResolver fallback) {
		anims.forEach((id, list) -> this.anims.put(MoveIds.normalize(id), List.copyOf(list)));
		this.fallback = fallback;
	}

	@Override
	public List<String> animsOf(Move move) {
		List<String> own = (move == null) ? null : anims.get(MoveIds.of(move));
		if (own == null && FORCE_CHARGE_SHOOT && move != null) {
			return List.of("Charge", "Shoot");
		}
		return (own != null) ? own : fallback.animsOf(move);
	}
}