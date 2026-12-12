package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #128
public class ClampEffect extends ImpactEffect {

	public ClampEffect() {
		super(EffectPalette.WATER, 200, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 10 * s, palette.core(), palette.mid(), 0.85);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double close = Fx.ease(Math.min(1, p * 3.2));
		double a = 1 - Fx.clamp((p - 0.6) / 0.4);
		double gap = 36 * s * (1 - close) + 2 * s;
		for (int side = -1; side <= 1; side += 2) {
			double cy = y + side * gap;
			Arc2D.Double shell = new Arc2D.Double(x - 34 * s, cy - 24 * s, 68 * s, 48 * s, side < 0 ? 180 : 0, 180, Arc2D.CHORD);
			g.setColor(Fx.alpha(palette.mid(), 0.75 * a));
			g.fill(shell);
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(shell);
			for (int k = -2; k <= 2; k++) {
				g.setStroke(new BasicStroke((float) (1.2 * s)));
				g.setColor(Fx.alpha(palette.core(), 0.6 * a));
				g.draw(new Line2D.Double(x + k * 10 * s, cy, x + k * 14 * s, cy + side * -20 * s));
			}
		}
		if (close > 0.9) {
			double q = Fx.clamp((p - 0.3) / 0.7);
			Fx.ring(g, x, y, 14 * s + 40 * s * q, 3 * s * (1 - q) + 1, palette.core(), 0.9 * (1 - q), 0.5);
			Fx.glow(g, x, y, 12 * s, palette.core(), palette.bright(), 0.9 * (1 - q));
		}
	}

}
