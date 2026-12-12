package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #67
public class LowKickEffect extends ImpactEffect {

	public LowKickEffect() {
		super(EffectPalette.FIGHTING, 150, 720);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.28));
		double a = 1 - Fx.clamp((p - 0.45) / 0.55);
		double gy = y + 16 * s;
		double sweep = -60 + 120 * e;
		g.setStroke(new BasicStroke((float) (10 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.5 * a));
		g.draw(new Arc2D.Double(x - 44 * s, gy - 14 * s, 88 * s, 28 * s, 180 - sweep, -sweep + 60, Arc2D.OPEN));
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(new Arc2D.Double(x - 44 * s, gy - 14 * s, 88 * s, 28 * s, 180 - sweep, -sweep + 60, Arc2D.OPEN));
		if (p > 0.22) {
			double q = (p - 0.22) / 0.78;
			Fx.star(g, x, gy - 6 * s, 24 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 8, palette.bright(), palette.mid(), 1 - q);
			Random rnd = new Random(67);
			for (int i = 0; i < 6; i++) {
				double dx = (rnd.nextDouble() - 0.5) * 70 * s * q;
				Fx.glow(g, x + dx, gy - 10 * s * q * rnd.nextDouble(), (4 + rnd.nextDouble() * 4) * s, palette.bright(), palette.mid(), 0.45 * (1 - q));
			}
		}
	}

}
