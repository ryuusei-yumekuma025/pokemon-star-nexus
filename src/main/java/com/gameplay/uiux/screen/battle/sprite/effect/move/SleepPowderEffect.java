package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #79
public class SleepPowderEffect extends ImpactEffect {

	public SleepPowderEffect() {
		super(EffectPalette.PSYCHIC, 400, 1300);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Math.max(0, f - k * 0.06);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 30 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 10 + k) * 6 * s, (5 + k % 3) * s, palette.core(), palette.mid(), 0.65);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y - 6 * s, 54 * s, palette.mid(), palette.mid(), 0.3 * a);
		Random rnd = new Random(79);
		for (int i = 0; i < 26; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 64 * s * (0.5 + q) + Math.sin(q * 5 + i) * 6 * s;
			double by = y - 50 * s + 80 * s * q;
			Fx.glow(g, bx, by, 3.6 * s, palette.core(), palette.bright(), 0.85 * Math.sin(Math.PI * q));
		}
		double mq = Fx.clamp((p - 0.25) / 0.6);
		if (mq > 0) {
			double ma = Math.sin(Math.PI * Math.min(1, mq)) * 0.95;
			double mx = x;
			double my = y - 30 * s - 10 * s * mq;
			g.setColor(Fx.alpha(palette.core(), ma));
			g.fill(new Ellipse2D.Double(mx - 11 * s, my - 11 * s, 22 * s, 22 * s));
			g.setColor(Fx.alpha(EffectPalette.DARK.mid(), ma));
			g.fill(new Ellipse2D.Double(mx - 5 * s, my - 12 * s, 20 * s, 22 * s));
			Fx.star(g, mx + 18 * s, my - 8 * s, 4 * s, 4, Color.WHITE, palette.bright(), ma);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp((p - 0.35 - k * 0.15) / 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double zx = x + 18 * s + k * 10 * s;
			double zy = y - 24 * s - 26 * s * q;
			double u = (4 + 2 * k) * s;
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.WHITE, Math.sin(Math.PI * q)));
			Path2D.Double zz = new Path2D.Double();
			zz.moveTo(zx - u, zy - u);
			zz.lineTo(zx + u, zy - u);
			zz.lineTo(zx - u, zy + u);
			zz.lineTo(zx + u, zy + u);
			g.draw(zz);
		}
	}

}
