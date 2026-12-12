package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #141
public class LeechLifeEffect extends ImpactEffect {

	public LeechLifeEffect() {
		super(EffectPalette.BUG, 200, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 7 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double bite = Fx.ease(Math.min(1, p * 4));
		double a = 1 - Fx.clamp((p - 0.7) / 0.3);
		double gap = 22 * s * (1 - bite) + 2 * s;
		for (int side = -1; side <= 1; side += 2) {
			double cx = x + side * gap;
			g.setColor(Fx.alpha(palette.core(), 0.95 * a));
			g.fill(new Polygon(new int[]{(int) (cx - side * 10 * s), (int) (cx + side * 10 * s), (int) (cx - side * 10 * s)}, new int[]{(int) (y - 7 * s), (int) y, (int) (y + 7 * s)}, 3));
		}
		Random rnd = new Random(141);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp((p - 0.18 - rnd.nextDouble() * 0.3) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D from = new Point2D.Double(x + (rnd.nextDouble() - 0.5) * 20 * s, y + (rnd.nextDouble() - 0.5) * 20 * s);
			Point2D pt = Fx.arcPoint(from, o, Fx.ease(q), -0.25);
			Fx.glow(g, pt.getX(), pt.getY(), 7 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		Fx.glow(g, o.getX(), o.getY(), 24 * s, palette.core(), palette.mid(), 0.5 * Math.sin(Math.PI * Fx.clamp((p - 0.3) / 0.6)));
		Fx.ring(g, x, y, 22 * s * Fx.ease(p), 2.4 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.6);
	}

}
