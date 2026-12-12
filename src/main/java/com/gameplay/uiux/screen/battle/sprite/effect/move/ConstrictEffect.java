package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #132
public class ConstrictEffect extends ImpactEffect {

	public ConstrictEffect() {
		super(EffectPalette.BUG, 250, 900);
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
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double tight = Fx.ease(Math.min(1, p * 1.6));
		for (int k = 0; k < 3; k++) {
			double r = (46 - 20 * tight) * s - k * 3 * s;
			double yy = y - 18 * s + k * 18 * s;
			g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.draw(new Ellipse2D.Double(x - r, yy - r * 0.32, r * 2, r * 0.64));
			g.setStroke(new BasicStroke((float) (2 * s)));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.draw(new Ellipse2D.Double(x - r, yy - r * 0.32, r * 2, r * 0.64));
		}
		Fx.glow(g, x, y, 24 * s, palette.core(), palette.mid(), 0.3 * a);
		double sq = Fx.clamp((p - 0.5) / 0.5);
		Fx.sparks(g, x, y, 8, 132, sq, 22 * s, 10 * s, 2 * s, palette.core());
	}

}
