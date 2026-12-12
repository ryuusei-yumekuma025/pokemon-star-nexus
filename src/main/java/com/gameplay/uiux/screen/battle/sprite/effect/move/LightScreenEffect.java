package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Light Screen: tụ lực ở người dùng rồi dựng nhiều lớp tường kính phủ cả phe mình; tấm chắn ánh sáng hình chữ nhật giống kính trắng lát lục giác mảnh dựng lên trước người dùng, có vệt sáng quét ngang và hạt lấp lánh; giữ một lúc rồi mờ dần
public class LightScreenEffect extends ImpactEffect {

	private static final long HOLD_MS = 1300;
	private static final int LAYERS = 3;												//	Số lớp tường
	private static final long LAYER_DELAY_MS = 140;									//	Lớp trong dựng trễ hơn lớp ngoài
	private static final double LAYER_SHRINK = 0.16;									//	Mỗi lớp trong nhỏ đi bấy nhiêu so với lớp ngoài
	private static final double CELL = 13;										//	Cạnh ô lục giác (scale 1)

	public LightScreenEffect() {
		super(EffectPalette.GOLD, 200, HOLD_MS);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		double s = scene.scale();
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();
		Fx.glow(g, ox, oy, 18 * s * (0.4 + 0.6 * p), Color.WHITE, new Color(225, 240, 255), 0.3 + 0.5 * p);
		Fx.ring(g, ox, oy, 46 * s * (1 - p) + 6 * s, 2 * s, Color.WHITE, 0.8 * p, 0.45);			//	Vòng sáng thu dần vào người dùng
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	//	Chắn bên mình: pha nạp ở người dùng, rồi dựng nhiều lớp tường phủ cả phe
	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		double s = scene.scale();
		long t = elapsedMs - launch;
		double p = Fx.clamp(t / (double) (flightMs() + HOLD_MS));
		double fade = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
		double minX = scene.origin().getX();
		double maxX = minX;
		double sumY = scene.origin().getY();
		for (Point2D ally : scene.targets()) {											//	Targets = cả phe được che chắn
			minX = Math.min(minX, ally.getX());
			maxX = Math.max(maxX, ally.getX());
			sumY += ally.getY();
		}
		double cx = (minX + maxX) / 2;
		double cy = sumY / (scene.targets().size() + 1) - 4 * s;
		double fullW = Math.max(128 * s, maxX - minX + 90 * s);							//	Phủ hết hàng đồng đội, chừa mép hai bên
		for (int layer = 0; layer < LAYERS; layer++) {									//	Nhìn chính diện: các lớp đồng tâm, lớp trong nhỏ hơn và dựng trễ hơn
			double shrink = 1 - LAYER_SHRINK * layer;
			paintLayer(g, s, t - layer * LAYER_DELAY_MS, fade * (1 - 0.12 * layer), cx, cy, fullW * shrink, shrink, layer);
		}
	}

	//	Một lớp tường (nhìn thẳng): mỗi lớp trong nhỏ hơn lớp ngoài, dựng trễ hơn và mờ hơn một chút
	private void paintLayer(Graphics2D g, double s, long t, double fade, double cx, double cy, double fullW, double shrink, int layer) {
		if (t <= 0) {
			return;
		}

		double rise = Fx.ease(Math.min(1, t / 320.0));
		double w = fullW * Fx.ease(Math.min(1, t / 360.0));								//	Mở ngang trước, rồi dựng cao lên
		double h = 96 * s * shrink * rise;
		RoundRectangle2D screen = new RoundRectangle2D.Double(cx - w / 2, cy - h / 2, w, h, 10 * s, 10 * s);

		Color white = new Color(255, 255, 255);
		Color ice = new Color(225, 240, 255);

		Fx.glow(g, cx, cy + h / 2, w * 0.55, white, ice, 0.35 * fade * rise);							//	Chân tấm chắn sáng lên mặt đất

		//	Thân kính: nền trắng trong suốt, sáng chéo từ góc trên-trái
		g.setPaint(new LinearGradientPaint(new Point2D.Double(cx - w / 2, cy - h / 2), new Point2D.Double(cx + w / 2, cy + h / 2),
				new float[]{0f, 0.45f, 0.5f, 1f},
				new Color[]{Fx.alpha(white, 0.55 * fade), Fx.alpha(ice, 0.18 * fade), Fx.alpha(white, 0.10 * fade), Fx.alpha(ice, 0.30 * fade)}));
		g.fill(screen);

		Shape oldClip = g.getClip();
		g.clip(screen);

		//	Lưới lục giác mảnh, mờ như hoa văn khắc trên kính
		double sweep = ((t % 1000) / 1000.0) * 2.6 - 0.8;
		double hex = CELL * s;
		double cellH = hex * Math.sqrt(3);
		g.setStroke(new BasicStroke((float) Math.max(0.8, 0.9 * s)));
		for (int row = -6; row <= 6; row++) {
			for (int col = -8; col <= 8; col++) {
				double hx = cx + col * hex * 1.5;
				double hy = cy + row * cellH + ((col & 1) == 0 ? 0 : cellH / 2);
				double rel = (hx - (cx - w / 2)) / Math.max(1, w);
				double glint = Math.max(0, 1 - Math.abs(rel - sweep) * 5);
				Path2D.Double cell = new Path2D.Double();
				for (int i = 0; i < 6; i++) {
					double ang = Math.PI / 3 * i;
					double px = hx + Math.cos(ang) * hex * 0.92;
					double py = hy + Math.sin(ang) * hex * 0.92;
					if (i == 0) {
						cell.moveTo(px, py);
					} else {
						cell.lineTo(px, py);
					}
				}
				cell.closePath();
				g.setColor(Fx.alpha(white, (0.12 + 0.45 * glint) * fade));
				g.draw(cell);
			}
		}

		//	Vệt phản chiếu chéo đặc trưng của kính (hai dải sáng song song, quét chậm)
		double slant = h * 0.6;
		double sx = cx - w / 2 - slant + (sweep + 0.8) / 2.6 * (w + slant * 2);
		double[][] bands = {{0, 16 * s, 0.50}, {26 * s, 7 * s, 0.35}};
		for (double[] b : bands) {
			Path2D.Double band = new Path2D.Double();
			band.moveTo(sx + b[0], cy + h / 2);
			band.lineTo(sx + b[0] + b[1], cy + h / 2);
			band.lineTo(sx + b[0] + b[1] + slant, cy - h / 2);
			band.lineTo(sx + b[0] + slant, cy - h / 2);
			band.closePath();
			g.setPaint(new LinearGradientPaint(new Point2D.Double(sx + b[0], 0), new Point2D.Double(sx + b[0] + b[1] + slant, 0),
					new float[]{0f, 0.5f, 1f},
					new Color[]{Fx.alpha(white, 0), Fx.alpha(white, b[2] * fade), Fx.alpha(white, 0)}));
			g.fill(band);
		}

		//	Quầng sáng dọc mép trên như ánh sáng bắt vào cạnh kính
		g.setPaint(new LinearGradientPaint(new Point2D.Double(cx, cy - h / 2), new Point2D.Double(cx, cy - h / 2 + 18 * s),
				new float[]{0f, 1f}, new Color[]{Fx.alpha(white, 0.55 * fade), Fx.alpha(white, 0)}));
		g.fill(new Rectangle2D.Double(cx - w / 2, cy - h / 2, w, 18 * s));
		g.setClip(oldClip);

		//	Viền kính: mép ngoài trắng sáng + mép trong mảnh tạo cảm giác dày
		g.setStroke(new BasicStroke((float) (3.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(ice, 0.75 * fade));
		g.draw(screen);
		g.setStroke(new BasicStroke((float) (1.6 * s)));
		g.setColor(Fx.alpha(white, fade));
		g.draw(screen);
		if (w > 8 * s && h > 8 * s) {
			g.setStroke(new BasicStroke((float) Math.max(0.8, 0.9 * s)));
			g.setColor(Fx.alpha(white, 0.5 * fade));
			g.draw(new RoundRectangle2D.Double(cx - w / 2 + 4 * s, cy - h / 2 + 4 * s, w - 8 * s, h - 8 * s, 7 * s, 7 * s));
		}

		Random rnd = new Random(113 + layer);
		for (int i = 0; i < 10; i++) {
			double px = cx + (rnd.nextDouble() - 0.5) * w * 0.9;
			double py = cy + (rnd.nextDouble() - 0.5) * h * 0.9;
			double tw = 0.5 + 0.5 * Math.sin(t * 0.008 + i * 1.7);
			Fx.star(g, px, py, 4.5 * s * tw, 4, white, ice, 0.95 * fade * rise);
		}
	}
}