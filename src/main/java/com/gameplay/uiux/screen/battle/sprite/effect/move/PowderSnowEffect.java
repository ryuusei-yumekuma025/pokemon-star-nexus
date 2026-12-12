package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #181
public class PowderSnowEffect extends ImpactEffect {

	public PowderSnowEffect() {
		super(EffectPalette.ICE, 350, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.07);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 20 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 12 + k) * 5 * s, (4 + k % 3) * s, Color.WHITE, palette.mid(), 0.8);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y, 50 * s, palette.bright(), palette.mid(), 0.25 * a);
		Random rnd = new Random(181);
		for (int i = 0; i < 14; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 64 * s + Math.sin(q * 5 + i) * 6 * s;
			double by = y - 56 * s + 84 * s * q;
			double r = (3 + rnd.nextDouble() * 4) * s;
			double fa = Math.sin(Math.PI * q);
			g.setStroke(new BasicStroke((float) Math.max(0.9, 1.3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.WHITE, 0.95 * fa));
			for (int k = 0; k < 3; k++) {
				double ang = Math.PI * k / 3 + q * 2 + i;
				g.draw(new Line2D.Double(bx - Math.cos(ang) * r, by - Math.sin(ang) * r, bx + Math.cos(ang) * r, by + Math.sin(ang) * r));
			}
		}
		double fr = Fx.clamp((p - 0.5) / 0.5);
		Fx.ring(g, x, y + 14 * s, 36 * s * Fx.ease(fr), 3 * s * (1 - fr) + 1, palette.core(), 0.7 * (1 - fr) * (fr > 0 ? 1 : 0), 0.3);
	}

}
