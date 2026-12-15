package com.gameplay.battle.engine.event.effect;

import com.gameplay.data.masterdata.template.move.Move;

import java.util.List;

//	Thứ chứa effect: chiêu, talent của star partner (trong mode), item, trainer... Mỗi nguồn chứa NHIỀU effect, chỉ ghi id (xem EffectLibrary).
//	Class của game implements interface này; engine không cần biết nguồn là gì.
public interface EffectSource {

	//	Khoá duy nhất của nguồn, vd. "MOVE:000221", "TALENT:<id>". Dùng để gỡ đúng effect của nguồn này
	public String effectSourceKey();

	//	Id các effect nguồn chứa, theo thứ tự chạy. Rỗng nếu không có
	public List<String> effectIds();

	//	Effect của nguồn này có hiệu lực khi đang dùng chiêu nào? Mặc định luôn có (talent, item: nội tại).
	//	Chiêu ghi đè: chỉ hiệu lực khi chiêu đang dùng chính là nó -> effect của chiêu không kích khi dùng chiêu khác
	public default boolean appliesTo(Move activeMove) {
		return true;
	}

	//	Như trên, thêm bậc thành thạo đang chọn (0 = không rõ). Nguồn gắn với một bậc cụ thể ghi đè hàm này.
	//	Mặc định bỏ qua bậc và dùng appliesTo(activeMove)
	public default boolean appliesTo(Move activeMove, int activeRank) {
		return appliesTo(activeMove);
	}
}
