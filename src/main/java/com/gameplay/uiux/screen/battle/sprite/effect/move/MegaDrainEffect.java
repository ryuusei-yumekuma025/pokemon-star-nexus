package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #72
public class MegaDrainEffect extends ImpactEffect {

	public MegaDrainEffect() {
		super(EffectPalette.GRASS, 400, 1300);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double dx = o.getX() - x;
		double dy = o.getY() - y;
		double len = Math.max(1, Math.hypot(dx, dy));
		double reach = Fx.ease(Math.min(1, p * 2));
		for (int v = 0; v < 3; v++) {
			Path2D.Double vine = new Path2D.Double();
			for (int i = 0; i <= 24; i++) {
				double q = reach * i / 24.0;
				double off = Math.sin(q * 10 + v * 2 - p * 8) * (6 + v * 3) * s;
				double px = x + dx * q - dy / len * off;
				double py = y + dy * q + dx / len * off;
				if (i == 0) {
					vine.moveTo(px, py);
				} else {
					vine.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.draw(vine);
			g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(vine);
		}
		Random rnd = new Random(72);
		for (int i = 0; i < 10; i++) {
			double q = Fx.clamp((p * 1.3 - 0.2 - rnd.nextDouble() * 0.4));
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(new Point2D.Double(x, y), o, Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		Fx.glow(g, o.getX(), o.getY(), 36 * s * Fx.clamp((p - 0.4) / 0.4), palette.core(), palette.mid(), 0.45 * a);
		Fx.glow(g, x, y, 34 * s, palette.mid(), palette.mid(), 0.25 * a);
	}

}
