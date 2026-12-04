ifeq ($(OS),Windows_NT)
  ifeq ($(shell echo %OS%),Windows_NT)
    GRADLE := .\gradlew.bat
    APP    := build\install\NangorBlast\bin\NangorBlast.bat
  else
    GRADLE := sh ./gradlew
    APP    := ./build/install/NangorBlast/bin/NangorBlast
  endif
else
  GRADLE := sh ./gradlew
  APP    := ./build/install/NangorBlast/bin/NangorBlast
endif

.PHONY: build run run-gui clean

build:
	$(GRADLE) installDist

run: build
	$(APP)

run-gui: build
	$(APP) --gui

clean:
	$(GRADLE) clean