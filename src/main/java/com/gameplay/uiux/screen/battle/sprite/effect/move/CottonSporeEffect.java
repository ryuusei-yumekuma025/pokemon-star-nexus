package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #178
public class CottonSporeEffect extends ImpactEffect {

	public CottonSporeEffect() {
		super(EffectPalette.NORMAL, 350, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 5; k++) {
			double q = Math.max(0, f - k * 0.07);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 30 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 10 + k) * 6 * s, (7 + k) * s, Color.WHITE, palette.mid(), 0.7);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Random rnd = new Random(178);
		for (int i = 0; i < 16; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 70 * s + Math.sin(q * 6 + i) * 8 * s;
			double by = y - 46 * s + 76 * s * q;
			double r = (6 + rnd.nextDouble() * 5) * s;
			double fa = Math.sin(Math.PI * q);
			for (int k = 0; k < 4; k++) {
				double ang = Math.PI * 2 * k / 4 + i;
				g.setColor(Fx.alpha(Color.WHITE, 0.8 * fa));
				g.fill(new Ellipse2D.Double(bx + Math.cos(ang) * r * 0.5 - r * 0.55, by + Math.sin(ang) * r * 0.5 - r * 0.55, r * 1.1, r * 1.1));
			}
			g.setColor(Fx.alpha(palette.mid(), 0.5 * fa));
			g.fill(new Ellipse2D.Double(bx - r * 0.35, by - r * 0.35, r * 0.7, r * 0.7));
		}
		Fx.glow(g, x, y, 50 * s, Color.WHITE, palette.mid(), 0.2 * a);
	}

}
