package com.gameplay.uiux.screen.battle.menu;

import java.util.function.Consumer;
import java.util.function.Supplier;

//	Một thanh chỉnh âm lượng trong menu (nhạc, hiệu ứng...). Menu không biết gì về hệ thống âm thanh: ai tạo menu thì nối getter / setter vào
public interface VolumeControl {

	String label();

	//	Mức hiện tại, từ 0 (tắt) tới 1 (lớn nhất)
	float get();

	//	Đặt mức mới; menu đã kẹp giá trị vào 0..1
	void set(float value);

	static VolumeControl of(String label, Supplier<Float> getter, Consumer<Float> setter) {
		return new VolumeControl() {
			@Override
			public String label() {
				return label;
			}

			@Override
			public float get() {
				return getter.get();
			}

			@Override
			public void set(float value) {
				setter.accept(value);
			}
		};
	}
}