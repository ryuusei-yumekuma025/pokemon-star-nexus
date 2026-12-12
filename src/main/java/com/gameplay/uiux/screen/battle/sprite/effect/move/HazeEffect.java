package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #114
public class HazeEffect extends ImpactEffect {

	public HazeEffect() {
		super(EffectPalette.NORMAL, 250, 1100);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Fx.glow(g, o.getX(), o.getY(), 24 * s * f, palette.bright(), palette.mid(), 0.5);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Point2D o = scene.origin();
		for (int i = 0; i < 9; i++) {
			double q = i / 8.0;
			double bx = o.getX() + (x - o.getX()) * q + Math.sin(p * 5 + i) * 10 * s;
			double by = o.getY() + (y - o.getY()) * q + Math.cos(p * 4 + i * 1.3) * 8 * s;
			Fx.glow(g, bx, by, (22 + 10 * Math.sin(i * 1.7)) * s, palette.bright(), palette.mid(), 0.42 * a);
		}
		Fx.glow(g, x, y, 50 * s, palette.core(), palette.mid(), 0.4 * a);
	}

}
