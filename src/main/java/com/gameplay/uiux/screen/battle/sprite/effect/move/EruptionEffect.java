package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

//	Eruption (phun trào): pha nạp (lửa tụ về thành quả cầu nóng trước miệng) -> bắn: các cục dung nham phụt vọt lên cao rồi rơi xuống mục tiêu,
//	mỗi cục rơi trúng thì bắn toé tia lửa, vòng sóng nóng, để lại vũng dung nham sáng rồi nguội dần.
//	Dùng chung cho Pokémon move và Star Nexus move có cùng chiêu gốc (prototype) là Eruption. Vẽ theo thời gian, không giữ trạng thái
public class EruptionEffect implements MoveEffect {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long FLASH_MS = 180;									//	Loé sáng lúc bắn
	private static final long RISE_MS = 480;									//	Dung nham vọt lên tới đỉnh
	private static final long FALL_MS = 420;									//	Rồi rơi xuống mục tiêu
	private static final long STAGGER_MS = 75;									//	Các cục bắn lệch nhau
	private static final long SPLASH_MS = 520;
	private static final long POOL_MS = 900;									//	Vũng dung nham nguội dần sau cục rơi cuối
	private static final int BLOBS = 7;											//	Số cục dung nham mỗi mục tiêu
	private static final int EMBERS = 24;										//	Tàn lửa tụ về quả cầu lúc nạp
	private static final int SPARKS = 9;										//	Tia lửa toé ra mỗi lần rơi
	private static final double APEX = 120;										//	Độ cao đỉnh phun (scale 1), tính từ điểm cao hơn trong miệng / mục tiêu
	private static final double GOLDEN = 0.6180339887;
	private static final double SQUASH = 0.40;									//	Vòng sóng dẹt theo phối cảnh, như vòng aim

	private static final Color CORE = new Color(255, 248, 200);
	private static final Color HOT = new Color(255, 190, 50);
	private static final Color MID = new Color(255, 110, 20);
	private static final Color EDGE = new Color(190, 40, 10);

	/*------------------------------------------------------------------------------------------------------------------
	.	Timing																											*/

	@Override
	public long impactAfterLaunchMs() {
		return RISE_MS + FALL_MS;
	}

	@Override
	public long totalMs(EffectScene scene) {
		return scene.launchMs() + RISE_MS + FALL_MS + (BLOBS - 1) * STAGGER_MS + POOL_MS;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	@Override
	public void paint(Graphics2D g, EffectScene scene, long elapsedMs) {
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, elapsedMs);
		} else if (elapsedMs < launch + FLASH_MS) {
			paintFlash(g, scene, elapsedMs - launch);
		}

		for (Point2D target : scene.targets()) {
			paintPool(g, scene, target, elapsedMs);
		}
		for (int t = 0; t < scene.targets().size(); t++) {
			for (int i = 0; i < BLOBS; i++) {
				paintBlob(g, scene, scene.targets().get(t), t * BLOBS + i, i, elapsedMs);
			}
		}

		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
	}

	//	Pha nạp: tàn lửa xoáy tụ vào, quả cầu nóng lớn dần và đập thình thịch
	private void paintCharge(Graphics2D g, EffectScene scene, long t) {
		double p = Math.min(1, t / (double) scene.launchMs());
		double s = scene.scale();
		double x = scene.origin().getX();
		double y = scene.origin().getY();

		for (int i = 0; i < EMBERS; i++) {
			double period = 380 + 260 * fract(i * GOLDEN * 3.1);
			double life = ((t / period) + fract(i * GOLDEN)) % 1.0;				//	0 = ở xa, 1 = đã vào quả cầu
			double angle = 2 * Math.PI * fract(i * GOLDEN * 5.3) + life * 2.2;		//	Xoáy dần khi vào
			double dist = s * (58 + 26 * fract(i * GOLDEN * 1.9)) * (1 - life);
			double alpha = Math.sin(Math.PI * life) * (0.35 + 0.65 * p);
			double size = s * (1.4 + 1.8 * fract(i * GOLDEN * 2.3));
			ember(g, x + Math.cos(angle) * dist, y + Math.sin(angle) * dist * 0.8, size, alpha);
		}

		double pulse = 1 + 0.08 * Math.sin(t / 42.0);
		double radius = s * (4 + 17 * p) * pulse;
		glow(g, x, y, radius * 2.6, new Color(255, 120, 20, (int) (130 * p + 20)));
		blob(g, x, y, radius, 1.0);
	}

	//	Loé sáng ở miệng lúc bắn
	private void paintFlash(Graphics2D g, EffectScene scene, long t) {
		double k = 1 - t / (double) FLASH_MS;
		double r = scene.scale() * (30 + 26 * (1 - k));
		glow(g, scene.origin().getX(), scene.origin().getY(), r, new Color(255, 235, 170, (int) (230 * k)));
	}

	//	Vũng dung nham sáng dưới mục tiêu: hiện ngay khi cục đầu rơi, nguội dần
	private void paintPool(Graphics2D g, EffectScene scene, Point2D target, long t) {
		long first = scene.launchMs() + RISE_MS + FALL_MS;
		long span = (BLOBS - 1) * STAGGER_MS + POOL_MS;
		if (t < first || t >= first + span) {
			return;
		}
		double k = (t - first) / (double) span;
		double fadeIn = Math.min(1, (t - first) / 140.0);
		double alpha = fadeIn * (1 - k * k) * (0.85 + 0.15 * Math.sin(t / 70.0));
		double r = scene.scale() * 40 * (0.8 + 0.2 * fadeIn);
		double x = target.getX();
		double y = target.getY() + scene.scale() * 18;							//	Dưới chân mục tiêu một chút
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new float[]{0f, 0.45f, 1f},
				new Color[]{new Color(255, 215, 110, (int) (200 * alpha)), new Color(255, 110, 20, (int) (150 * alpha)), new Color(190, 40, 10, 0)}));
		g.fill(new Ellipse2D.Double(x - r, y - r * SQUASH * 1.1, r * 2, r * SQUASH * 2.2));
	}

	//	Một cục dung nham: vọt lên đỉnh rồi rơi xuống, kèm đuôi lửa; chạm đất thì toé
	private void paintBlob(Graphics2D g, EffectScene scene, Point2D target, int id, int index, long t) {
		double s = scene.scale();
		long start = scene.launchMs() + index * STAGGER_MS;
		long land = start + RISE_MS + FALL_MS;
		if (t < start) {
			return;
		}

		double jitterX = (fract(id * GOLDEN * 4.7) - 0.5) * 2 * 26 * s;			//	Rơi rải quanh mục tiêu
		double jitterY = (fract(id * GOLDEN * 7.3) - 0.5) * 2 * 9 * s;
		Point2D landing = new Point2D.Double(target.getX() + jitterX, target.getY() + jitterY + 8 * s);
		double radius = s * (5 + 3.5 * fract(id * GOLDEN * 2.1));

		if (t < land) {
			for (int tail = 4; tail >= 0; tail--) {								//	Đuôi: các vị trí cách nhau 28ms, nhỏ và mờ dần về phía sau
				Point2D p = blobAt(scene, landing, index, t - tail * 28L, id);
				if (p != null) {
					double k = 1 - tail / 5.0;
					blob(g, p.getX(), p.getY(), radius * (0.5 + 0.5 * k), k * k);
				}
			}
		} else if (t < land + SPLASH_MS) {
			paintSplash(g, landing, s, id, t - land);
		}
	}

	//	Vị trí cục dung nham ở thời điểm t (từ lúc bắt đầu), null nếu chưa bắn / đã rơi
	private Point2D blobAt(EffectScene scene, Point2D landing, int index, long t, int id) {
		double s = scene.scale();
		long start = scene.launchMs() + index * STAGGER_MS;
		long rise = t - start;
		if (rise < 0 || rise >= RISE_MS + FALL_MS) {
			return null;
		}

		Point2D origin = scene.origin();
		double apexY = Math.min(origin.getY(), landing.getY()) - s * (APEX + 22 * fract(id * GOLDEN * 3.3));
		double apexX = origin.getX() + (landing.getX() - origin.getX()) * 0.5 + (fract(id * GOLDEN * 6.1) - 0.5) * 30 * s;

		if (rise < RISE_MS) {													//	Vọt lên: nhanh rồi chậm dần về đỉnh
			double u = rise / (double) RISE_MS;
			double e = 1 - (1 - u) * (1 - u);
			return new Point2D.Double(origin.getX() + (apexX - origin.getX()) * e, origin.getY() + (apexY - origin.getY()) * e);
		}

		double u = (rise - RISE_MS) / (double) FALL_MS;							//	Rơi xuống: chậm rồi nhanh dần
		double e = u * u;
		return new Point2D.Double(apexX + (landing.getX() - apexX) * u, apexY + (landing.getY() - apexY) * e);
	}

	//	Chạm đất: vòng sóng nóng dẹt lan ra, tia lửa toé lên rồi rơi lại
	private void paintSplash(Graphics2D g, Point2D at, double s, int id, long dt) {
		double k = dt / (double) SPLASH_MS;
		double e = 1 - (1 - k) * (1 - k);
		double ring = s * (6 + 30 * e);
		Stroke old = g.getStroke();
		g.setStroke(new BasicStroke((float) Math.max(0.5, 3.2 * s * (1 - k))));
		g.setColor(new Color(255, 170, 60, (int) (220 * (1 - k))));
		g.draw(new Ellipse2D.Double(at.getX() - ring, at.getY() - ring * SQUASH, ring * 2, ring * 2 * SQUASH));
		g.setStroke(old);
		glow(g, at.getX(), at.getY(), s * 22 * (1 - 0.5 * k), new Color(255, 200, 100, (int) (150 * (1 - k))));

		double seconds = dt / 1000.0;
		for (int i = 0; i < SPARKS; i++) {
			double angle = Math.PI * (1.08 + 0.84 * fract((id * SPARKS + i) * GOLDEN * 2.7));	//	Toé lên phía trên
			double speed = s * (95 + 85 * fract((id * SPARKS + i) * GOLDEN * 3.9));
			double x = at.getX() + Math.cos(angle) * speed * seconds * 0.8;
			double y = at.getY() + Math.sin(angle) * speed * seconds + s * 190 * seconds * seconds;
			ember(g, x, y, s * (1.2 + 1.4 * fract((id * SPARKS + i) * GOLDEN)), 1 - k);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Helpers																											*/

	//	Cục dung nham: lõi trắng vàng, ngoài cam rồi đỏ sẫm
	private static void blob(Graphics2D g, double x, double y, double r, double alpha) {
		if (r <= 0.4 || alpha <= 0.01) {
			return;
		}
		glow(g, x, y, r * 2.2, new Color(255, 120, 20, (int) (90 * alpha)));
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x - r * 0.15, y - r * 0.15), (float) r, new float[]{0f, 0.35f, 0.75f, 1f},
				new Color[]{alpha(CORE, alpha), alpha(HOT, alpha), alpha(MID, alpha), alpha(EDGE, alpha * 0.85)}));
		g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
	}

	private static void ember(Graphics2D g, double x, double y, double size, double alpha) {
		if (alpha <= 0.02) {
			return;
		}
		glow(g, x, y, size * 3, new Color(255, 130, 30, (int) (110 * Math.min(1, alpha))));
		g.setColor(alpha(CORE, Math.min(1, alpha)));
		g.fill(new Ellipse2D.Double(x - size / 2, y - size / 2, size, size));
	}

	private static void glow(Graphics2D g, double x, double y, double r, Color color) {
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) Math.max(1, r), new float[]{0f, 1f},
				new Color[]{color, new Color(color.getRed(), color.getGreen(), color.getBlue(), 0)}));
		g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
	}

	private static Color alpha(Color c, double a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.max(0, Math.min(255, 255 * a)));
	}

	private static double fract(double v) {
		return v - Math.floor(v);
	}
}