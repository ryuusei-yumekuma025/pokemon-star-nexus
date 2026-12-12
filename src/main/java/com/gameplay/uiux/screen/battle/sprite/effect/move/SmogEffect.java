package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #123
public class SmogEffect extends ImpactEffect {

	public SmogEffect() {
		super(EffectPalette.SLUDGE, 300, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 4; k++) {
			double q = Math.max(0, f - k * 0.08);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 12 + k) * 5 * s, (9 + k * 2) * s, palette.bright(), palette.mid(), 0.6);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Random rnd = new Random(123);
		for (int i = 0; i < 10; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double dist = (6 + rnd.nextDouble() * 30) * s * Fx.ease(Math.min(1, p * 1.6));
			double r = (14 + rnd.nextDouble() * 12) * s;
			Fx.glow(g, x + Math.cos(ang) * dist, y + Math.sin(ang) * dist * 0.6 - 18 * s * p, r, palette.bright(), palette.mid(), 0.5 * a);
		}
		for (int i = 0; i < 7; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 56 * s;
			double by = y + 18 * s - 52 * s * q;
			double r = (3 + rnd.nextDouble() * 3) * s;
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.9 * Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
		}
	}

}
