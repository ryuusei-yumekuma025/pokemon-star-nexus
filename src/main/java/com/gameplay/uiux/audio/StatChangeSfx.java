package com.gameplay.uiux.audio;

//	Âm thanh khi chỉ số đổi bậc: tăng = chuỗi nốt chuông đi lên, giảm = chuỗi nốt trầm đi xuống.
//	Không cần file: tự tổng hợp. Tiếng thật: assets/audio/sfx/stat-raise và stat-fall (.wav / .mp3 / .ogg)
public final class StatChangeSfx {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final String RAISE = "stat_raise";
	public static final String FALL = "stat_fall";

	private static final double SAMPLE_RATE = 44100.0;
	private static final double NOTE_SECONDS = 0.11;							//	Mỗi nốt
	private static final double TAIL_SECONDS = 0.18;							//	Đuôi ngân của nốt cuối
	private static final double AMPLITUDE = 0.55;
	private static final int MAX_NOTES = 4;

	private static final double[] RISE_HZ = {523.25, 659.25, 783.99, 1046.50};		//	Đô - Mi - Sol - Đô cao
	private static final double[] FALL_HZ = {587.33, 466.16, 392.00, 311.13};		//	Rê - Si giáng - Sol - Mi giáng, đi xuống

	private final SfxPlayer sfx;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	Tên file: stat-raise (tăng), stat-fall (giảm) trong assets/audio/sfx. Chưa có file thì dùng bản tự tổng hợp
	public StatChangeSfx(SfxPlayer sfx) {
		this.sfx = sfx;
		sfx.register(RAISE, () -> synthesize(2, true));
		sfx.register(FALL, () -> synthesize(2, false));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Play																											*/

	//	stages > 0: tăng, < 0: giảm
	public void play(int stages) {
		play(stages, 0);
	}

	//	delayMs: chờ chừng này rồi mới phát (khi hiệu ứng hình của lần đổi này còn xếp sau lần trước)
	public void play(int stages, long delayMs) {
		sfx.play(stages >= 0 ? RAISE : FALL, delayMs);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Synthesis																										*/

	//	PCM 16-bit mono little-endian theo SfxPlayer.FORMAT. level = số nốt thêm (1 -> 2 nốt, 2 -> 3, 3 -> 4)
	public static byte[] synthesize(int level, boolean rising) {
		int notes = Math.min(MAX_NOTES, level + 1);
		double[] hz = rising ? RISE_HZ : FALL_HZ;
		int noteSamples = (int) (NOTE_SECONDS * SAMPLE_RATE);
		int total = notes * noteSamples + (int) (TAIL_SECONDS * SAMPLE_RATE);
		double[] mix = new double[total];

		for (int n = 0; n < notes; n++) {
			double base = hz[n];
			int start = n * noteSamples;
			int length = (n == notes - 1) ? total - start : noteSamples + noteSamples / 2;		//	Nốt cuối ngân tới hết; nốt trước chồng nhẹ vào nốt sau
			for (int i = 0; i < length && start + i < total; i++) {
				double t = i / SAMPLE_RATE;
				double attack = Math.min(1.0, i / (0.004 * SAMPLE_RATE));
				double decay = Math.exp(-t * (rising ? 9.0 : 7.0));
				double wave = rising
						? Math.sin(2 * Math.PI * base * t) + 0.35 * Math.sin(2 * Math.PI * base * 2 * t) + 0.12 * Math.sin(2 * Math.PI * base * 3 * t)		//	Chuông sáng: thêm hoạ âm
						: Math.sin(2 * Math.PI * base * t) + 0.5 * Math.sin(2 * Math.PI * base * 0.5 * t);																//	Trầm: thêm bội dưới
				mix[start + i] += wave * attack * decay;
			}
		}

		double peak = 1e-9;
		for (double v : mix) {
			peak = Math.max(peak, Math.abs(v));
		}

		byte[] out = new byte[total * 2];
		for (int i = 0; i < total; i++) {
			int fadeOut = Math.min(i, total - 1 - i);
			double edge = Math.min(1.0, fadeOut / (0.005 * SAMPLE_RATE));								//	Mềm hai đầu để không bị tách
			short s = (short) Math.round(mix[i] / peak * AMPLITUDE * edge * Short.MAX_VALUE);
			out[2 * i] = (byte) (s & 0xFF);
			out[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
		}
		return out;
	}
}