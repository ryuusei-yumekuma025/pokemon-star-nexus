package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #59
public class BlizzardEffect extends ImpactEffect {

	public BlizzardEffect() {
		super(EffectPalette.ICE, 420, 1400);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Random rnd = new Random(590);
		for (int i = 0; i < 20; i++) {
			double q = Fx.clamp(f * 1.3 - rnd.nextDouble() * 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			double py = pt.getY() + (rnd.nextDouble() - 0.5) * 50 * s * q;
			Fx.streak(g, pt.getX() - 12 * s, py, pt.getX(), py, 1.8 * s, palette, 0.7);
			Fx.star(g, pt.getX(), py, 2.6 * s, 6, Color.WHITE, palette.bright(), 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y, 70 * s, palette.bright(), palette.mid(), 0.35 * a);
		Random rnd = new Random(59);
		for (int i = 0; i < 34; i++) {
			double q = Fx.clamp((p * 1.2 - rnd.nextDouble() * 0.3));
			if (q <= 0 || q >= 1) {
				continue;
			}
			double ang = rnd.nextDouble() * Math.PI * 2 + p * 4;
			double d = (10 + rnd.nextDouble() * 52) * s;
			double bx = x + Math.cos(ang) * d + (1 - q) * 40 * s;
			double by = y + Math.sin(ang) * d * 0.6 - 40 * s + 70 * s * q;
			Fx.streak(g, bx, by, bx - 8 * s, by - 5 * s, 1.8 * s, palette, 0.7 * Math.sin(Math.PI * q));
			if (i % 3 == 0) {
				Fx.star(g, bx, by, 3.4 * s, 6, Color.WHITE, palette.bright(), 0.9 * Math.sin(Math.PI * q));
			}
		}
		for (int k = 0; k < 2; k++) {
			double r = (24 + k * 16) * s;
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.5 * a));
			g.draw(new Arc2D.Double(x - r, y - r * 0.6, r * 2, r * 1.2, p * 300 + k * 140, 120, Arc2D.OPEN));
		}
	}

}
