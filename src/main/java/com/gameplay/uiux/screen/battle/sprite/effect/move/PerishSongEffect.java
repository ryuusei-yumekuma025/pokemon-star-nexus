package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #195
public class PerishSongEffect extends ImpactEffect {

	public PerishSongEffect() {
		super(EffectPalette.GHOST, 200, 1500);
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
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		Fx.glow(g, ox, oy, 70 * s, EffectPalette.DARK.mid(), EffectPalette.DARK.bright(), 0.4 * a);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.ring(g, ox, oy + 6 * s, 14 * s + 90 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.8 * (1 - q), 0.5);
		}
		Random rnd = new Random(195);
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.5) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (20 + rnd.nextDouble() * 50) * s;
			double nx = ox + Math.cos(ang) * d;
			double ny = oy + Math.sin(ang) * d * 0.7 - 20 * s * q;
			Fx.note(g, nx, ny, 2.2 * s, i % 2 == 0 ? palette.bright() : palette.core(), Math.sin(Math.PI * q));
		}
		double sk = Fx.clamp((p - 0.3) / 0.5);
		if (sk > 0 && sk < 1) {
			double ka = Math.sin(Math.PI * sk) * 0.8;
			double sy = oy - 40 * s - 20 * s * sk;
			g.setColor(Fx.alpha(Color.WHITE, ka));
			g.fill(new Ellipse2D.Double(ox - 10 * s, sy - 10 * s, 20 * s, 18 * s));
			g.fill(new Rectangle2D.Double(ox - 6 * s, sy + 4 * s, 12 * s, 7 * s));
			g.setColor(Fx.alpha(Color.BLACK, ka));
			g.fill(new Ellipse2D.Double(ox - 6 * s, sy - 4 * s, 4.5 * s, 5 * s));
			g.fill(new Ellipse2D.Double(ox + 1.5 * s, sy - 4 * s, 4.5 * s, 5 * s));
		}
	}

}
