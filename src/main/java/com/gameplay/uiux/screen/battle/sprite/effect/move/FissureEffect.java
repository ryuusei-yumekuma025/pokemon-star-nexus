package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #90
public class FissureEffect extends ImpactEffect {

	public FissureEffect() {
		super(EffectPalette.GROUND, 250, 1400);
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
		double a = 1 - Fx.clamp((p - 0.7) / 0.3);
		double open = Fx.ease(Math.min(1, p * 2.2));
		double gy = y + 16 * s;
		Path2D.Double crack = new Path2D.Double();
		int n = 24;
		for (int i = 0; i <= n; i++) {
			double q = i / (double) n;
			double cx = x - 70 * s * open + 140 * s * open * q;
			double cy = gy + Math.sin(q * 11) * 5 * s;
			if (i == 0) {
				crack.moveTo(cx, cy);
			} else {
				crack.lineTo(cx, cy);
			}
		}
		double w = 12 * s * open * Math.min(1, p * 3);
		g.setStroke(new BasicStroke((float) (w + 6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(EffectPalette.FIRE.mid(), 0.7 * a));
		g.draw(crack);
		g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(Color.BLACK, 0.95 * a));
		g.draw(crack);
		g.setStroke(new BasicStroke((float) (w * 0.3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(EffectPalette.FIRE.bright(), 0.9 * a));
		g.draw(crack);
		Random rnd = new Random(90);
		for (int b = 0; b < 5; b++) {
			double bx0 = x - 50 * s + rnd.nextDouble() * 100 * s;
			Path2D.Double br = new Path2D.Double();
			br.moveTo(bx0, gy);
			double cx = bx0;
			double cy = gy;
			double dir = rnd.nextBoolean() ? 1 : -1;
			for (int k = 0; k < 4; k++) {
				cx += (rnd.nextDouble() - 0.5) * 10 * s;
				cy += dir * 8 * s * open;
				br.lineTo(cx, cy);
			}
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.BLACK, 0.8 * a));
			g.draw(br);
		}
		for (int i = 0; i < 14; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.5) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double dx = (rnd.nextDouble() - 0.5) * 120 * s;
			double h = 48 * s * 4 * q * (1 - q);
			g.setColor(Fx.alpha(palette.mid(), 0.95 * a));
			double r = (2 + rnd.nextDouble() * 3) * s;
			g.fill(new Ellipse2D.Double(x + dx - r, gy - h - r, r * 2, r * 2));
		}
		Fx.glow(g, x, gy, 60 * s, EffectPalette.FIRE.core(), EffectPalette.FIRE.mid(), 0.3 * a);
	}

}
