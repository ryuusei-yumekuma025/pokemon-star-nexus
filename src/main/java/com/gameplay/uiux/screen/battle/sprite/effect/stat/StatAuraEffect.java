package com.gameplay.uiux.screen.battle.sprite.effect.stat;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ArchetypeEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Hào quang khi chỉ số đổi bậc, vẽ quanh sprite: quầng sáng bao thân, các dải aura bao quanh trôi chậm, vòng sóng dưới chân
//	và hạt nhỏ li ti. rise = 1: mọi thứ trôi lên (tăng); rise = -1: trôi xuống (giảm)
public class StatAuraEffect extends ArchetypeEffect {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	private static final long FLIGHT_MS = 100;
	private static final long IMPACT_MS = 1700;
	private static final int WISPS = 10;										//	Dải aura bao quanh
	private static final int MOTES = 22;									//	Hạt nhỏ
	private static final double MOTE_MIN = 0.9;								//	Bán kính hạt (theo scale)
	private static final double MOTE_MAX = 1.8;
	private static final double TILT_DEGREES = 35;							//	Độ nghiêng tối đa so với phương thẳng đứng: bên phải thân nghiêng ra phải, bên trái ra trái; tăng thì hướng lên, giảm thì hướng xuống
	private static final double MOTE_TRAVEL = 64;							//	Hạt đi được chừng này (theo scale) suốt thời gian hiệu ứng

	private final int rise;
	private final double size;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public StatAuraEffect(EffectPalette palette, int rise, double size) {
		super(palette);
		this.rise = rise >= 0 ? 1 : -1;
		this.size = size;
	}

	@Override
	protected long flightMs() {
		return FLIGHT_MS;
	}

	@Override
	protected long impactMs() {
		return IMPACT_MS;
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	Vẽ quanh người bị đổi chỉ số, bỏ qua mục tiêu
	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			return;
		}

		double s = scene.scale() * size;
		double p = Fx.clamp((elapsedMs - launch) / (double) (FLIGHT_MS + IMPACT_MS));
		double x = scene.origin().getX();
		double y = scene.origin().getY();
		double fade = Math.sin(Math.PI * Math.min(1, p * 1.05)) ;		//	Hiện dần, đầy ở giữa, tan dần

		paintHalo(g, x, y, s, p, fade);
		paintWisps(g, x, y, s, p, fade);
		paintRipples(g, x, y, s, p);
		paintMotes(g, x, y, s, p);
	}

	//	Quầng sáng bao cả thân: hai lớp, nhịp thở nhẹ
	private void paintHalo(Graphics2D g, double x, double y, double s, double p, double fade) {
		double breathe = 1 + 0.06 * Math.sin(p * 14);
		Fx.glow(g, x, y + 6 * s, 54 * s * breathe, palette.core(), palette.mid(), 0.38 * fade);
		Fx.glow(g, x, y + 6 * s, 34 * s * breathe, palette.core(), palette.bright(), 0.32 * fade);
	}

	//	Dải aura dọc mờ toả quanh thân: mỗi dải trôi chéo ra ngoài và lên trên (tăng) hoặc xuống dưới (giảm), phía nào thì nghiêng về phía đó
	private void paintWisps(Graphics2D g, double x, double y, double s, double p, double fade) {
		Random rnd = new Random(23);
		double tilt = Math.toRadians(TILT_DEGREES);
		for (int i = 0; i < WISPS; i++) {
			double angle = (i / (double) WISPS) * Math.PI * 2 + rnd.nextDouble() * 0.35;
			double side = Math.cos(angle);										//	-1: trái thân, 1: phải thân, 0: chính giữa (phía trước / sau)
			double radius = (20 + rnd.nextDouble() * 10) * s;
			double phase = rnd.nextDouble();
			double q = (p * 0.9 + phase) % 1.0;									//	Mỗi dải có chu kì riêng
			double dirX = Math.sin(tilt) * side;
			double dirY = -rise * Math.cos(tilt);
			double drift = (q - 0.5) * 44 * s;
			double wx = x + side * radius + dirX * drift;
			double wy = y + 8 * s + Math.sin(angle) * radius * 0.3 + dirY * drift;
			double a = fade * Math.sin(Math.PI * q) * 0.55;

			AffineTransform old = g.getTransform();
			g.translate(wx, wy);
			g.rotate(rise * Math.asin(dirX));									//	Trục dải nằm theo hướng trôi
			g.scale(0.32, 1.0);													//	Kéo dọc thành dải
			Fx.glow(g, 0, 0, 30 * s, palette.core(), palette.bright(), a);
			g.setTransform(old);
		}
	}

	//	Vòng sóng dưới chân, nở chậm, nối đuôi nhau
	private void paintRipples(Graphics2D g, double x, double y, double s, double p) {
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.25 - k * 0.22);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.ring(g, x, y + 24 * s, 16 * s + 34 * s * Fx.ease(q), 2.6 * s * (1 - q) + 0.7, palette.bright(), 0.75 * (1 - q), 0.35);
		}
	}

	//	Hạt nhỏ li ti toả từ thân ra ngoài, chéo lên (tăng) hoặc chéo xuống (giảm)
	private void paintMotes(Graphics2D g, double x, double y, double s, double p) {
		Random rnd = new Random(11);
		for (int i = 0; i < MOTES; i++) {
			double angle = rnd.nextDouble() * Math.PI * 2;
			double side = Math.cos(angle);
			double start = (8 + rnd.nextDouble() * 14) * s;						//	Xuất phát gần thân
			double phase = rnd.nextDouble() * 0.45;
			double r = (MOTE_MIN + rnd.nextDouble() * (MOTE_MAX - MOTE_MIN)) * s;
			double q = Fx.clamp((p - phase) / 0.55);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double dirX = Math.sin(Math.toRadians(TILT_DEGREES)) * side;
			double dirY = -rise * Math.cos(Math.toRadians(TILT_DEGREES));
			double travel = MOTE_TRAVEL * s * q;
			double px = x + side * start + dirX * travel;
			double py = y + 6 * s + Math.sin(angle) * start * 0.3 + dirY * travel;
			double a = Math.sin(Math.PI * q);
			Fx.glow(g, px, py, r * 2.2, palette.core(), palette.bright(), 0.7 * a);
			g.setColor(Fx.alpha(palette.core(), a));
			g.fill(new Ellipse2D.Double(px - r * 0.5, py - r * 0.5, r, r));
		}
	}
}