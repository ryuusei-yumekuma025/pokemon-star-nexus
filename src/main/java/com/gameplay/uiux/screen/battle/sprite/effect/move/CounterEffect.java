package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #68
public class CounterEffect extends ImpactEffect {

	public CounterEffect() {
		super(EffectPalette.FIGHTING, 150, 900);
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
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		Point2D o = scene.origin();
		double guard = Fx.clamp(p / 0.25);
		if (p < 0.45) {
			for (int i = 0; i < 3; i++) {
				double r = (54 - 34 * Fx.ease(guard)) * s - i * 6 * s;
				g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.bright(), 0.8 * (1 - i * 0.25) * (1 - Fx.clamp((p - 0.3) / 0.15))));
				g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, 120, 120, Arc2D.OPEN));
			}
		}
		double hit = Fx.clamp((p - 0.25) / 0.2);
		if (hit > 0) {
			Fx.star(g, x, y, 26 * s * (0.5 + hit), 8, palette.bright(), palette.mid(), 1 - Fx.clamp((p - 0.4) / 0.3));
		}
		double back = Fx.clamp((p - 0.4) / 0.4);
		if (back > 0 && back < 1) {
			Point2D pt = Fx.lerp(new Point2D.Double(x, y), o, Fx.ease(back));
			Fx.streak(g, pt.getX(), pt.getY(), pt.getX() + (x - o.getX()) * 0.12, pt.getY() + (y - o.getY()) * 0.12, 7 * s, palette, 0.95);
			Fx.glow(g, pt.getX(), pt.getY(), 18 * s, palette.core(), palette.mid(), 0.8);
		}
		double end = Fx.clamp((p - 0.78) / 0.22);
		if (end > 0) {
			Fx.star(g, o.getX(), o.getY(), 30 * s * (0.5 + end), 10, palette.bright(), palette.mid(), 1 - end);
			Fx.ring(g, o.getX(), o.getY(), 40 * s * end, 3 * s * (1 - end) + 1, palette.core(), 0.9 * (1 - end), 0.8);
		}
	}

}
