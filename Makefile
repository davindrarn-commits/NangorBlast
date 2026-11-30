# Nangor Blast - Makefile (membungkus Gradle)
# Gradle `run` tidak meneruskan terminal asli, jadi game dijalankan lewat
# skrip hasil `installDist` agar input keyboard real-time bekerja.

GRADLE := $(shell if [ -x ./gradlew ]; then echo ./gradlew; else echo gradle; fi)
APP    := build/install/NangorBlast/bin/NangorBlast

.PHONY: build run clean

build:
	$(GRADLE) installDist

run: build
	./$(APP)

clean:
	$(GRADLE) clean
