package com.gameplay.uiux.screen.battle.sprite;

import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.turn.action.target.LineLayout;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.screen.battle.BattleView;
import com.gameplay.uiux.screen.battle.sprite.animation.sleep.SleepBubbles;
import com.gameplay.uiux.screen.battle.sprite.onturn.TurnRing;
import com.gameplay.uiux.screen.battle.sprite.target.AimRing;
import com.gameplay.uiux.screen.battle.sprite.starnexus.NexusAura;

import java.awt.*;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

//	Sprite của các unit trên sân: đối thủ đứng dưới panel (quay mặt xuống), bên mình đứng trên panel (quay mặt lên), nên nằm trong khoảng trống giữa hai hàng.
//	onAttack / onHit gọi được từ luồng runner. Unit không có sprite thì bỏ qua (panel vẫn có icon)
public class BattleSprites {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final int DEFAULT_HEIGHT = 48;							//	Chiều cao hình thật giả định khi chưa biết sprite nào (khung 64 còn nhiều chỗ trống)
	private static final int MIN_SCALE = 1;
	private static final int MAX_SCALE = 3;								//	Tăng lên nếu muốn sprite to hơn trên cửa sổ lớn
	private static final double ROOM_SHARE = 0.8;							//	Mỗi sprite được dùng tối đa bấy nhiêu phần khoảng trống giữa hai hàng (lớn hơn 0.5 thì hai hàng có thể chồng nhẹ lên nhau)
	private static final int MARGIN = 8;
	private static final int AIM_MIN_RADIUS = 28;								//	Vòng aim nhỏ nhất (pixel màn hình)
	private static final double AIM_WIDTH = 0.85;								//	Bán kính vòng aim = bề ngang sprite * hệ số này
	private static final int SHADOW_HALF = 4;									//	Nửa chiều cao bóng (pixel gốc): tâm bóng của mọi sprite nằm cao hơn đường chân chừng này, bóng thẳng hàng, đáy bóng chạm đường chân
	private static final boolean ZOOM_BOSS = false;								//	Đường lui: true = phóng to Monarch+
	private static final int BOSS_ZOOM = 2;								//	Pokémon từ Monarch trở lên to gấp bấy nhiêu lần sprite thường (bị kẹp lại nếu không đủ chỗ giữa hai hàng)
	private static final int SLEEP_BUBBLE_DX = 4;							//	Dịch chữ zzz sang phải so với giữa đầu (đơn vị pixel gốc; âm = sang trái)
	private static final int SLEEP_BUBBLE_DY = 3;							//	Dịch chữ zzz xuống so với đỉnh đầu (đơn vị pixel gốc; âm = lên cao)

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private volatile Predicate<BattleUnit> nexusAura = unit -> false;				//	Unit đã chọn Star Nexus, đang chờ dùng: vòng bảy sắc + bụi sao dưới chân
	private final SpriteLocator locator;
	private final Predicate<BattleUnit> asleep;							//	Unit đang ngủ thì chạy anim Sleep và hiện chữ z
	private volatile List<Map.Entry<BattleUnit, Rectangle>> hits = List.of();		//	Vùng bấm (hình thật của sprite) của lần vẽ gần nhất, sprite vẽ sau nằm trên
	private final Map<BattleUnit, Cached> sprites = new IdentityHashMap<>();		//	sprite == null = unit không có sprite (khỏi tìm lại)

	//	Sprite đã dựng kèm danh sách thư mục dùng để dựng: danh sách đổi (đổi form, shiny...) thì dựng lại
	private record Cached(List<String> folders, UnitSprite sprite) {
	}

	public BattleSprites(SpriteLocator locator, Predicate<BattleUnit> asleep) {
		this.locator = locator;
		this.asleep = asleep;
	}

	public BattleSprites(SpriteLocator locator) {
		this(locator, unit -> false);
	}

	public BattleSprites() {
		this(new FormSpriteLocator());
	}

	//	Dùng bộ tìm sprite mặc định, chỉ thêm điều kiện "đang ngủ" (không làm constructor một tham số vì lambda sẽ mơ hồ với SpriteLocator)
	public static BattleSprites withSleepCheck(Predicate<BattleUnit> asleep) {
		return new BattleSprites(new FormSpriteLocator(), asleep);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Events																											*/

	//	attacker vừa ra đòn lên target: chạy lần lượt các anim của chiêu, anim có Hit thì lao tới mục tiêu (nếu khác chính nó)
	public void onAttack(BattleUnit attacker, BattleUnit target, BattleView view, List<String> anims) {
		UnitSprite sprite = spriteOf(attacker);
		if (sprite == null) {
			return;
		}

		Rectangle from = view.boundsOf(attacker);
		Rectangle to = (target == null || target == attacker) ? null : view.boundsOf(target);
		if (from == null || to == null) {
			sprite.playSequence(anims, 0, 0);
			return;
		}
		sprite.playSequence(anims, to.getCenterX() - from.getCenterX(), to.getCenterY() - from.getCenterY());
	}

	//	Còn bao lâu (ms) tới khung chạm của chiêu unit vừa ra (0 nếu không có anim đang chạy)
	public long millisToHit(BattleUnit unit) {
		UnitSprite sprite = spriteOf(unit);
		return sprite == null ? 0 : sprite.millisToHit();
	}

	//	Còn bao lâu (ms) cho các anim hành động của unit chạy xong
	public long millisRemaining(BattleUnit unit) {
		UnitSprite sprite = spriteOf(unit);
		return sprite == null ? 0 : sprite.millisRemaining();
	}

	public void onHit(BattleUnit unit) {
		UnitSprite sprite = spriteOf(unit);
		if (sprite != null) {
			sprite.play(UnitSprite.HURT);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	Unit có sprite nằm tại (x, y) của lần vẽ gần nhất (sprite vẽ sau, nằm trên, được xét trước); null nếu bấm ra ngoài
	public BattleUnit unitAt(int x, int y) {
		List<Map.Entry<BattleUnit, Rectangle>> current = hits;
		for (int i = current.size() - 1; i >= 0; i--) {
			if (current.get(i).getValue().contains(x, y)) {
				return current.get(i).getKey();
			}
		}
		return null;
	}

	//	Khung (hình thật của sprite, toạ độ màn hình) của unit ở lần vẽ gần nhất; null nếu chưa vẽ / không có sprite. Dùng để đặt hiệu ứng chiêu
	public Rectangle boundsOf(BattleUnit unit) {
		for (Map.Entry<BattleUnit, Rectangle> entry : hits) {
			if (entry.getKey() == unit) {
				return entry.getValue();
			}
		}
		return null;
	}

	public void setNexusAura(Predicate<BattleUnit> nexusAura) {
		this.nexusAura = (nexusAura == null) ? unit -> false : nexusAura;
	}

	public void paint(Graphics2D g, BattleField field, BattleView view) {
		Layout layout = layoutOf(field, view);
		List<Map.Entry<BattleUnit, Rectangle>> nextHits = new java.util.ArrayList<>();

		for (BattleUnit unit : field.getUnits()) {
			Rectangle bounds = view.boundsOf(unit);
			UnitSprite sprite = spriteOf(unit);
			if (bounds == null || sprite == null) {
				continue;
			}

			boolean sleeping = !unit.isFainted() && asleep.test(unit);
			sprite.setFainted(unit.isFainted());
			sprite.setSleeping(sleeping);

			int feetLine = bounds.y + bounds.height + MARGIN + layout.tallest() * layout.scale();	//	Đối thủ: mọi sprite đứng chung một đường chân dưới hàng khung
			int scale = zoomed(unit) ? layout.zoomScale(sprite.restHeight(), feetLine - bounds.y) : layout.scale();
			int x = bounds.x + bounds.width / 2;
			int y = unit.isAlly()
					? bounds.y - MARGIN - Math.max(SHADOW_HALF + sprite.restShadowBelow(), sprite.restFeetBelow()) * scale			//	Chân đứng ngay trên khung đồng đội
					: feetLine - Math.max(SHADOW_HALF + sprite.restShadowBelow(), sprite.restFeetBelow()) * scale;					//	Bóng thẳng hàng nhưng chân không bao giờ thấp hơn đường chân (không đè lên khung); sprite to hơn thì thân vươn lên trên
			if (view.isActiveUnit(unit)) {													//	Đến lượt unit này: vòng loading dưới chân, nằm dưới cả bóng
				int turnRadius = Math.max(AIM_MIN_RADIUS, (int) (sprite.restWidth() * scale * AIM_WIDTH));
				TurnRing.paint(g, x, y + sprite.restShadowBelow() * scale, turnRadius, System.nanoTime());
			}
			if (view.isTargetCandidate(unit)) {												//	Đang chọn mục tiêu: vòng aim dưới chân, nằm dưới cả bóng
				int ringRadius = Math.max(AIM_MIN_RADIUS, (int) (sprite.restWidth() * scale * AIM_WIDTH));
				AimRing.paint(g, x, y + sprite.restShadowBelow() * scale, ringRadius, view.isHighlighted(unit), System.nanoTime());
			}
			boolean nexusReady = nexusAura.test(unit);										//	Đã chọn Star Nexus: vòng năng lượng bảy sắc dưới chân, nằm dưới cả bóng
			int auraRadius = Math.max(AIM_MIN_RADIUS, (int) (sprite.restWidth() * scale * AIM_WIDTH));
			int auraHeight = sprite.restHeight() * scale;
			if (nexusReady) {																//	Vòng aura bay lên từ chân + bụi sao, nửa phía sau thân
				NexusAura.paintAura(g, x, y + sprite.restShadowBelow() * scale, auraRadius, auraHeight, System.nanoTime(), true);
				NexusAura.paintDust(g, x, y + sprite.restShadowBelow() * scale, auraRadius, auraHeight, System.nanoTime(), true);
			}
			sprite.draw(g, x, y, scale);
			if (nexusReady) {																//	Nửa phía trước sprite
				NexusAura.paintAura(g, x, y + sprite.restShadowBelow() * scale, auraRadius, auraHeight, System.nanoTime(), false);
				NexusAura.paintDust(g, x, y + sprite.restShadowBelow() * scale, auraRadius, auraHeight, System.nanoTime(), false);
			}
			int padding = 6;																//	Chừa thêm một chút quanh hình thật cho dễ bấm
			nextHits.add(Map.entry(unit, new Rectangle(
					x - sprite.restWidth() * scale / 2 - padding, y - sprite.restHeadAbove() * scale - padding,
					sprite.restWidth() * scale + 2 * padding, sprite.restHeight() * scale + 2 * padding)));
			Point head = sprite.headPoint();
			if (sleeping && head != null) {
				SleepBubbles.paint(g, head.x + SLEEP_BUBBLE_DX * scale, head.y + SLEEP_BUBBLE_DY * scale, scale);
			}
		}
		hits = nextHits;
	}

	//	Pokémon thuần (không phải đối tác, xét qua StarUnit.isStarPartner) từ Monarch trở lên thì được phóng to
	private static boolean zoomed(BattleUnit unit) {
		return ZOOM_BOSS && LineLayout.isCentered(unit) && !unit.getUnitProfile().getStarUnit().isStarPartner();
	}

	//	Tỉ lệ thường (tới MAX_SCALE) mà hai sprite đứng giữa hai hàng vẫn không đè nhau, và khoảng trống nguyên một sprite
	//	cho sprite phóng to. Sprite phóng to không tính vào "cao nhất" để không làm mọi sprite khác nhỏ đi
	private record Layout(int scale, int tallest) {
		//	Tỉ lệ cho sprite phóng to: gấp BOSS_ZOOM lần nhưng đầu không vượt quá available (pixel màn hình, từ đỉnh hàng khung tới đường chân), không nhỏ hơn tỉ lệ thường
		int zoomScale(int height, int available) {
			int fit = (int) (available * 0.95 / Math.max(1, height));
			return Math.max(scale, Math.min(scale * BOSS_ZOOM, fit));
		}
	}

	private Layout layoutOf(BattleField field, BattleView view) {
		int oppBottom = Integer.MIN_VALUE;
		int allyTop = Integer.MAX_VALUE;
		for (BattleUnit unit : field.getUnits()) {
			Rectangle bounds = view.boundsOf(unit);
			if (bounds == null) {
				continue;
			}
			if (unit.isAlly()) {
				allyTop = Math.min(allyTop, bounds.y);
			} else {
				oppBottom = Math.max(oppBottom, bounds.y + bounds.height);
			}
		}

		if (oppBottom == Integer.MIN_VALUE || allyTop == Integer.MAX_VALUE) {
			return new Layout(2, tallestSprite(field));
		}
		int room = (allyTop - oppBottom - 4 * MARGIN) / 2;
		int tallest = tallestSprite(field);
		int scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, (int) (room * ROOM_SHARE / tallest)));
		return new Layout(scale, tallest);
	}

	//	Chiều cao thật lớn nhất trong các sprite thường (pixel gốc); chưa có sprite nào thì lấy DEFAULT_HEIGHT
	private int tallestSprite(BattleField field) {
		int tallest = 0;
		for (BattleUnit unit : field.getUnits()) {
			UnitSprite sprite = zoomed(unit) ? null : spriteOf(unit);
			if (sprite != null) {
				tallest = Math.max(tallest, sprite.restHeight());
			}
		}
		return tallest > 0 ? tallest : DEFAULT_HEIGHT;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Lookup																											*/

	private synchronized UnitSprite spriteOf(BattleUnit unit) {
		List<String> folders = locator.foldersOf(unit);						//	Tính lại mỗi lần để bắt kịp đổi form giữa trận (chỉ ghép chuỗi, rẻ)
		Cached cached = sprites.get(unit);
		if (cached != null && cached.folders().equals(folders)) {
			return cached.sprite();
		}

		UnitSprite sprite = null;
		for (String folder : folders) {										//	Cái đầu tiên có bộ sprite dùng được
			SpriteSet set = SpriteLibrary.get(folder);
			if (set != null && set.sheet(UnitSprite.IDLE) != null) {
				sprite = new UnitSprite(set, unit.isAlly() ? SpriteSheet.UP : SpriteSheet.DOWN);
				break;
			}
		}
		if (sprite == null) {												//	Gợi ý khi không thấy sprite: in các thư mục đã thử (một lần cho mỗi lần đổi)
			System.out.println("[Sprite] không có sprite cho " + unit.getUnitProfile().getStarUnit().getStarUnitId()
					+ ", đã thử trong assets/: " + folders);
		}
		sprites.put(unit, new Cached(folders, sprite));
		return sprite;
	}
}