package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #108
public class SmokescreenEffect extends ImpactEffect {

	public SmokescreenEffect() {
		super(EffectPalette.SMOKE, 300, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(f * 1.2 - k * 0.1);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() - 6 * s * k, (9 + 3 * k) * s, palette.bright(), palette.mid(), 0.6);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Random rnd = new Random(108);
		for (int i = 0; i < 12; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double dist = (8 + rnd.nextDouble() * 34) * s * Fx.ease(Math.min(1, p * 1.8));
			double r = (16 + rnd.nextDouble() * 14) * s * (0.6 + 0.6 * p);
			double drift = 26 * s * p * (0.4 + rnd.nextDouble());
			Fx.glow(g, x + Math.cos(ang) * dist, y + Math.sin(ang) * dist * 0.6 - drift, r, palette.bright(), palette.mid(), 0.5 * a);
		}
		Fx.glow(g, x, y - 8 * s, 46 * s, palette.mid(), palette.mid(), 0.4 * a);
	}

}
