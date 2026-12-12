package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #91
public class DigEffect extends ImpactEffect {

	public DigEffect() {
		super(EffectPalette.GROUND, 300, 1100);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D o2 = o;
		double bur = Fx.ease(Math.min(1, f * 1.4));
		double dgx = o2.getX();
		double dgy = o2.getY() + 20 * s;
		double shrink = 1 - bur;
		g.setColor(Fx.alpha(palette.mid(), 0.9));
		g.fill(new Ellipse2D.Double(dgx - 22 * s, dgy - 6 * s, 44 * s, 12 * s));
		Random rnd = new Random(910);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp(f * 1.4 - rnd.nextDouble() * 0.3);
			double h = 36 * s * 4 * q * (1 - q);
			g.setColor(Fx.alpha(palette.bright(), 0.9));
			g.fill(new Ellipse2D.Double(dgx + (rnd.nextDouble() - 0.5) * 36 * s - 2 * s, dgy - h - 2 * s, 4 * s, 4 * s));
		}
		double run = Fx.ease(f);
		Point2D tgt = new Point2D.Double(x, y + 20 * s);
		for (int k = 0; k < 6; k++) {
			Point2D mp = Fx.lerp(new Point2D.Double(dgx, dgy), tgt, Math.max(0, run - k * 0.06));
			g.setColor(Fx.alpha(palette.mid(), 0.75 - k * 0.1));
			g.fill(new Ellipse2D.Double(mp.getX() - (9 - k) * s, mp.getY() - (4 - k * 0.4) * s, (18 - 2 * k) * s, (8 - k * 0.8) * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.6) / 0.4);
		double gy = y + 18 * s;
		double burst = Fx.ease(Fx.clamp((p - 0.1) / 0.3));
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		g.fill(new Ellipse2D.Double(x - 26 * s * burst, gy - 8 * s * burst, 52 * s * burst, 16 * s * burst));
		double col = Fx.ease(Fx.clamp((p - 0.15) / 0.3)) * (1 - Fx.clamp((p - 0.5) / 0.4));
		if (col > 0.02) {
			g.setPaint(new GradientPaint(0, (float) gy, Fx.alpha(palette.mid(), 0.85 * a), 0, (float) (gy - 70 * s * col), Fx.alpha(palette.bright(), 0.2 * a)));
			g.fill(new RoundRectangle2D.Double(x - 14 * s, gy - 70 * s * col, 28 * s, 70 * s * col, 16 * s, 16 * s));
		}
		Random rnd = new Random(91);
		for (int i = 0; i < 16; i++) {
			double q = Fx.clamp((p - 0.15 - rnd.nextDouble() * 0.2) / 0.55);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double dx = (rnd.nextDouble() - 0.5) * 70 * s * q;
			double h = (30 + rnd.nextDouble() * 40) * s * 4 * q * (1 - q);
			double r = (2 + rnd.nextDouble() * 3.4) * s;
			g.setColor(Fx.alpha(i % 2 == 0 ? palette.mid() : palette.bright(), 0.95 * (1 - q * 0.4)));
			g.fill(new Ellipse2D.Double(x + dx - r, gy - h - r, r * 2, r * 2));
		}
		Fx.ring(g, x, gy, 14 * s + 54 * s * Fx.ease(p), 4 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.28);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - 0.1 - i * 0.04) / 0.6);
			Fx.glow(g, x + (i - 2.5) * 14 * s, gy - 8 * s - 16 * s * q, 12 * s, palette.bright(), palette.mid(), 0.3 * Math.sin(Math.PI * Math.min(1, q)));
		}
	}

}
