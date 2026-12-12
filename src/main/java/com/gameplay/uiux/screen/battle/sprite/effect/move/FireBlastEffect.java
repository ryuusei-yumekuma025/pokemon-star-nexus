package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #126
public class FireBlastEffect extends ImpactEffect {

	public FireBlastEffect() {
		super(EffectPalette.FIRE, 380, 1000);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 16 * s, palette.core(), palette.mid(), 0.9);
		Fx.sparks(g, pt.getX(), pt.getY(), 8, 12, f, 10 * s, 14 * s, 2 * s, palette.bright());
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 2.2));
		double a = 1 - Fx.clamp((p - 0.45) / 0.55);
		Fx.glow(g, x, y, 90 * s * e, palette.core(), palette.mid(), 0.7 * a);
		double R = 62 * s * e;
		double[][] strokes = {{-0.9, -0.3, 0.9, -0.3}, {0.05, -0.95, -0.85, 0.9}, {0.0, -0.3, 0.85, 0.9}};
		for (int pass = 0; pass < 3; pass++) {
			g.setStroke(new BasicStroke((float) ((pass == 0 ? 10 : pass == 1 ? 5.5 : 2.2) * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(pass == 0 ? palette.mid() : pass == 1 ? palette.bright() : palette.core(), (pass == 0 ? 0.85 : 0.95) * a));
			for (double[] st : strokes) {
				g.draw(new Line2D.Double(x + st[0] * R, y + st[1] * R, x + st[2] * R, y + st[3] * R));
			}
		}
		Fx.ring(g, x, y, 78 * s * Fx.ease(p), 5 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.55);
		Fx.sparks(g, x, y, 14, 126, Fx.clamp(p * 1.3), 50 * s, 30 * s, 2.6 * s, palette.bright());
	}

}
