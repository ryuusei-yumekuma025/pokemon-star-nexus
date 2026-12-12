package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #22
public class VineWhipEffect extends ImpactEffect {

	public VineWhipEffect() {
		super(EffectPalette.GRASS, 100, 640);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 2; k++) {
			double prog = Fx.clamp((p - k * 0.28) / 0.34);
			if (prog <= 0) {
				continue;
			}
			double dir = (k == 0) ? 1 : -1;
			double x0 = x - dir * 56 * s;
			double y0 = y - 34 * s;
			double cx = x + dir * 8 * s;
			double cy = y - 70 * s;
			double x1 = x + dir * 56 * s;
			double y1 = y + 30 * s;
			Path2D.Double vine = new Path2D.Double();
			vine.moveTo(x0, y0);
			for (int i = 1; i <= 16; i++) {
				double u = prog * i / 16.0;
				double bx = (1 - u) * (1 - u) * x0 + 2 * (1 - u) * u * cx + u * u * x1;
				double by = (1 - u) * (1 - u) * y0 + 2 * (1 - u) * u * cy + u * u * y1;
				vine.lineTo(bx, by);
			}
			double a = (1 - p) + (prog < 1 ? 0.3 : 0);
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.draw(vine);
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), a));
			g.draw(vine);
		}
		if (p > 0.3) {
			double q = (p - 0.3) / 0.7;
			Fx.star(g, x, y, 24 * s * (0.5 + 0.6 * Fx.ease(q)), 7, palette.mid(), palette.bright(), 1 - q);
			Random rnd = new Random(220 + index);
			for (int k = 0; k < 6; k++) {
				double ang = rnd.nextDouble() * Math.PI * 2;
				double d = 34 * s * Fx.ease(q);
				AffineTransform old = g.getTransform();
				g.translate(x + Math.cos(ang) * d, y + Math.sin(ang) * d);
				g.rotate(ang + q * 3);
				g.setColor(Fx.alpha(palette.mid(), 1 - q));
				g.fill(new Ellipse2D.Double(-6 * s, -3 * s, 12 * s, 6 * s));
				g.setTransform(old);
			}
		}
	}

}
