package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #75
public class RazorLeafEffect extends ImpactEffect {

	public RazorLeafEffect() {
		super(EffectPalette.GRASS, 480, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.08);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + (k - 2) * 8 * s), Fx.ease(q));
			AffineTransform old = g.getTransform();
			g.translate(pt.getX(), pt.getY());
			g.rotate(q * 18 + k);
			g.setColor(Fx.alpha(palette.bright(), 0.95));
			g.fill(new Ellipse2D.Double(-3.4 * s, -8 * s, 6.8 * s, 16 * s));
			g.setStroke(new BasicStroke((float) (1.2 * s)));
			g.setColor(Fx.alpha(palette.core(), 1));
			g.draw(new Line2D.Double(0, -8 * s, 0, 8 * s));
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp((p - k * 0.06) / 0.3);
			if (q <= 0 || q >= 1.5) {
				continue;
			}
			double ang = -0.9 + k * 0.6;
			double reach = 40 * s * Fx.ease(Math.min(1, q));
			double fa = 1 - Fx.clamp((q - 0.5) / 1.0);
			Fx.streak(g, x - Math.cos(ang) * reach * 0.5, y - Math.sin(ang) * reach * 0.5, x + Math.cos(ang) * reach * 0.5, y + Math.sin(ang) * reach * 0.5, 3 * s, palette, 0.9 * fa);
		}
		Random rnd = new Random(75);
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp((p - 0.1 - rnd.nextDouble() * 0.2) / 0.8);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double lx = x + (rnd.nextDouble() - 0.5) * 50 * s + Math.sin(q * 6 + i) * 6 * s;
			double ly = y - 30 * s + 60 * s * q;
			AffineTransform old = g.getTransform();
			g.translate(lx, ly);
			g.rotate(q * 8 + i);
			g.setColor(Fx.alpha(palette.bright(), 0.95 * Math.sin(Math.PI * q)));
			g.fill(new Ellipse2D.Double(-3 * s, -7 * s, 6 * s, 14 * s));
			g.setStroke(new BasicStroke((float) (1 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.9 * Math.sin(Math.PI * q)));
			g.draw(new Line2D.Double(0, -7 * s, 0, 7 * s));
			g.setTransform(old);
		}
		Fx.glow(g, x, y, 30 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
