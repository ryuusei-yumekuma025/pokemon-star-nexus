package com.gameplay.uiux.screen.battle.sprite;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;

//	Trạng thái hoạt hình của một unit: Idle lặp; Attack / Hurt chạy một lần rồi về Idle; gục thì giữ khung Hurt cuối và mờ đi.
//	Thời gian tính theo tick 1/60 giây như AnimData. Không biết gì về trận: chỉ nhận lệnh play và vẽ
public final class UnitSprite {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final String IDLE = "Idle";
	public static final String ATTACK = "Attack";
	public static final String HURT = "Hurt";
	public static final String FAINT = "Faint";						//	Không có thì dùng Hurt
	public static final String SLEEP = "Sleep";						//	Anim lặp thay cho Idle khi đang ngủ; bộ sprite không có thì vẫn dùng Idle

	private static final double TICKS_PER_SECOND = 60.0;
	private static final double IDLE_REST_SECONDS = 0.3;				//	Đứng yên (khung đầu của Idle) bấy nhiêu giây giữa hai vòng Idle (0 = lặp liên tục)
	private static final double ACTION_SPEED = 0.55;					//	Hệ số tốc độ của anim hành động (Attack / Hurt / Faint...): nhỏ hơn 1 = chậm lại cho nhìn rõ
	private static final double ACTION_HOLD_TICKS = 12;					//	Giữ khung cuối của mỗi anim hành động thêm chút (tính theo tick hành động) trước khi sang anim kế
	private static final double NO_HIT_RATIO = 0.6;						//	Chiêu không có khung Hit: coi như trúng ở bấy nhiêu phần thời lượng
	private static final double LUNGE_RATIO = 0.7;						//	Lao tới bao nhiêu phần khoảng cách tới mục tiêu
	private static final float FAINTED_ALPHA = 0.5f;
	private static final double SHADOW_WIDTH = 0.85;						//	Bề ngang bóng so với bề ngang hình thật
	private static final double SHADOW_RATIO = 0.28;						//	Chiều cao bóng so với bề ngang
	private static final int SHADOW_ALPHA = 90;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final SpriteSet set;
	private final int direction;
	private final int restDx;											//	Mốc neo của khung đầu Idle so với tâm ô (cùng một độ lệch cho mọi khung / mọi anim)
	private final int restDy;
	private final int restHeadAbove;										//	Từ mốc neo lên tới đỉnh hình thật (khung đầu Idle, pixel gốc)
	private final int restFeetBelow;										//	Từ mốc neo xuống tới đáy hình thật
	private final int restShadowBelow;										//	Từ mốc neo xuống tâm bóng thật (khung đầu Idle, pixel gốc); không có ảnh Shadow thì lấy đáy hình
	private final int restWidth;											//	Bề ngang hình thật ở tư thế nghỉ (cỡ bóng dự phòng khi không có ảnh Shadow)

	private String current = IDLE;
	private long startNanos = System.nanoTime();
	private double lungeX;												//	Vector lao tới (pixel màn hình, chưa nhân tỉ lệ)
	private double lungeY;
	private boolean fainted;
	private boolean sleeping;
	private final Deque<String> queued = new ArrayDeque<>();				//	Các anim chờ chạy tiếp sau anim hiện tại
	private final IdentityHashMap<BufferedImage, Rectangle> opaqueCache = new IdentityHashMap<>();	//	Vùng có pixel thật của từng khung (bỏ viền trong suốt)
	private Point headPoint;												//	Giữa-đỉnh phần hình thật ở lần vẽ gần nhất (toạ độ màn hình)

	public UnitSprite(SpriteSet set, int direction) {
		this.set = set;
		this.direction = direction;

		SpriteSheet idle = set.sheet(IDLE);
		if (idle != null) {													//	Chỉ lấy mốc neo của MỘT khung (Idle khung đầu): mọi khung đều đặt theo tâm ô + độ lệch này
			SpriteSheet.Frame rest = idle.frame(direction, 0);
			this.restDx = rest.anchorX() - rest.image().getWidth() / 2;
			this.restDy = rest.anchorY() - rest.image().getHeight() / 2;
			Rectangle opaque = opaqueBounds(rest.image());
			this.restHeadAbove = rest.anchorY() - opaque.y;
			this.restFeetBelow = opaque.y + opaque.height - rest.anchorY();
			this.restWidth = opaque.width;
			SpriteSheet.ShadowMark mark = idle.shadowMark(direction, 0, set.shadowSize());
			this.restShadowBelow = mark == null ? this.restFeetBelow : mark.y() + mark.mask().getHeight() / 2 - rest.anchorY();
		} else {
			this.restDx = 0;
			this.restDy = 0;
			this.restHeadAbove = 0;
			this.restFeetBelow = 0;
			this.restWidth = 0;
			this.restShadowBelow = 0;
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Commands																										*/

	//	Chạy anim một lần rồi về Idle (anim không có trong bộ sprite thì bỏ qua)
	public synchronized void play(String anim) {
		play(anim, 0, 0);
	}

	//	Như trên; (dx, dy) là hướng và khoảng cách tới mục tiêu, anim có Rush / Hit sẽ lao tới rồi lùi lại
	public synchronized void play(String anim, double dx, double dy) {
		if (set.anim(anim) == null || set.sheet(anim) == null) {
			return;
		}
		queued.clear();
		this.current = anim;
		this.startNanos = System.nanoTime();
		this.lungeX = dx;
		this.lungeY = dy;
	}

	//	Chạy lần lượt nhiều anim (vd. Charge rồi Shoot) rồi về Idle; anim không có trong bộ sprite thì bỏ qua. (dx, dy) áp cho mọi anim có Hit
	public synchronized void playSequence(List<String> anims, double dx, double dy) {
		List<String> usable = anims.stream().filter(a -> set.anim(a) != null && set.sheet(a) != null).toList();
		if (usable.isEmpty()) {
			if (!anims.isEmpty() && set.anim(ATTACK) != null && set.sheet(ATTACK) != null) {
				System.out.println("[Sprite] không có anim " + anims + ", dùng Attack thay");				//	Bộ sprite thiếu anim của chiêu thì vẫn ra đòn bằng Attack, không đứng im
				play(ATTACK, dx, dy);
			}
			return;
		}

		play(usable.get(0), dx, dy);
		queued.addAll(usable.subList(1, usable.size()));
	}

	//	Đang ngủ: lặp anim Sleep thay cho Idle (bộ sprite không có Sleep thì giữ Idle); tỉnh dậy thì về Idle
	public synchronized void setSleeping(boolean sleeping) {
		if (sleeping == this.sleeping) {
			return;
		}
		this.sleeping = sleeping;
		if (isLooping(current)) {											//	Đang ở anim nền thì đổi ngay; đang tấn công / bị đánh thì để chạy hết rồi tự về anim nền
			this.current = base();
			this.startNanos = System.nanoTime();
		}
	}

	//	Anim nền lặp: Sleep khi ngủ (nếu có), còn lại Idle
	private String base() {
		return (sleeping && set.anim(SLEEP) != null && set.sheet(SLEEP) != null) ? SLEEP : IDLE;
	}

	private static boolean isLooping(String name) {
		return IDLE.equals(name) || SLEEP.equals(name);
	}

	//	Gục: chạy anim Faint một lần rồi giữ khung cuối (bộ sprite không có Faint thì dùng khung Hurt); hồi lại thì về Idle
	public synchronized void setFainted(boolean fainted) {
		if (fainted == this.fainted) {
			return;
		}
		this.fainted = fainted;
		this.queued.clear();
		this.current = base();
		this.startNanos = System.nanoTime();								//	Mốc bắt đầu anim gục
	}

	private String faintAnim() {
		return (set.anim(FAINT) != null && set.sheet(FAINT) != null) ? FAINT : HURT;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	(groundX, groundY) là chỗ đặt mốc neo của sprite; scale phóng to nguyên (pixel art)
	public synchronized void draw(Graphics2D g, int groundX, int groundY, int scale) {
		String name = fainted ? faintAnim() : current;
		SpriteAnimData.Anim anim = set.anim(name);
		SpriteSheet sheet = set.sheet(name);
		if (anim == null || sheet == null) {
			name = IDLE;
			anim = set.anim(IDLE);
			sheet = set.sheet(IDLE);
			if (anim == null || sheet == null) {
				return;
			}
		}

		double elapsed = (System.nanoTime() - startNanos) / 1_000_000_000.0;
		double ticks = elapsed * TICKS_PER_SECOND;							//	Tick thật (Idle / Sleep chạy tốc độ thường)
		double actionTicks = ticks * ACTION_SPEED;							//	Tick của hành động: chậm lại cho nhìn rõ
		int index;
		double lunge = 0;

		if (fainted) {
			index = frameAt(anim, actionTicks);								//	Quá thời lượng thì giữ khung cuối
		} else if (IDLE.equals(name)) {
			double rest = IDLE_REST_SECONDS * TICKS_PER_SECOND;				//	Đứng yên một lúc, rồi chạy Idle một vòng, lặp lại
			double t = ticks % (rest + Math.max(1, anim.totalTicks()));
			index = (t < rest) ? 0 : frameAt(anim, t - rest);
		} else if (isLooping(name)) {
			index = frameAt(anim, ticks % Math.max(1, anim.totalTicks()));	//	Sleep: lặp liên tục
		} else if (actionTicks >= anim.totalTicks() + ACTION_HOLD_TICKS) {
			current = queued.isEmpty() ? base() : queued.poll();			//	Hết anim: chạy anim kế trong hàng đợi, không còn thì về Idle
			startNanos = System.nanoTime();
			if (isLooping(current)) {
				lungeX = 0;
				lungeY = 0;
			}
			anim = set.anim(current);
			sheet = set.sheet(current);
			if (anim == null || sheet == null) {
				return;
			}
			index = 0;
			lunge = lungeAmount(anim, 0);
		} else {
			index = frameAt(anim, actionTicks);
			lunge = lungeAmount(anim, actionTicks);
		}

		SpriteSheet.Frame frame = sheet.frame(direction, index);
		int anchorX = frame.image().getWidth() / 2 + restDx;				//	Không dùng mốc neo riêng của từng khung: nó chạy theo thân nên chân bị nhấc lên khi hít thở
		int anchorY = frame.image().getHeight() / 2 + restDy;
		int x = groundX - anchorX * scale + (int) Math.round(lungeX * LUNGE_RATIO * lunge);
		int y = groundY - anchorY * scale + (int) Math.round(lungeY * LUNGE_RATIO * lunge);

		paintShadow(g, sheet.shadowMark(direction, index, set.shadowSize()), x, y, groundX + (int) Math.round(lungeX * LUNGE_RATIO * lunge), groundY + (int) Math.round(lungeY * LUNGE_RATIO * lunge), scale);

		Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		Composite oldComposite = g.getComposite();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		if (fainted) {
			g.setComposite(AlphaComposite.SrcOver.derive(FAINTED_ALPHA));
		}
		g.drawImage(frame.image(), x, y, frame.image().getWidth() * scale, frame.image().getHeight() * scale, null);
		Rectangle opaque = opaqueBounds(frame.image());
		this.headPoint = new Point(x + (opaque.x + opaque.width / 2) * scale, y + opaque.y * scale);
		g.setComposite(oldComposite);
		if (oldInterpolation != null) {
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterpolation);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Shadow																											*/

	//	Bóng dưới chân: hình bóng của chính khung đang vẽ trong ảnh Shadow (cỡ theo ShadowSize), đặt cùng gốc với ảnh khung (x, y) nên
	//	nhảy lên / lao tới thì bóng vẫn nằm đúng mặt đất. Bộ sprite không có ảnh Shadow thì vẽ bầu dục dự phòng quanh chân (footX, groundY)
	private void paintShadow(Graphics2D g, SpriteSheet.ShadowMark mark, int x, int y, int footX, int groundY, int scale) {
		Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		Composite oldComposite = g.getComposite();
		if (fainted) {
			g.setComposite(AlphaComposite.SrcOver.derive(0.5f));
		}

		if (mark != null) {
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			BufferedImage mask = mark.mask();
			g.drawImage(mask, x + mark.x() * scale, y + mark.y() * scale, mask.getWidth() * scale, mask.getHeight() * scale, null);
		} else if (restWidth > 0) {
			int width = Math.max(8, (int) (restWidth * scale * SHADOW_WIDTH));
			int height = Math.max(4, (int) (width * SHADOW_RATIO));
			int footY = groundY + restFeetBelow * scale;

			Object oldAntialias = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(new Color(0, 0, 0, SHADOW_ALPHA));
			g.fillOval(footX - width / 2, footY - height / 2, width, height);
			if (oldAntialias != null) {
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAntialias);
			}
		}

		g.setComposite(oldComposite);
		if (oldInterpolation != null) {
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterpolation);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Size																											*/

	//	Chiều cao thật của sprite ở tư thế nghỉ (pixel gốc), 0 nếu không có Idle
	public int restHeight() {
		return restHeadAbove + restFeetBelow;
	}

	//	Mốc neo cách đỉnh hình thật bấy nhiêu pixel gốc (để treo sprite dưới một khung)
	public int restHeadAbove() {
		return restHeadAbove;
	}

	//	Bề ngang thật của sprite ở tư thế nghỉ (pixel gốc), 0 nếu không có Idle
	public int restWidth() {
		return restWidth;
	}

	//	Mốc neo cách tâm bóng bấy nhiêu pixel gốc (để các sprite khác cỡ vẫn có bóng thẳng hàng)
	public int restShadowBelow() {
		return restShadowBelow;
	}

	//	Mốc neo cách đáy hình thật (chân) bấy nhiêu pixel gốc (để đặt sprite đứng trên một khung)
	public int restFeetBelow() {
		return restFeetBelow;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Head point																										*/

	//	Điểm giữa-đỉnh của phần hình thật ở lần vẽ gần nhất (để đặt hiệu ứng trên đầu); null nếu chưa vẽ lần nào
	public synchronized Point headPoint() {
		return headPoint == null ? null : new Point(headPoint);
	}

	//	Hình chữ nhật nhỏ nhất chứa mọi pixel không trong suốt của khung (tính một lần cho mỗi khung)
	private Rectangle opaqueBounds(BufferedImage image) {
		return opaqueCache.computeIfAbsent(image, img -> {
			int minX = img.getWidth();
			int minY = img.getHeight();
			int maxX = -1;
			int maxY = -1;
			for (int py = 0; py < img.getHeight(); py++) {
				for (int px = 0; px < img.getWidth(); px++) {
					if ((img.getRGB(px, py) >>> 24) > 16) {
						minX = Math.min(minX, px);
						minY = Math.min(minY, py);
						maxX = Math.max(maxX, px);
						maxY = Math.max(maxY, py);
					}
				}
			}
			return (maxX < 0) ? new Rectangle(0, 0, img.getWidth(), img.getHeight())
					: new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
		});
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Waiting																											*/

	//	Còn bao lâu (ms) tới khung chạm của chiêu đang chạy (kể cả các anim đang chờ); 0 nếu đang ở anim nền.
	//	Chiêu không có khung Hit thì lấy NO_HIT_RATIO của tổng thời lượng
	public synchronized long millisToHit() {
		if (isLooping(current)) {
			return 0;
		}

		double done = (System.nanoTime() - startNanos) / 1_000_000_000.0 * TICKS_PER_SECOND * ACTION_SPEED;
		double wait = 0;
		List<String> names = sequence();
		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i);
			SpriteAnimData.Anim anim = set.anim(name);
			if (anim == null) {
				continue;
			}
			if (anim.hitFrame() >= 0 && (i == names.size() - 1 || !hasHitAfter(names, i))) {			//	Chuỗi Charge -> Shoot: đòn bắn ra ở khung Hit của anim cuối, không phải của Charge
				return toMillis(wait + Math.max(0, anim.startTickOf(anim.hitFrame()) - done));
			}
			wait += Math.max(0, anim.totalTicks() + ACTION_HOLD_TICKS - done);
			done = 0;
		}
		return toMillis(wait * NO_HIT_RATIO);
	}

	//	Còn bao lâu (ms) cho anim đang chạy và mọi anim đang chờ; 0 nếu đang ở anim nền
	public synchronized long millisRemaining() {
		if (isLooping(current)) {
			return 0;
		}

		double done = (System.nanoTime() - startNanos) / 1_000_000_000.0 * TICKS_PER_SECOND * ACTION_SPEED;
		double wait = 0;
		for (String name : sequence()) {
			SpriteAnimData.Anim anim = set.anim(name);
			if (anim != null) {
				wait += Math.max(0, anim.totalTicks() + ACTION_HOLD_TICKS - done);
			}
			done = 0;
		}
		return toMillis(wait);
	}

	private boolean hasHitAfter(List<String> names, int index) {
		for (int i = index + 1; i < names.size(); i++) {
			SpriteAnimData.Anim anim = set.anim(names.get(i));
			if (anim != null && anim.hitFrame() >= 0) {
				return true;
			}
		}
		return false;
	}

	private List<String> sequence() {
		List<String> names = new ArrayList<>();
		names.add(current);
		names.addAll(queued);
		return names;
	}

	private static long toMillis(double actionTicks) {
		return Math.round(actionTicks / (TICKS_PER_SECOND * ACTION_SPEED) * 1000);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	private static int frameAt(SpriteAnimData.Anim anim, double ticks) {
		double acc = 0;
		for (int i = 0; i < anim.frameCount(); i++) {
			acc += anim.durations().get(i);
			if (ticks < acc) {
				return i;
			}
		}
		return anim.frameCount() - 1;
	}

	//	0 -> 1 từ khung Rush tới khung Hit, giữ 1 tới khung Return, rồi 1 -> 0 tới hết anim; anim không có Hit thì không lao
	private static double lungeAmount(SpriteAnimData.Anim anim, double ticks) {
		int hit = anim.hitFrame();
		if (hit < 0 || anim.rushFrame() < 0) {								//	Anim đứng tại chỗ (Charge, Shoot: có Hit nhưng không có Rush) thì không lao tới mục tiêu
			return 0;
		}

		int rush = (anim.rushFrame() >= 0) ? anim.rushFrame() : 0;
		int back = (anim.returnFrame() >= 0) ? anim.returnFrame() : hit;

		double rushStart = anim.startTickOf(rush);
		double hitStart = anim.startTickOf(hit);
		double backStart = anim.startTickOf(back);
		double end = anim.totalTicks();

		if (ticks < rushStart) {
			return 0;
		}
		if (ticks < hitStart) {
			return ease((ticks - rushStart) / Math.max(1, hitStart - rushStart));
		}
		if (ticks < backStart) {
			return 1;
		}
		return 1 - ease((ticks - backStart) / Math.max(1, end - backStart));
	}

	//	Trượt mượt: chậm lúc bắt đầu, nhanh ở giữa, chậm lúc tới nơi (0..1 -> 0..1)
	private static double ease(double t) {
		double c = Math.max(0, Math.min(1, t));
		return c * c * (3 - 2 * c);
	}
}