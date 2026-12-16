# LotexCore (Fabric, Minecraft 1.21.4)

Меню — **Right Shift**. ЛКМ по модулю — вкл/выкл, ПКМ — сменить режим. Настройки сохраняются в `config/lotexcore.json`.

## Сборка
Нужны JDK 21 и доступ к maven.fabricmc.net.
```
gradle wrapper --gradle-version 8.12   # один раз
./gradlew build                        # jar будет в build/libs/lotexcore-1.0.0.jar
./gradlew runClient                    # запуск для теста
```
Положите jar в `.minecraft/mods` вместе с Fabric Loader 0.16+ и Fabric API для 1.21.4.

## Модули
**Visuals:** Swing Animation (Smooth/Slash/Spin/Poke/Whip), Custom Sky (Clouds/Space/Nebula), Kill Effect (Lotex/Soul/Blood),
Combat Hitbox (Players/All), Time Changer, Full Bright, Zoom (клавиша C).
**HUD:** Watermark, Potions, Armor HUD, Coordinates, Keystrokes + CPS, Target HUD.
**Utilities:** Optimization (Balanced/Max FPS), Auto Sprint.

## Где что лежит
- `render/SkyRenderer.java` + `mixin/WorldRendererMixin.java` — небо; текстуры в `assets/lotexcore/textures/sky/`
- `fx/KillEffect.java` — последовательность частиц по вашему видео
- `hud/Hud.java`, `gui/ClickGui.java` — интерфейс

## Сборка без установки (GitHub)
1. Создайте приватный репозиторий на github.com и загрузите в него все файлы проекта (включая папку `.github`).
2. Откройте вкладку **Actions** → **Build LotexCore** → дождитесь зелёной галочки (2–4 минуты).
3. Внутри запуска скачайте **LotexCore-jar**, распакуйте и положите `lotexcore-1.0.0.jar` в `.minecraft/mods`.
