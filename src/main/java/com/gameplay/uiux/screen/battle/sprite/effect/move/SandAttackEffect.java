package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #28
public class SandAttackEffect extends ImpactEffect {

	public SandAttackEffect() {
		super(EffectPalette.GROUND, 380, 600);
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
		Random rnd = new Random(281);
		for (int k = 0; k < 24; k++) {
			double delay = k / 24.0 * 0.5;
			double pk = (f - delay) / 0.5;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D base = Fx.lerp(o, target, pk);
			double spread = (rnd.nextDouble() - 0.5) * 36 * s * pk;
			double rise = -Math.sin(Math.PI * pk) * (10 + rnd.nextDouble() * 18) * s;
			g.setColor(Fx.alpha(palette.mid(), 0.9 * Math.sin(Math.PI * pk)));
			g.fill(new Ellipse2D.Double(base.getX() - 2 * s, base.getY() + spread + rise - 2 * s, 4 * s, 4 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Random rnd = new Random(280 + index);
		for (int k = 0; k < 7; k++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (14 + rnd.nextDouble() * 30) * s * Fx.ease(p);
			Fx.glow(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.7 - 6 * s * p, (12 + rnd.nextDouble() * 10) * s, palette.bright(), palette.mid(), 0.6 * (1 - p));
		}
		for (int k = 0; k < 18; k++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (10 + rnd.nextDouble() * 40) * s * Fx.ease(p);
			double gx = x + Math.cos(ang) * d;
			double gy = y + Math.sin(ang) * d * 0.7 + 28 * s * p * p;
			g.setColor(Fx.alpha(palette.mid(), 0.9 * (1 - p)));
			g.fill(new Ellipse2D.Double(gx - 1.5 * s, gy - 1.5 * s, 3 * s, 3 * s));
		}
	}

}
