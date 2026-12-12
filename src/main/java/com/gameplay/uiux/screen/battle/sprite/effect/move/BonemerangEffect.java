package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #155
public class BonemerangEffect extends ImpactEffect {

	public BonemerangEffect() {
		super(EffectPalette.GROUND, 900, 500);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double out = f < 0.5 ? f * 2 : 1;
		double back = f < 0.5 ? 0 : (f - 0.5) * 2;
		Point2D tgt = new Point2D.Double(x, y);
		Point2D pt = back > 0 ? Fx.arcPoint(tgt, o, Fx.ease(back), -0.35) : Fx.arcPoint(o, tgt, Fx.ease(out), 0.35);
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(f * 26);
		g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 1));
		g.draw(new Line2D.Double(-14 * s, 0, 14 * s, 0));
		for (int end = -1; end <= 1; end += 2) {
			for (int k = -1; k <= 1; k += 2) {
				g.fill(new Ellipse2D.Double(end * 15 * s - 4 * s, k * 3 * s - 4 * s, 8 * s, 8 * s));
			}
		}
		g.setTransform(old);
		Fx.glow(g, pt.getX(), pt.getY(), 14 * s, palette.bright(), palette.mid(), 0.3);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.star(g, x, y, 24 * s * (0.5 + 0.6 * Fx.ease(Math.min(1, p * 3))), 8, palette.bright(), palette.mid(), a);
		Fx.ring(g, x, y, 36 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.5);
		Fx.sparks(g, x, y, 8, 155, p, 26 * s, 10 * s, 2 * s, palette.core());
	}

}
