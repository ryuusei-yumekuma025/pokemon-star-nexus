package com.gameplay.uiux.screen.battle;

import com.gameplay.uiux.audio.SfxPlayer;
import com.gameplay.uiux.audio.StatChangeSfx;
import com.gameplay.uiux.screen.battle.sprite.effect.stat.StatChangeSequencer;
import com.i18n.I18n;
import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.turn.step.StarNexusResult;
import com.gameplay.battle.engine.entity.turn.step.TurnStep;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.unit.starnexus.StardustTuning;
import com.gameplay.battle.runner.BattleRunner;
import com.gameplay.battle.runner.PlayerController;
import com.gameplay.battle.runner.RandomAIController;
import com.gameplay.battle.runner.TurnPacer;
import com.gameplay.data.masterdata.attribute.battle.StatusCondition;
import com.gameplay.data.masterdata.attribute.move.MoveTarget;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;
import com.gameplay.uiux.audio.MusicPlayer;
import com.gameplay.uiux.core.Screen;
import com.gameplay.uiux.core.ScreenManager;
import com.gameplay.uiux.screen.battle.energy.ether.EtherCost;
import com.gameplay.uiux.screen.battle.energy.ether.EtherSpend;
import com.gameplay.uiux.screen.battle.energy.starnexus.StardustGalaxy;
import com.gameplay.uiux.screen.battle.event.EffectivenessLabel;
import com.gameplay.uiux.screen.battle.event.TacticCutIn;
import com.gameplay.uiux.screen.battle.event.BattleEffects;
import com.gameplay.uiux.screen.battle.log.BattleLog;
import com.gameplay.uiux.screen.battle.log.LogPanel;
import com.gameplay.uiux.screen.battle.menu.BattleMenu;
import com.gameplay.uiux.screen.battle.menu.VolumeControl;
import com.gameplay.uiux.screen.battle.move.MoveNameResolver;
import com.gameplay.uiux.screen.battle.queue.ActionQueueBar;
import com.gameplay.uiux.screen.battle.queue.ActionQueueView;
import com.gameplay.uiux.screen.battle.result.ResultPanel;
import com.gameplay.uiux.screen.battle.sprite.BattleSprites;
import com.gameplay.uiux.screen.battle.sprite.animation.DefaultMoveAnimationResolver;
import com.gameplay.uiux.screen.battle.sprite.animation.KeyedMoveAnimationResolver;
import com.gameplay.uiux.screen.battle.sprite.effect.DefaultMoveEffectResolver;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveIds;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffectPlayer;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffectResolver;
import com.gameplay.uiux.screen.battle.sprite.animation.MoveAnimationResolver;
import com.gameplay.uiux.screen.battle.turn.TurnMenu;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

public class BattleScreen implements Screen {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final ScreenManager screens;
	private final MusicPlayer music;
	private final String battleTheme;
	private final BattleField battleField;
	private final Function<BattleUnit, String> unitName;
	private final Runnable onFinish;

	private final EtherSpend etherSpend = new EtherSpend();			//	Ether sắp tiêu hao của chiêu đang chọn (thanh Ether nhấp nháy)
	private final BattleView view;
	private final TurnMenu turnMenu;
	private final BattleMenu menu;										//	Menu nhỏ góc trên trái: chỉnh âm lượng, tiếp tục, bỏ chạy
	private final BattleEffects effects = new BattleEffects();
	private final TacticCutIn tacticCutIn = new TacticCutIn();							//	Khung chéo giữa màn hình khi trainer dùng tactic move
	private final MoveNameResolver moveNames;
	private final BattleSprites sprites = BattleSprites
			.withSleepCheck(unit -> unit.getPartnerPokemon().getStatusCondition() == StatusCondition.SLEEP);
	private final MoveAnimationResolver moveAnimations = new KeyedMoveAnimationResolver(				//	Chiêu nào chạy anim nào; đổi nguồn dữ liệu thì thay đối tượng này
			animTable(), new DefaultMoveAnimationResolver());	//	Eruption (pm_000284): nạp rồi bắn; Star Nexus move tra theo move gốc (prototype) nên cùng chiêu gốc thì cùng anim
	private final MoveEffectResolver moveEffectResolver = new DefaultMoveEffectResolver();			//	Chiêu nào có hiệu ứng gì trên sân (đạn, dung nham...)
	private final MoveEffectPlayer moveEffects = new MoveEffectPlayer();
	private static final boolean DEBUG_MOVE_EFFECTS = true;									//	Bật: in ra console id chiêu, anim và hiệu ứng tra được mỗi lần ra đòn (tắt khi đã chạy đúng)
	private static final long PHASE_DRAIN_MS = 1300;							//	Chờ thanh HP tụt hết (đầy -> rỗng khoảng 1,1 giây) rồi mới báo đổi phase
	private volatile long phaseHoldUntil;
	private volatile BattleTurn announcedMove;									//	Lượt đã chạy anim trước khi engine trừ HP (không chạy lại lúc báo kết quả)
	private volatile BattleUnit announcedNexus;
	private volatile EffectivenessLabel effectivenessLabel = EffectivenessLabel.ofI18n(key -> I18n.get(key, ""));								//	Chữ hiệu quả hệ (i18n); null = không hiện. Mặc định lấy từ I18n (khoá type.effectiveness.*), setEffectivenessI18n để thay hàm tra
	private final Map<BattleUnit, Integer> lastPhase = new HashMap<>();	//	Phase đã thấy của từng unit (phát hiện boss đổi phase)
	private javax.swing.Timer animation;								//	Vẽ liên tục khi có hiệu ứng / thanh HP đang chạy

	private final PlayerController player = new PlayerController();
	private final BattleRunner runner;

	private volatile BattleTurn awaiting;								//	Lượt đang chờ người chơi (null = đối thủ hoặc đang diễn ra)
	private static final boolean SHOW_LOG = false;							//	Đường lui: true = hiện lại khung battle log góc trái dưới
	private static final boolean SHOW_ESC_HINT = false;						//	Đường lui: true = hiện lại dòng chữ "Esc: menu" góc trái dưới
	private static final int PACE_START_MS = 500;							//	Lượt đối thủ: dừng ở mỗi step cho người chơi kịp thấy (Start / Standby / Perform / End)
	private static final int PACE_STANDBY_MS = 800;						//	Standby dài hơn một chút: đối thủ "suy nghĩ" trước khi chọn chiêu
	private static final int PACE_PERFORM_MS = 700;						//	Perform: đã chọn chiêu, chưa ra đòn
	private static final int PACE_END_MS = 600;
	private static final int PACE_AFTER_MOVE_MS = 700;						//	Sau khi ra đòn: chờ anim chạy xong rồi cộng thêm chừng này cho số sát thương nổi
	private static final int GALAXY_LEFT = 16;								//	Ngân hà stardust: cột dọc sát mép trái
	private static final int GALAXY_BOTTOM = 16;							//	Cách đáy màn hình: nằm dưới cùng
	private static final boolean DIGIT_SELECTS_POSITION = true;				//	true: phím 1 / 2 / 3 = dùng Star Nexus của unit ở vị trí 1 / 2 / 3 (số ghi cạnh ngân hà); false (đường lui): phím số = phase 1 / 2 / 3 của unit đang chọn

	private final StardustGalaxy galaxy;									//	Ngân hà stardust góc trái dưới: nạp, chòm sao, phím 1 / 2 / 3 dùng tuyệt kĩ
	private final Map<BattleUnit, Integer> nexusQueued = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());	//	Unit đã chọn Star Nexus đang chờ dùng -> phase (hiện vòng bảy sắc dưới chân)
	private BattleUnit pendingNexusUser;								//	Unit sẽ dùng Star Nexus đang chọn mục tiêu / vừa chọn xong

	//	Đang chọn mục tiêu cho chiêu: chiêu đã bấm + các unit nhắm được (pendingMove null = không ở chế độ chọn)
	private Move pendingMove;
	private List<BattleUnit> targetCandidates = List.of();
	private int pendingNexusPhase;										//	> 0: pendingMove là Star Nexus move ở phase này (1 Nova, 2 Asterism, 3 Constellation)
	private boolean autoTarget;										//	true: chiêu không cần chọn mục tiêu, các mục tiêu đã chọn sẵn, chỉ xác nhận
	private int targetIndex;											//	Mục tiêu đang chọn bằng bàn phím

	private final BattleLog log = new BattleLog();
	private final LogPanel logPanel = new LogPanel(log);

	private final ResultPanel resultPanel = new ResultPanel();

	private final ActionQueueBar queueBar;

	private final SfxPlayer sfx = new SfxPlayer();
	private final StatChangeSfx statSfx = new StatChangeSfx(sfx);
	private final StatChangeSequencer statSequence = new StatChangeSequencer();		//	Xếp hiệu ứng đổi chỉ số nối đuôi nhau, cùng chiều thì gộp

	//	Bảng anim của sprite theo chiêu (id và mã chiêu); chiêu không có trong bảng thì theo bộ chọn mặc định. Dùng HashMap để thêm bao nhiêu chiêu cũng được
	private static Map<String, List<String>> animTable() {
		Map<String, List<String>> table = new HashMap<>();
		putAnim(table, 284, "ERUPTION", List.of("Charge", "Shoot"));
		putAnim(table, 85, "THUNDERBOLT", List.of("Charge", "Shock|Shoot"));
		putAnim(table, 9, "THUNDER_PUNCH", List.of("Attack"));
		putAnim(table, 89, "EARTHQUAKE", List.of("Hop|Attack"));
		putAnim(table, 113, "LIGHT_SCREEN", List.of("Charge", "Attack"));
		putAnim(table, 412, "ENERGY_BALL", List.of("Charge", "Shoot"));
		putAnim(table, 76, "SOLAR_BEAM", List.of("Charge", "Shoot"));
		putAnim(table, 221, "SACRED_FIRE", List.of("Charge", "Shoot"));
		return table;
	}

	private static void putAnim(Map<String, List<String>> table, int moveNumber, String code, List<String> anims) {
		table.put(MoveIds.pokemonMove(moveNumber), anims);
		table.put(code, anims);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	battleTheme: tên theme sân (vd. "grassfield"); null thì nền mặc định
	public BattleScreen(ScreenManager screens, MusicPlayer music, BattleField battleField,
						Function<BattleUnit, String> unitName, Function<Move, String> moveName,
						Runnable onFinish, String battleTheme) {
		this(screens, music, battleField, unitName, MoveNameResolver.ofMove(moveName), onFinish, battleTheme);
	}

	//	Tên chiêu theo rank (i18n): (move, rank) -> tên
	public BattleScreen(ScreenManager screens, MusicPlayer music, BattleField battleField,
						Function<BattleUnit, String> unitName, MoveNameResolver moveName, Runnable onFinish) {
		this(screens, music, battleField, unitName, moveName, onFinish, null);
	}

	public BattleScreen(ScreenManager screens, MusicPlayer music, BattleField battleField,
						Function<BattleUnit, String> unitName, MoveNameResolver moveName,
						Runnable onFinish, String battleTheme) {
		this(screens, music, battleField, unitName, moveName, onFinish, battleTheme, List.of());
	}

	//	volumes: các thanh âm lượng hiện trong menu (vd. nhạc, hiệu ứng); rỗng thì menu chỉ có Tiếp tục / Bỏ chạy
	public BattleScreen(ScreenManager screens, MusicPlayer music, BattleField battleField,
						Function<BattleUnit, String> unitName, MoveNameResolver moveName,
						Runnable onFinish, String battleTheme, List<VolumeControl> volumes) {
		this.screens = screens;
		this.music = music;
		this.battleTheme = battleField.getBattleTheme();
		this.battleField = battleField;
		this.unitName = unitName;
		this.moveNames = moveName;
		this.onFinish = onFinish;

		this.view = new BattleView(battleField, unitName, battleTheme, etherSpend);
		view.setStatChangeListener((unit, stages) -> {
			StatChangeSequencer.Turn turn = statSequence.reserve(unit, stages);
			if (turn == null) {													//	Đã gộp vào hiệu ứng cùng chiều trước đó
				return;
			}
			moveEffects.play(turn.effect(), unit, List.of(), 1);
			statSfx.play(stages, turn.delayMs());
		});
		this.turnMenu = new TurnMenu(unitName, moveName, this::onMovePicked, this::endTurn, null);		//	Bỏ chạy nằm trong menu góc trên trái
		//	Star Nexus không nằm trong thanh điều khiển nữa (nút NX ở ngân hà); muốn bật lại ô trong menu: turnMenu.setNexus(BattleUnit::getStarNexusMove, BattleUnit::getStardustTuning, this::onNexusPicked)
		this.menu = new BattleMenu(this::flee, volumes, screens::requestRepaint);

		sprites.setNexusAura(unit -> nexusQueued.containsKey(unit) || (unit == pendingNexusUser && pendingNexusPhase > 0));		//	Vòng năng lượng: từ lúc chọn (kể cả đang chọn mục tiêu) tới khi tuyệt kĩ được dùng
		checkPhaseChanges();												//	Ghi phase ban đầu để lần sau mới biết đổi

		this.runner = new BattleRunner(battleField, player, new RandomAIController(new Random()));
		this.runner.setTurnPacer(new OpponentPacer());
		this.player.setDecisionRequestListener(turn -> {
			awaiting = turn;
			screens.requestRepaint();
		});
		this.galaxy = new StardustGalaxy();
		this.runner.setTurnStepListener(new BattleRunner.TurnStepListener() {
			@Override
			public void onStepChanged(BattleTurn turn) {
				try {
					checkPhaseChanges();
				} catch (RuntimeException e) {
					e.printStackTrace();									//	Lỗi giao diện không được làm chết luồng runner
				}
				screens.requestRepaint();
			}

			//	Chiêu vừa thực hiện xong: số sát thương hoặc "Trượt!" nổi trên từng mục tiêu
			@Override
			public void onMovePerformed(BattleTurn turn) {
				try {
				String actor = unitName.apply(turn.getBattleUnit());
				List<MoveHitResult> hits = turn.getPerformStepResult().getHitResults();
				//	Anim đã chạy trước khi engine trừ HP (TurnPacer.beforeMove) nên đòn chạm ngay bây giờ; chưa chạy (runner không gắn pacer) thì chạy như cũ và chờ tới lúc chạm
				long delay = (announcedMove == turn) ? 0 : startAttack(turn.getBattleUnit(), turn.getSelectedCombatCommand(), hits.stream().map(MoveHitResult::target).distinct().toList());
				announcedMove = null;
				for (MoveHitResult result : hits) {
					String target = unitName.apply(result.target());
					if (!result.isMiss() && result.damage() > 0) {
						view.holdHp(result.target(), result.damage(), delay, depletesPhase(result.target()));				//	Thanh HP chờ đòn chạm mới tụt
						holdPhase(delay);
						later(delay, () -> sprites.onHit(result.target()));
					}
					if (result.isMiss()) {
						later(delay, () -> effects.add(result.target(), "Trượt!", new Color(220, 220, 230)));
						log.add(actor + " → " + target + ": Trượt!");
					} else if (result.damage() > 0) {
						later(delay, () -> {
							effects.add(result.target(), "-" + result.damage(), new Color(255, 110, 90));
							showEffectiveness(result);
						});
						log.add(actor + " → " + target + ": -" + result.damage());
					}
				}
				checkPhaseChanges();
				} catch (RuntimeException e) {
					e.printStackTrace();									//	Lỗi hiệu ứng / sprite / log không được làm chết luồng runner
				}
				screens.requestRepaint();
			}

			//	Tuyệt kĩ (Star Nexus move) vừa dùng: biểu ngữ phase, số sát thương nổi trên từng mục tiêu (luôn trúng)
			@Override
			public void onStarNexusUsed(BattleTurn turn) {
				try {
					StarNexusResult nexus = turn.getStarNexusResult();
					if (nexus != null) {
						BattleUnit user = nexus.user();
						nexusQueued.remove(user);									//	Đã dùng: tắt vòng năng lượng
						String actor = unitName.apply(user);
						String label = StardustTuning.labelOf(nexus.phase());
						if (announcedNexus != user) {
							effects.addBanner(I18n.get("move.star_nexus." + nexus.move().getMoveId().substring(4)) + label + "!");
						}
						log.add(actor + " dùng Star Nexus - " + label + "!");
						long delay = (announcedNexus == user) ? 0 : startAttack(user, nexus.move().getMovePrototype(), nexus.hits().stream().map(MoveHitResult::target).distinct().toList());
						announcedNexus = null;
						for (MoveHitResult result : nexus.hits()) {
							if (result.damage() > 0) {
								view.holdHp(result.target(), result.damage(), delay, depletesPhase(result.target()));
								holdPhase(delay);
								later(delay, () -> {
									sprites.onHit(result.target());
									effects.add(result.target(), "-" + result.damage(), new Color(255, 110, 90));
									showEffectiveness(result);
								});
								log.add(actor + " → " + unitName.apply(result.target()) + ": -" + result.damage());
							}
						}
						checkPhaseChanges();
					}
				} catch (RuntimeException e) {
					e.printStackTrace();									//	Lỗi hiệu ứng / sprite / log không được làm chết luồng runner
				}
				screens.requestRepaint();
			}
		});

		battleField.setRoundListener((round, total) -> {
			effects.addBanner("Vòng " + round + " / " + total);
			log.add("Vòng " + round + " / " + total + " bắt đầu");
			screens.requestRepaint();
		});

		this.queueBar = new ActionQueueBar(new ActionQueueView(battleField));
	}

	//	Bản cũ (chưa chọn sân): giữ nguyên chữ ký GameApp đang gọi
	public BattleScreen(ScreenManager screens, MusicPlayer music, BattleField battleField,
						Function<BattleUnit, String> unitName, Function<Move, String> moveName, Runnable onFinish) {
		this(screens, music, battleField, unitName, moveName, onFinish, null);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Move Effects																									*/

	//	Người ra đòn chạy anim của chiêu và hiệu ứng trên sân (nếu chiêu có); trả về bao lâu (ms) nữa đòn chạm mục tiêu, 0 nếu chạm ngay
	private long startAttack(BattleUnit attacker, Move move, List<BattleUnit> targets) {
		if (targets.isEmpty()) {
			return 0;
		}

		sprites.onAttack(attacker, targets.get(0), view, moveAnimations.animsOf(move));
		MoveEffect effect = moveEffectResolver.effectOf(move);
		if (DEBUG_MOVE_EFFECTS) {
			System.out.println("[MoveEffect] move=" + (move == null ? "null" : move.getMoveId() + " (" + move.getClass().getSimpleName() + ")") + " key=" + (move == null ? "-" : MoveIds.of(move)) + " anims=" + moveAnimations.animsOf(move)
					+ " effect=" + (effect == null ? "NONE" : effect.getClass().getSimpleName()) + " toHit=" + sprites.millisToHit(attacker) + "ms");
		}
		if (effect == null) {
			return 0;
		}

		long launch = sprites.millisToHit(attacker);										//	Từ lúc bắt đầu tới lúc đòn bắn ra (hết anim nạp)
		moveEffects.play(effect, attacker, targets, launch);
		return launch + effect.impactAfterLaunchMs();
	}

	//	Chạy action sau delay ms (trên luồng giao diện); delay <= 0 thì chạy ngay
	private void later(long delay, Runnable action) {
		if (delay <= 0) {
			action.run();
			return;
		}

		javax.swing.Timer timer = new javax.swing.Timer((int) delay, e -> {
			try {
				action.run();
			} catch (RuntimeException ex) {
				ex.printStackTrace();
			}
			screens.requestRepaint();
		});
		timer.setRepeats(false);
		timer.start();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Pacing																											*/

	//	Làm chậm lượt của đối thủ để mỗi con đi đủ bốn step (Start, Standby, Perform, End) có thời gian xem, không lướt qua; lượt bên mình do người chơi tự nhịp
	private final class OpponentPacer implements TurnPacer {
		@Override
		public void beforeTacticMove(BattleTurn turn, TacticMove move) {
			if (battleField.isOver()) {
				return;
			}

			BattleUnit user = turn.getBattleUnit();
			var trainer = (user.getPartnerTrainer() == null) ? null : user.getPartnerTrainer().getPartnerTrainer();
			List<String> keys = (trainer == null) ? List.of()
					: java.util.Arrays.asList(com.utils.StringUtils.lowerSnakeCase(trainer.getTrainerCode()), com.utils.StringUtils.lowerSnakeCase(trainer.getTrainerIdWithoutCategoryLabel()));	//	assets/trainer/<tên>.png, thử mã rồi id
			tacticCutIn.show(keys, user.getUnitProfile().getStarUnit().getStarUnitId(), moveNames.nameOf(move, 1));
			screens.requestRepaint();
			sleep(TacticCutIn.TOTAL_MS);
		}

		@Override
		public void beforeMove(BattleTurn turn) {
			BattleUnit attacker = turn.getBattleUnit();
			List<BattleUnit> targets = turn.getSelectedTargets();
			if (targets == null || targets.isEmpty() || battleField.isOver()) {
				return;
			}

			announcedMove = turn;
			sleep(startAttack(attacker, turn.getSelectedCombatCommand(), List.copyOf(targets)));	//	Chờ đòn chạm rồi engine mới trừ HP
		}

		@Override
		public void beforeStarNexus(BattleTurn turn, BattleUnit user, int phase, List<BattleUnit> targets) {
			StarNexusMove nexus = user.getStarNexusMove();
			List<BattleUnit> hit = (targets != null && !targets.isEmpty()) ? List.copyOf(targets)
					: (user.isAlly() ? battleField.getActiveOpponents() : battleField.getActiveAllies());
			if (nexus == null || hit.isEmpty() || battleField.isOver()) {
				return;
			}

			announcedNexus = user;
			effects.addBanner(I18n.get("move.star_nexus." + nexus.getMoveId().substring(4)) + " - " + StardustTuning.labelOf(phase) + "!");
			sleep(startAttack(user, nexus.getMovePrototype(), hit));
		}

		@Override
		public void pause(BattleTurn turn, TurnStep step) {
			if (turn.getBattleUnit().isAlly() || battleField.isOver()) {
				return;
			}
			sleep(switch (step) {
				case START -> PACE_START_MS;
				case STANDBY -> PACE_STANDBY_MS;
				case PERFORM -> PACE_PERFORM_MS;
				case END -> PACE_END_MS;
				default -> 0;
			});
		}

		@Override
		public void afterMove(BattleTurn turn) {
			if (turn.getBattleUnit().isAlly()) {
				return;
			}
			sleep(Math.max(sprites.millisRemaining(turn.getBattleUnit()), moveEffects.millisRemaining()) + PACE_AFTER_MOVE_MS);
		}

		private void sleep(long millis) {
			if (millis <= 0) {
				return;
			}
			try {
				Thread.sleep(millis);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Lifecycle																										*/

	@Override
	public void onEnter() {
		music.play(battleTheme);
		Thread thread = new Thread(runner::runToEnd, "battle-runner");		//	Runner chờ người chơi nên chạy ở luồng riêng
		thread.setDaemon(true);
		thread.start();

		animation = new javax.swing.Timer(33, e -> {
			if (effects.isActive() || tacticCutIn.isActive() || moveEffects.isActive() || view.isAnimating() || galaxy.isAnimating()) {
				screens.requestRepaint();
			}
		});
		animation.start();
	}

	private void flee() {
		music.stop();
		cancelTargeting();
		onFinish.run();
	}

	@Override
	public void onExit() {
		if (animation != null) {
			animation.stop();
		}
		if (!battleField.isOver()) {
			player.escape();												//	Rời màn giữa trận: dừng luồng runner
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	Chiêu đang chọn mục tiêu, nếu không thì chiêu đang tô viền trong menu: xem trước Ether sẽ tiêu hao của người đang đến lượt
	private void updateEtherPreview() {
		BattleTurn turn = awaiting;
		if (turn == null || battleField.isOver()) {
			etherSpend.clear();
			return;
		}
		Move previewed = (pendingMove != null) ? pendingMove : turnMenu.focusedMove();
		etherSpend.set(turn.getBattleUnit(), EtherCost.of(turn, previewed));
	}

	@Override
	public void paint(Graphics2D g, int width, int height) {
		updateEtherPreview();
		view.setActiveUnit(awaiting != null && !battleField.isOver() ? awaiting.getBattleUnit() : null);		//	Vòng loading báo lượt dưới chân unit đang đến lượt
		view.paint(g, width, height);
		sprites.paint(g, battleField, view);
		moveEffects.paint(g, sprites::boundsOf);											//	Hiệu ứng chiêu (nạp, đạn, dung nham...) nằm trên sprite, dưới số sát thương
		effects.paint(g, view, width, height);
		tacticCutIn.paint(g, width, height);
		if (SHOW_LOG) {											//	Log nằm ngay dưới hàng thanh HP đồng minh (đáy hàng đó = height - 190, xem BattleView.paintRow), sát mép trái
			logPanel.paint(g, 16, height - 190 + 8);
		}
		queueBar.paint(g, width - ActionQueueBar.WIDTH - 12, 90, height - TurnMenu.HEIGHT - 110);	//	Thanh hành động sát mép phải

		nexusQueued.entrySet().removeIf(e -> e.getKey().isFainted() || !e.getKey().getStardustTuning().canUse(e.getValue()));	//	Hết nova / ngã xuống thì bỏ
		if (!battleField.isOver()) {
			galaxy.paint(g, GALAXY_LEFT, height - GALAXY_BOTTOM, battleField.getAllies(), awaiting != null ? awaiting.getBattleUnit() : null);
		}

		BattleTurn turn = awaiting;
		if (pendingMove != null && !battleField.isOver()) {
			if (turn != null && pendingNexusPhase == 0) {
				previewQueue(turn, pendingMove);
			} else {
				queueBar.clearPreview();							//	Tuyệt kĩ không tốn lượt nên không xem trước thứ tự
			}
		} else if (battleField.isOver()) {
			resultPanel.paint(g, battleField, width, height);
		} else if (turn != null) {
			turnMenu.paint(g, turn, width, height);
			previewQueue(turn, turnMenu.focusedMove());						//	Viền vàng dừng ở chiêu nào thì thanh hành động hiện thứ tự nếu dùng chiêu đó
		} else {
			queueBar.clearPreview();
			text(g, "Đối thủ đang hành động...", width / 2, height - TurnMenu.HEIGHT + 40, 20f, new Color(255, 255, 255, 170));
		}

		if (!battleField.isOver()) {
			menu.paint(g, width, height);										//	Vẽ cuối cùng để nằm trên mọi thứ
		}

		if (SHOW_ESC_HINT) {
			g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
			g.setColor(new Color(255, 255, 255, 170));
			g.drawString("Esc: menu", 20, height - 12);
		}
	}

	private static void text(Graphics2D g, String s, int centerX, int baseline, float size, Color color) {
		g.setFont(g.getFont().deriveFont(Font.BOLD, size));
		g.setColor(color);
		g.drawString(s, centerX - g.getFontMetrics().stringWidth(s) / 2, baseline);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Action Queue Preview																							*/

	//	Tốc độ hành động của chiêu, đúng giá trị BattleTurn.selectCombatMove gán vào actionSpeed (theo mastery rank đang chọn).
	//	TacticMove không dùng tốc độ lượt (ra đòn xong vẫn ở lượt này) nên trả NaN: không xem trước, thanh giữ thứ tự hiện tại
	private double speedOf(BattleTurn turn, Move move) {
		return (move instanceof CombatMove combatMove) ? combatMove.getActionSpeed(turn.getMasteryRank(combatMove)) : Double.NaN;
	}

	private void previewQueue(BattleTurn turn, Move move) {
		double speed = (move == null) ? Double.NaN : speedOf(turn, move);
		if (Double.isNaN(speed)) {
			queueBar.clearPreview();
		} else {
			queueBar.showAfter(turn.getBattleUnit(), speed);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Phase																											*/

	//	Unit nào vừa sang phase mới (so với lần trước) thì hiện biểu ngữ; lần đầu chỉ ghi nhận
	//	Đòn chưa chạm / thanh HP chưa tụt hết thì chưa báo đổi phase: hoãn tới khi HP trừ xong rồi mới kiểm tra
	//	Engine đã sang phase mới (HP đã hồi đầy) mà giao diện chưa báo: đòn này làm cạn phase cũ
	private boolean depletesPhase(BattleUnit unit) {
		synchronized (lastPhase) {
			Integer old = lastPhase.get(unit);
			return old != null && old != unit.getCurrentBattlePhase().getPhaseOrdinal();
		}
	}

	//	Gắn i18n cho chữ hiệu quả hệ: hàm nhận khoá (vd. "type.effectiveness.super_effective") trả bản dịch. Không gọi thì không hiện chữ
	public void setEffectivenessI18n(java.util.function.Function<String, String> i18n) {
		this.effectivenessLabel = (i18n == null) ? null : EffectivenessLabel.ofI18n(i18n);
	}

	//	Chữ "Super Effective" / "Not Very Effective" ngay dưới số sát thương (hiệu quả bình thường thì không hiện)
	private void showEffectiveness(MoveHitResult result) {
		EffectivenessLabel label = effectivenessLabel;
		if (label == null || result.isMiss()) {
			return;
		}

		var effectiveness = result.damageResult().typeEffectiveness();
		String text = label.labelOf(effectiveness);
		if (text != null) {
			effects.addLine(result.target(), text, EffectivenessLabel.colorOf(effectiveness), 1);
		}
	}

	private void holdPhase(long delay) {
		long wait = Math.max(0, delay) + PHASE_DRAIN_MS;
		phaseHoldUntil = Math.max(phaseHoldUntil, System.nanoTime() + wait * 1_000_000L);
		later(wait + 50, this::checkPhaseChanges);
	}

	private void checkPhaseChanges() {
		if (System.nanoTime() < phaseHoldUntil) {
			return;
		}
		synchronized (lastPhase) {
			for (BattleUnit unit : battleField.getActiveOpponents()) {
				int phase = unit.getCurrentBattlePhase().getPhaseOrdinal();
				Integer old = lastPhase.put(unit, phase);
				if (old != null && old != phase) {
					effects.addBanner(unitName.apply(unit) + " - Phase " + phase + "!");
					log.add(unitName.apply(unit) + " sang Phase " + phase + "!");
				}
			}
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Actions																											*/

	//	Chiêu nhắm một mục tiêu thì chuyển sang chế độ chọn mục tiêu; chiêu tự trúng (tất cả / ngẫu nhiên / bản thân) thì ra đòn luôn
	private void onMovePicked(Move move) {
		BattleTurn turn = awaiting;
		if (turn != null) {
			pick(turn.getBattleUnit(), move, turn.getMoveTarget(move), 0);
		}
	}

	//	Star Nexus (tuyệt kĩ) đã chọn phase: nhắm theo target của phase đó, còn lại giống chiêu thường
	private void onNexusPicked(StarNexusMove move, int phase) {
		BattleTurn turn = awaiting;
		if (turn != null) {
			pick(turn.getBattleUnit(), move, move.getMoveTarget(phase), phase);
		}
	}

	//	Phím 1 / 2 / 3 (vị trí unit) hoặc bấm khung ngân hà: unit đang chọn dùng Star Nexus ở phase đó (0 = mức năng lượng hiện tại), bất cứ lúc nào (kể cả lượt đối thủ: xếp hàng, dùng ở cửa sổ kế tiếp)
	private void activateNexus(int phase) {
		BattleUnit user = galaxy.getSelectedUser();
		if (phase == 0) {
			phase = galaxy.bestPhase();										//	NX: mức năng lượng hiện tại
		}
		if (user != null && nexusQueued.containsKey(user)) {					//	Bấm lần nữa khi đã chọn: huỷ
			nexusQueued.remove(user);
			player.cancelStarNexusUse(user);
			return;
		}
		if (user == null || phase == 0 || !galaxy.isReady(phase)) {
			return;
		}

		StarNexusMove move = user.getStarNexusMove();
		cancelTargeting();
		pick(user, move, move.getMoveTarget(phase), phase);
	}

	//	nexusPhase = 0: chiêu thường; > 0: Star Nexus move ở phase đó
	private void pick(BattleUnit user, Move move, MoveTarget moveTarget, int nexusPhase) {
		var resolver = battleField.getTargetResolver();

		boolean selection = resolver.requireSelection(moveTarget);
		List<BattleUnit> candidates = resolver.candidates(user, moveTarget);
		if (candidates.isEmpty()) {
			if (!selection) {										//	Chiêu không nhắm ai (hiệu ứng sân...): ra đòn luôn
				pendingNexusPhase = nexusPhase;
				pendingNexusUser = user;
				submit(move, List.of());
			}
			return;													//	Cần chọn mà không có ai nhắm được thì thôi
		}

		pendingMove = move;
		pendingNexusPhase = nexusPhase;
		pendingNexusUser = user;
		autoTarget = !selection;

		if (autoTarget) {											//	Không phải chọn: vẫn qua bước chọn mục tiêu nhưng mục tiêu đã chọn sẵn, chỉ xác nhận (Enter / bấm vào mục tiêu)
			targetCandidates = previewTargets(user, moveTarget, candidates);
			targetIndex = 0;
			view.setTargetCandidates(targetCandidates);
			view.setHighlighted(targetCandidates);					//	Vòng aim sáng ở mọi mục tiêu sẽ bị đánh (chiêu ngẫu nhiên: sáng ở mọi đối tượng có thể trúng)
			screens.requestRepaint();
			return;
		}

		targetCandidates = candidates;
		view.setTargetCandidates(candidates);						//	Vòng aim dưới chân các mục tiêu nhắm được
		focusTarget(defaultTarget(candidates));
	}

	//	Mục tiêu chọn sẵn của chiêu không cần chọn: đánh tất cả / bản thân thì đúng những unit sẽ trúng; ngẫu nhiên thì mọi unit có thể bị bốc trúng (trừ bản thân)
	private List<BattleUnit> previewTargets(BattleUnit user, MoveTarget moveTarget, List<BattleUnit> candidates) {
		var resolver = battleField.getTargetResolver();
		if (moveTarget.isRandom()) {
			List<BattleUnit> pool = candidates.stream().filter(unit -> unit != user).toList();
			return pool.isEmpty() ? candidates : pool;
		}

		List<BattleUnit> resolved = resolver.resolve(user, moveTarget, List.of()).orElse(candidates);
		return resolved.isEmpty() ? candidates : resolved;
	}

	//	Mục tiêu mặc định: ưu tiên bên đối thủ (theo thứ tự slot), không có thì lấy người đầu tiên
	private BattleUnit defaultTarget(List<BattleUnit> candidates) {
		return battleField.getOpponents().stream()
				.filter(candidates::contains)
				.findFirst()
				.orElse(candidates.get(0));
	}

	private void submit(Move move, List<BattleUnit> targets) {
		int nexusPhase = pendingNexusPhase;									//	Lấy trước khi cancelTargeting xoá
		BattleUnit nexusUser = pendingNexusUser;
		cancelTargeting();
		if (nexusPhase > 0 && nexusUser != null) {							//	Tuyệt kĩ: không đụng tới awaiting (chủ lượt vẫn đang chọn chiêu); runner chưa chờ thì xếp hàng
			boolean ownTurn = (awaiting != null);
			if (player.submitStarNexusUse(nexusUser, nexusPhase, targets)) {
					nexusQueued.put(nexusUser, nexusPhase);
				}
			if (!ownTurn) {
				log.add(unitName.apply(nexusUser) + " chuẩn bị dùng Star Nexus - " + StardustTuning.labelOf(nexusPhase));
			}
			screens.requestRepaint();
			return;
		}
		BattleTurn turn = awaiting;
		awaiting = null;											//	Đặt TRƯỚC khi gửi: runner có thể xin quyết định lượt kế ngay lập tức (đặt awaiting mới), đặt sau sẽ ghi đè mất nó
		if (!player.submit(move, targets) && awaiting == null) {
			awaiting = turn;										//	Runner không nhận: vẫn đang chờ người chơi
		}
		screens.requestRepaint();
	}

	private void cancelTargeting() {
		pendingMove = null;
		autoTarget = false;
		pendingNexusPhase = 0;
		pendingNexusUser = null;
		targetCandidates = List.of();
		view.setTargetCandidates(List.of());
		view.setHighlighted(List.of());
	}

	private void endTurn() {
		cancelTargeting();
		BattleTurn turn = awaiting;
		awaiting = null;											//	Như submit: đặt trước khi gửi
		if (!player.endTurn() && awaiting == null) {
			awaiting = turn;
		}
		screens.requestRepaint();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Keyboard Targeting																								*/

	//	Các mục tiêu nhắm được của một hàng (bên mình / đối thủ), theo thứ tự slot trên sân
	private List<BattleUnit> targetRow(boolean ally) {
		List<BattleUnit> order = ally ? battleField.getAllies() : battleField.getOpponents();
		return order.stream().filter(targetCandidates::contains).toList();
	}

	private void focusTarget(BattleUnit unit) {
		targetIndex = targetCandidates.indexOf(unit);
		view.setHighlighted(List.of(unit));
		screens.requestRepaint();
	}

	//	←/→: đổi mục tiêu trong cùng hàng với mục tiêu đang chọn (vòng lại ở hai đầu)
	private void moveTargetInRow(int step) {
		BattleUnit current = targetCandidates.get(targetIndex);
		List<BattleUnit> row = targetRow(current.isAlly());
		int at = row.indexOf(current);
		if (row.size() > 1 && at >= 0) {
			focusTarget(row.get(Math.floorMod(at + step, row.size())));
		}
	}

	//	↑ sang hàng đối thủ, ↓ sang hàng bên mình: giữ vị trí cột nếu hàng kia đủ unit, không thì lấy unit cuối; hàng kia không có ai nhắm được thì giữ nguyên
	private void moveTargetToRow(boolean toAlly) {
		BattleUnit current = targetCandidates.get(targetIndex);
		if (current.isAlly() == toAlly) {
			return;
		}

		List<BattleUnit> from = targetRow(current.isAlly());
		List<BattleUnit> to = targetRow(toAlly);
		if (to.isEmpty()) {
			return;
		}

		focusTarget(to.get(Math.min(Math.max(0, from.indexOf(current)), to.size() - 1)));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	//	Unit dưới con trỏ: bấm vào khung (panel / thanh boss) hoặc vào chính sprite trên sân đều tính
	private BattleUnit unitAt(int x, int y) {
		BattleUnit unit = sprites.unitAt(x, y);
		return unit != null ? unit : view.unitAt(x, y);
	}

	@Override
	public void onClick(int x, int y) {
		if (battleField.isOver()) {
			onFinish.run();
			return;
		}

		if (menu.onClick(x, y)) {										//	Nút Menu / bảng menu xử lý trước
			screens.requestRepaint();
			return;
		}

		if (pendingMove != null) {									//	Đang chọn mục tiêu: bấm trúng unit nhắm được thì ra đòn, ngoài thì huỷ
			BattleUnit picked = unitAt(x, y);
			if (picked != null && targetCandidates.contains(picked)) {
				submit(pendingMove, autoTarget ? List.of() : List.of(picked));
			} else {
				cancelTargeting();
				screens.requestRepaint();
			}
			return;
		}

		int phase = galaxy.onClick(x, y);							//	Bấm khung tròn = chọn unit và chọn luôn Star Nexus ở mức năng lượng hiện tại (bấm lại để huỷ)
		if (phase > 0) {
			activateNexus(phase);
			screens.requestRepaint();
			return;
		}

		if (awaiting != null) {
			turnMenu.onClick(x, y);
		}
		screens.requestRepaint();
	}

	//	Rê chuột: ở menu chiêu thì dời viền vàng theo ô đang rê; đang chọn mục tiêu thì chuyển tiêu điểm sang mục tiêu nhắm được dưới chuột
	@Override
	public void onMouseMove(int x, int y) {
		if (battleField.isOver()) {
			return;
		}

		if (pendingMove != null) {
			BattleUnit hovered = unitAt(x, y);
			if (!autoTarget && hovered != null && targetCandidates.contains(hovered) && targetCandidates.get(targetIndex) != hovered) {
				focusTarget(hovered);
			}
			return;
		}

		if (awaiting != null && turnMenu.hoverAt(x, y)) {
			screens.requestRepaint();
		}
	}

	private static int digitOf(int key) {
		return switch (key) {
			case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> 1;
			case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> 2;
			case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> 3;
			default -> 0;
		};
	}

	@Override
	public void onKey(KeyEvent event) {
		int key = event.getKeyCode();

		if (battleField.isOver()) {
			if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE || key == KeyEvent.VK_ESCAPE) {
				onFinish.run();
			}
			return;
		}

		if (menu.isOpen()) {											//	Menu đang mở: Esc đóng, ↑/↓ chọn thanh, ←/→ chỉnh
			menu.onKey(event);
			screens.requestRepaint();
			return;
		}

		if (pendingMove != null) {										//	Đang chọn mục tiêu: ←/→ đổi trong hàng, ↑ hàng đối thủ, ↓ hàng bên mình, Enter ra đòn, Esc huỷ
			if (key == KeyEvent.VK_ESCAPE) {
				cancelTargeting();
				screens.requestRepaint();
			} else if (autoTarget) {										//	Mục tiêu chọn sẵn: không đổi được, chỉ Enter xác nhận (hoặc Esc huỷ)
				if (key == KeyEvent.VK_ENTER) {
					submit(pendingMove, List.of());
				}
			} else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT) {
				moveTargetInRow(key == KeyEvent.VK_LEFT ? -1 : 1);
			} else if (key == KeyEvent.VK_UP || key == KeyEvent.VK_DOWN) {
				moveTargetToRow(key == KeyEvent.VK_DOWN);
			} else if (key == KeyEvent.VK_ENTER) {
				submit(pendingMove, List.of(targetCandidates.get(targetIndex)));
			}
			return;
		}

		if (key == KeyEvent.VK_X || key == KeyEvent.VK_N) {					//	X / N = NX: dùng Star Nexus ở mức năng lượng hiện tại
			activateNexus(0);
			screens.requestRepaint();
			return;
		}

		int digit = digitOf(key);										//	1 / 2 / 3 (hàng số hoặc bàn phím số): dùng tuyệt kĩ ở phase đó
		if (digit > 0) {
			if (!DIGIT_SELECTS_POSITION) {
				activateNexus(digit);
			} else if (galaxy.selectPosition(digit)) {
				activateNexus(0);											//	Unit ở vị trí đó dùng tuyệt kĩ ở mức năng lượng hiện tại (bấm lại để huỷ)
			}
			screens.requestRepaint();
			return;
		}

		if (awaiting == null) {											//	Chưa đến lượt bên mình
			if (key == KeyEvent.VK_ESCAPE) {
				menu.open();
			}
			return;
		}

		switch (key) {
			case KeyEvent.VK_LEFT -> turnMenu.moveFocus(-1, 0);
			case KeyEvent.VK_RIGHT -> turnMenu.moveFocus(1, 0);
			case KeyEvent.VK_UP -> turnMenu.moveFocus(0, -1);
			case KeyEvent.VK_DOWN -> turnMenu.moveFocus(0, 1);
			case KeyEvent.VK_ENTER -> turnMenu.activateFocused();
			case KeyEvent.VK_Q -> turnMenu.changeRankOfFocused(-1);
			case KeyEvent.VK_W -> turnMenu.changeRankOfFocused(1);
			case KeyEvent.VK_E -> endTurn();
			case KeyEvent.VK_ESCAPE -> menu.open();
			default -> {
			}
		}
		screens.requestRepaint();
	}
}