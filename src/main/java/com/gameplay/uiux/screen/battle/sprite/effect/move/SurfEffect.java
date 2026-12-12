package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #57
public class SurfEffect extends ImpactEffect {

	public SurfEffect() {
		super(EffectPalette.WATER, 650, 1200);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double reach = Fx.ease(f);
		double fxx = o.getX() + (x - o.getX()) * reach;
		double baseY = (o.getY() + y) / 2 + 20 * s;
		double amp = 34 * s;
		Path2D.Double wv = new Path2D.Double();
		int n = 30;
		for (int i = 0; i <= n; i++) {
			double q = i / (double) n;
			double wx = fxx - 120 * s * q;
			double wy = baseY - amp * Math.pow(1 - q, 1.6) * (0.7 + 0.3 * Math.sin(q * 16 - f * 20)) - 4 * s * Math.sin(q * 30 + f * 10);
			if (i == 0) {
				wv.moveTo(wx, wy);
			} else {
				wv.lineTo(wx, wy);
			}
		}
		Path2D.Double body = new Path2D.Double(wv);
		body.lineTo(fxx - 120 * s, baseY + 40 * s);
		body.lineTo(fxx, baseY + 40 * s);
		body.closePath();
		g.setPaint(new GradientPaint(0, (float) (baseY - amp), Fx.alpha(palette.bright(), 0.8), 0, (float) (baseY + 40 * s), Fx.alpha(palette.mid(), 0.5)));
		g.fill(body);
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(Color.WHITE, 0.95));
		g.draw(wv);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 2));
		for (int k = 0; k < 6; k++) {
			double fx = x + (k - 2.5) * 14 * s;
			double h = (26 + 10 * Math.sin(k * 2 + p * 6)) * s * e * (1 - p * 0.4);
			Path2D.Double crest = new Path2D.Double();
			crest.moveTo(fx - 9 * s, y + 18 * s);
			crest.quadTo(fx - 10 * s, y + 18 * s - h, fx + 8 * s, y + 18 * s - h * 0.9);
			crest.quadTo(fx + 12 * s, y + 18 * s - h * 0.5, fx + 9 * s, y + 18 * s);
			crest.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.fill(crest);
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.WHITE, 0.9 * a));
			g.draw(new Arc2D.Double(fx - 2 * s, y + 18 * s - h - 3 * s, 14 * s, 10 * s, 20, 140, Arc2D.OPEN));
		}
		Fx.ring(g, x, y + 18 * s, 66 * s * Fx.ease(p), 5 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.3);
	}

}
