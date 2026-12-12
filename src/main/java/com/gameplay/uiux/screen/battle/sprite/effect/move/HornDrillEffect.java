package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #32
public class HornDrillEffect extends ImpactEffect {

	public HornDrillEffect() {
		super(EffectPalette.NORMAL, 150, 760);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.3));
		double a = p < 0.6 ? 1 : 1 - (p - 0.6) / 0.4;
		double tx = x - 40 * s * (1 - e);
		double ty = y + 40 * s * (1 - e);
		AffineTransform old = g.getTransform();
		g.translate(tx, ty);
		g.rotate(-Math.PI / 4);
		int[] xs = {(int) (-34 * s), (int) (-34 * s), (int) (10 * s)};
		int[] ys = {(int) (-11 * s), (int) (11 * s), 0};
		g.setColor(Fx.alpha(palette.bright(), a));
		g.fillPolygon(xs, ys, 3);
		g.setStroke(new BasicStroke((float) (2 * s)));
		g.setColor(Fx.alpha(palette.mid(), a));
		for (int k = 0; k < 5; k++) {
			double sx = -30 * s + ((k * 9 + p * 160) % 44) * s;
			g.draw(new Line2D.Double(sx, -9 * s * (1 - (sx / s + 34) / 44.0), sx - 6 * s, 9 * s * (1 - (sx / s + 34) / 44.0)));
		}
		g.setTransform(old);
		if (p > 0.28) {
			double q = (p - 0.28) / 0.72;
			Path2D.Double spiral = new Path2D.Double();
			for (int i = 0; i <= 60; i++) {
				double u = i / 60.0;
				double ang = u * Math.PI * 6 + q * 8;
				double r = u * 46 * s * Fx.ease(q);
				double px = x + Math.cos(ang) * r;
				double py = y + Math.sin(ang) * r * 0.7;
				if (i == 0) {
					spiral.moveTo(px, py);
				} else {
					spiral.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * (1 - q)));
			g.draw(spiral);
			Fx.glow(g, x, y, 40 * s, palette.core(), palette.bright(), 0.7 * (1 - q));
			Fx.sparks(g, x, y, 12, 32, q, 34 * s, 18 * s, 2.4 * s, palette.core());
		}
	}

}
