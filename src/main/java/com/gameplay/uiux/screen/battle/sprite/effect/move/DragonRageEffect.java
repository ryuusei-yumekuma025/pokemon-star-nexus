package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #82
public class DragonRageEffect extends ImpactEffect {

	public DragonRageEffect() {
		super(EffectPalette.DRAGON, 550, 1100);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 24 * s, palette.core(), palette.mid(), 0.85);
		for (int i = 0; i < 6; i++) {
			double ang = f * 18 + i * Math.PI / 3;
			Fx.glow(g, pt.getX() + Math.cos(ang) * 12 * s, pt.getY() + Math.sin(ang) * 9 * s, 6 * s, palette.core(), palette.bright(), 0.85);
		}
		for (int k = 1; k <= 6; k++) {
			Point2D tr = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(Math.max(0, f - k * 0.035)));
			Fx.glow(g, tr.getX(), tr.getY(), (16 - k * 2) * s, palette.core(), palette.mid(), 0.6 - k * 0.08);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 2.5));
		Fx.glow(g, x, y, 80 * s * e, palette.core(), palette.mid(), 0.7 * a);
		double spin = p * 8;
		for (int arm = 0; arm < 3; arm++) {
			Path2D.Double fl = new Path2D.Double();
			for (int i = 0; i <= 22; i++) {
				double q = i / 22.0;
				double ang = spin + arm * Math.PI * 2 / 3 + q * 2.4;
				double r = (8 + 36 * q) * s * e;
				double px = x + Math.cos(ang) * r;
				double py = y + Math.sin(ang) * r * 0.8 - 18 * s * q;
				if (i == 0) {
					fl.moveTo(px, py);
				} else {
					fl.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (7 * s * (1 - p * 0.5)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.6 * a));
			g.draw(fl);
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(fl);
		}
		Fx.star(g, x, y, 34 * s * e, 8, palette.core(), palette.bright(), 0.8 * a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.14);
			Fx.ring(g, x, y + 8 * s, 12 * s + 64 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.45);
		}
	}

}
