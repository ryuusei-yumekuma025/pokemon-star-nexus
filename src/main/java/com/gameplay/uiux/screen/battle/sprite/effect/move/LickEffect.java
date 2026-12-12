package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #122
public class LickEffect extends ImpactEffect {

	public LickEffect() {
		super(EffectPalette.GHOST, 200, 900);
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
		double a = Math.sin(Math.PI * Math.min(1, p * 1.1));
		double e = Fx.ease(Math.min(1, p * 2.4));
		Path2D.Double tongue = new Path2D.Double();
		int n = 22;
		for (int i = 0; i <= n; i++) {
			double q = i / (double) n;
			double px = x - 34 * s + 68 * s * q * e;
			double py = y - 36 * s + 72 * s * q * e + Math.sin(q * 6 + p * 8) * 5 * s;
			if (i == 0) {
				tongue.moveTo(px, py);
			} else {
				tongue.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (11 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
		g.draw(tongue);
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(tongue);
		Random rnd = new Random(122);
		for (int i = 0; i < 6; i++) {
			double dx = (rnd.nextDouble() - 0.5) * 50 * s;
			double q = Fx.clamp((p - 0.25 - rnd.nextDouble() * 0.2) / 0.55);
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q)));
			g.fill(new Ellipse2D.Double(x + dx - 2.5 * s, y - 6 * s + q * 40 * s, 5 * s, 7 * s));
		}
		Fx.glow(g, x, y, 40 * s, palette.mid(), palette.mid(), 0.3 * a);
	}

}
