# KeySwitch — Minecraft 1.21.11

Client-side Fabric mod that converts chat keystrokes with keyboard-layout tables bundled inside the mod.

## Settings

- **Язык при T** — layout used when the normal chat is opened.
- **Язык при /** — layout used when the command chat is opened.
- **KeySwitch ON/OFF** — master switch.
- **Search** — filters the built-in layout catalogue by language/layout name or ID. The two language buttons cycle through the filtered results.

Selections are saved in `config/keyswitch.properties`.

## Built-in catalogue

The catalogue contains **568 layout profiles across 95 XKB language/layout groups**, including national and regional variants. It was generated from the XKB `evdev` layout catalogue and bundled as static Java tables. Chinese, Japanese, and Taiwanese Chinese layouts are excluded as requested.

This is a catalogue of keyboard layouts, not a list of every language spoken in the world. A language can have multiple layouts, and some languages do not have a dedicated one-key-per-character keyboard layout.

## What the input engine supports

- Physical alphanumeric/punctuation key positions are mapped to the selected layout's base layer.
- The conversion happens inside Minecraft using GLFW key codes and bundled lookup tables.
- No Windows API, JNA, system-layout switching, or runtime OS keyboard-layout lookup is used.
- The mod does not translate words or change the operating-system keyboard layout.

This simple engine does not implement dead-key composition, compose sequences, AltGr/third-level symbols, multi-key input methods, or IMEs. Therefore it cannot fully reproduce every advanced national keyboard feature. Some layouts may require those features for accented characters or complete writing-system input. Minecraft's font must also contain the glyphs for the selected script.

## Build

Requires Java 21 and Gradle. Run `gradle build` from this directory. Fabric Loom is resolved from the repositories declared in `settings.gradle`.


## Сборка на Windows

Запустите `build.bat` из корня проекта. Скрипт требует полный JDK 21 (команды `java` и `javac` должны быть доступны в `PATH`), скачивает Gradle 9.7.1 и проверяет SHA-256 официального архива перед распаковкой. Готовые JAR-файлы появятся в `build/libs`.

Если ранее использовалась повреждённая локальная установка Gradle, удалите папку `.gradle-dist` рядом с `build.bat` и запустите скрипт повторно.


## Исправление совместимости с Minecraft 1.21.11

В 1.21.11 обработчики ввода используют `KeyInput` и `CharInput`, а не прежние
сигнатуры `keyPressed(int, int, int)` и `charTyped(char, int)`. KeySwitch
перехватывает физический GLFW-код клавиши в `ChatScreen`, а преобразование
символа выполняет в `TextFieldWidget` только при открытом чате. Это позволяет
не внедряться в несуществующие старые сигнатуры методов.
