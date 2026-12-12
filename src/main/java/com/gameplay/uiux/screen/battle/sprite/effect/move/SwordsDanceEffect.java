package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #14
public class SwordsDanceEffect extends ImpactEffect {

	public SwordsDanceEffect() {
		super(EffectPalette.FIGHTING, 100, 900);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}


	//	Tự tăng sức mạnh: hai thanh kiếm bắt chéo xoay quanh người dùng, bỏ qua mục tiêu
	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		double s = scene.scale();
		double p = Fx.clamp((elapsedMs - launch) / 1000.0);
		double x = scene.origin().getX();
		double y = scene.origin().getY();
		double fade = Math.sin(Math.PI * Math.min(1, p * 1.1));
		Fx.glow(g, x, y, 48 * s, palette.core(), palette.mid(), 0.5 * fade);
		Fx.ring(g, x, y + 22 * s, 30 * s + 20 * s * Fx.ease(p), 3 * s, palette.bright(), 0.8 * fade, 0.35);
		for (int k = 0; k < 2; k++) {
			double ang = p * 10 + k * Math.PI / 2;
			double dx = Math.cos(ang) * 30 * s;
			double dy = Math.sin(ang) * 30 * s;
			Fx.streak(g, x - dx, y - dy, x + dx, y + dy, 3.5 * s, palette, fade);
			Fx.streak(g, x + dx * 0.55 - dy * 0.22, y + dy * 0.55 + dx * 0.22, x + dx * 0.55 + dy * 0.22, y + dy * 0.55 - dx * 0.22, 3 * s, palette, fade);
		}
		for (int i = 0; i < 10; i++) {
			double q = Fx.clamp(p * 1.3 - i * 0.05);
			double ang = i * 2.4;
			Fx.glow(g, x + Math.cos(ang) * 30 * s, y + 20 * s - q * 70 * s, 4 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
	}

}
