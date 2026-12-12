package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #200
public class OutrageEffect extends ImpactEffect {

	public OutrageEffect() {
		super(EffectPalette.DRAGON, 250, 1400);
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
		Fx.glow(g, pt.getX(), pt.getY(), 24 * s, palette.mid(), EffectPalette.FIRE.mid(), 0.8);
		for (int i = 0; i < 6; i++) {
			double ang = f * 16 + i * Math.PI / 3;
			Fx.glow(g, pt.getX() + Math.cos(ang) * 14 * s, pt.getY() + Math.sin(ang) * 10 * s, 7 * s, palette.core(), i % 2 == 0 ? palette.bright() : EffectPalette.FIRE.bright(), 0.8);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, x, y, 76 * s * e, EffectPalette.FIRE.mid(), palette.mid(), 0.5 * a);
		double spin = p * 12;
		for (int arm = 0; arm < 4; arm++) {
			Path2D.Double fl = new Path2D.Double();
			for (int i = 0; i <= 22; i++) {
				double q = i / 22.0;
				double ang = spin + arm * Math.PI / 2 + q * 1.8;
				double r = (46 - 10 * q) * s * e;
				double px = x + Math.cos(ang) * r;
				double py = y + Math.sin(ang) * r * 0.8 - 26 * s * q * e;
				if (i == 0) {
					fl.moveTo(px, py);
				} else {
					fl.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(arm % 2 == 0 ? palette.mid() : EffectPalette.FIRE.mid(), 0.55 * a));
			g.draw(fl);
			g.setStroke(new BasicStroke((float) (2.2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(arm % 2 == 0 ? palette.bright() : EffectPalette.FIRE.bright(), 0.95 * a));
			g.draw(fl);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp((p - 0.1 - k * 0.2) / 0.2);
			if (q <= 0 || q >= 1.5) {
				continue;
			}
			double fa = 1 - Fx.clamp((q - 0.5) / 1.0);
			double ang = -0.7 + k * 0.7;
			double cx = x + Math.cos(ang * 2) * 10 * s;
			double dxx = Math.cos(ang) * 50 * s * Fx.ease(Math.min(1, q));
			double dyy = Math.sin(ang) * 50 * s * Fx.ease(Math.min(1, q));
			Fx.streak(g, cx - dxx * 0.5, y - dyy * 0.5, cx + dxx * 0.5, y + dyy * 0.5, 5 * s, palette, 0.9 * fa);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.2);
			Fx.ring(g, x, y + 8 * s, 14 * s + 74 * s * Fx.ease(q), 5 * s * (1 - q) + 1, k % 2 == 0 ? palette.bright() : EffectPalette.FIRE.bright(), 0.8 * (1 - q), 0.4);
		}
		Fx.sparks(g, x, y, 14, 200, Fx.clamp(p * 1.2), 56 * s, 28 * s, 2.6 * s, palette.bright());
	}

}
