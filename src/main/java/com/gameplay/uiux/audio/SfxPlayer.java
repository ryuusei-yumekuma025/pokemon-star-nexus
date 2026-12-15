package com.gameplay.uiux.audio;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

//	Phát âm thanh hiệu ứng ngắn (không lặp), nhiều tiếng chồng nhau được. Tách khỏi MusicPlayer vì nhạc là một luồng lặp còn đây là từng tiếng lẻ.
//	Tiếng lấy từ file <tên>.wav / .mp3 / .ogg trong assets/audio/sfx (không có thì thử assets/audio); không thấy file thì dùng bản tổng hợp bằng code (đăng ký qua register).
//	.mp3 / .ogg cần thư viện giải mã (mp3spi / vorbisspi) có trong classpath, giống nhạc nền
public class SfxPlayer {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final AudioFormat FORMAT = new AudioFormat(44100f, 16, 1, true, false);		//	Âm tổng hợp: 16-bit mono
	private static final String[] FOLDERS = {"assets/audio/sfx", "assets/audio"};
	private static final String[] EXTENSIONS = {".wav", ".mp3", ".ogg"};

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private record Sound(AudioFormat format, byte[] data) {
	}

	private final Map<String, Supplier<byte[]>> synthesized = new HashMap<>();		//	Tên -> bộ tạo dữ liệu PCM (FORMAT) khi không có file
	private final Map<String, Optional<Sound>> loaded = new HashMap<>();				//	Đã nạp (hoặc đã biết là không có), nạp một lần dùng mãi
	private volatile float volume = 0.8f;												//	0 = tắt tiếng, 1 = to nhất

	/*------------------------------------------------------------------------------------------------------------------
	.	Volume																											*/

	public float getVolume() {
		return volume;
	}

	public void setVolume(float volume) {
		this.volume = Math.max(0f, Math.min(1f, volume));
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Register																										*/

	//	Đăng ký tiếng dự phòng: name khớp tên file (không đuôi). Có file thật thì file thắng
	public void register(String name, Supplier<byte[]> pcm) {
		synchronized (loaded) {
			synthesized.put(name, pcm);
			loaded.remove(name);
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Play																											*/

	//	Phát sau delayMs mili giây (để tiếng đi cùng hiệu ứng hình đang xếp hàng)
	public void play(String name, long delayMs) {
		if (delayMs <= 0) {
			play(name);
			return;
		}
		Thread thread = new Thread(() -> {
			try {
				Thread.sleep(delayMs);
			} catch (InterruptedException e) {
				return;
			}
			play(name);
		}, "sfx-delay");
		thread.setDaemon(true);
		thread.start();
	}

	public void play(String name) {
		if (volume <= 0f) {
			return;
		}

		Sound sound = soundOf(name);
		if (sound == null) {
			return;
		}

		try {
			Clip clip = AudioSystem.getClip();
			clip.open(sound.format(), sound.data(), 0, sound.data().length);
			applyVolume(clip);
			clip.addLineListener(event -> {
				if (event.getType() == LineEvent.Type.STOP) {
					clip.close();
				}
			});
			clip.start();
		} catch (Exception e) {
			System.err.println("[SfxPlayer] Không phát được " + name + ": " + e.getMessage());		//	Máy không có thiết bị âm thanh vẫn chạy bình thường
		}
	}

	private Sound soundOf(String name) {
		synchronized (loaded) {
			return loaded.computeIfAbsent(name, this::load).orElse(null);
		}
	}

	private Optional<Sound> load(String name) {
		for (String folder : FOLDERS) {
			for (String extension : EXTENSIONS) {
				Optional<Sound> sound = readFile(folder, name + extension);
				if (sound.isPresent()) {
					return sound;
				}
			}
		}

		Supplier<byte[]> maker = synthesized.get(name);
		if (maker != null) {
			return Optional.of(new Sound(FORMAT, maker.get()));
		}

		System.err.println("[SfxPlayer] Không thấy tiếng " + name + " (đã tìm " + String.join(", ", FOLDERS) + " với đuôi " + String.join("/", EXTENSIONS) + ")");
		return Optional.empty();
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	File																											*/

	private static Optional<Sound> readFile(String folder, String fileName) {
		try (InputStream raw = open(folder, fileName)) {
			if (raw == null) {
				return Optional.empty();
			}
			try (AudioInputStream source = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
				AudioFormat pcm = pcmOf(source.getFormat());
				try (AudioInputStream in = source.getFormat().getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)
						? source : AudioSystem.getAudioInputStream(pcm, source)) {
					return Optional.of(new Sound(in.getFormat(), in.readAllBytes()));
				}
			}
		} catch (Exception e) {
			System.err.println("[SfxPlayer] Lỗi đọc " + folder + "/" + fileName + ": " + e.getMessage()
					+ ((fileName.endsWith(".mp3") || fileName.endsWith(".ogg")) ? " (cần thư viện giải mã mp3spi / vorbisspi)" : ""));
			return Optional.empty();
		}
	}

	//	Định dạng PCM 16-bit cùng tần số / số kênh với nguồn (mp3, ogg phải đổi sang PCM trước khi đưa vào Clip)
	private static AudioFormat pcmOf(AudioFormat source) {
		return new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, source.getSampleRate(), 16, source.getChannels(),
				source.getChannels() * 2, source.getSampleRate(), false);
	}

	private static InputStream open(String folder, String fileName) throws IOException {
		InputStream in = SfxPlayer.class.getResourceAsStream("/" + folder + "/" + fileName);
		if (in != null) {
			return in;
		}
		File file = new File(folder, fileName);
		return file.isFile() ? new FileInputStream(file) : null;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Volume																											*/

	private void applyVolume(Clip clip) {
		if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
			float db = (float) (20 * Math.log10(Math.max(volume, 0.0001f)));
			gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
		}
	}
}