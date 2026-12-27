# Aura Trainer: сборка и запуск

## Файлы
**Созданы:** `src/main/java/com/example/auratrainer/` — MainMod, AuraTrainer, AuraConfig, FriendManager,
FriendsCommand, GuiKillAuraSettings, GuiFriendsScreen, AuraSlider, KeyBindings, HudRenderer (.java); INSTRUCTIONS.md.

**Изменены относительно шаблона:** `build.gradle.kts` (убраны mixins, DevAuth, access transformer),
`gradle.properties`, `settings.gradle.kts`, `src/main/resources/mcmod.info`, `.github/workflows/build.yml`.

**Без изменений:** gradlew, gradlew.bat, gradle/wrapper/, log4j2.xml, .gitignore, .gitattributes, LICENSE.

## Загрузка (проще всего — новый пустой репозиторий)
1. GitHub → New repository, без README и .gitignore.
2. Распакуйте ZIP. Откройте папку `aura-trainer`.
3. На странице репозитория нажмите «uploading an existing file» и перетащите **содержимое** папки (не её саму).
4. Commit changes.
5. Проверьте, что появилась папка `.github`. Если нет (на macOS она скрыта): Add file → Create new file,
   имя `.github/workflows/build.yml`, вставьте текст файла из архива.

## Вариант с Fork
1. Откройте https://github.com/nea89o/Forge1.8.9Template → Fork. **Не переименовывайте репозиторий**,
   иначе workflow `init.yml` перепишет пакеты и modid.
2. Во вкладке Actions включите workflows.
3. Удалите: `src/main/java/com/example/ExampleMod.java`, папки `com/example/init` и `com/example/mixin`,
   `src/main/resources/mixins.examplemod.json`, `src/main/resources/accesstransformer.cfg`,
   `.github/workflows/init.yml`.
4. Загрузите содержимое папки `aura-trainer` с заменой файлов.

## GitHub Actions и JAR
1. Вкладка Actions → Build Mod. Сборка стартует после push; вручную — кнопка Run workflow.
2. Дождитесь зелёной галочки и откройте этот запуск.
3. Внизу, в Artifacts, скачайте `mod-jar` (это ZIP, внутри `auratrainer-1.0.0.jar`).
4. Положите JAR в `.minecraft/mods` профиля Forge 1.8.9 (11.15.1.2318).

Если сборка красная — пришлите лог шага Build.

## Управление
- R — режим вкл/выкл (одиночная игра и мультиплеер).
- Правый Shift — настройки.
- `/friends add|remove|list|clear <имя>` — имя моба или его бирки. `/friends add zombie` исключит всех зомби без бирки
  (имя зависит от языка игры).

## Технические особенности
- `FMLPaths` в 1.8.9 не существует: папка config берётся из `event.getModConfigurationDirectory()`.
- В workflow добавлена Java 17: ей запускаются Gradle и Loom шаблона, Java 8 компилирует мод.
- Режим является клиентским: не требует установки мода на сервере. Наведение обрабатывает сущности, загруженные клиентом.
- По вашему алгоритму шаг сначала ограничивается, потом умножается на Smoothing. Поэтому по умолчанию
  поворот не быстрее 6.0 × 0.15 = 0.9° за тик по yaw и 0.45° по pitch.
  Хотите быстрее — увеличьте Smoothing.

## Исправления после повторной проверки
- `KeyBindings.java`: клавиши работают и после переназначения на кнопку мыши.

## Что проверено и что нет
- `./gradlew build --no-daemon` запускался, но **не прошёл дальше скачивания Gradle**: нет доступа к services.gradle.org.
- Типы проверены `javac --release 8` по исходникам Minecraft 1.8.9 (MCP 9.18) и Forge 1.8.9:
  в файлах мода ошибок нет. Это не полная сборка.
- Не проверено: сборка Loom с mappings stable_22, remap JAR, запуск workflow и работа мода в игре.


## Исправления поддержки мультиплеера
- Убрана проверка `mc.isSingleplayer()` и сообщение об ограничении одиночной игры.
- Выбор целей больше не исключает `EntityPlayer`: игроки и мобы обрабатываются как `EntityLivingBase`.
- Собственный игрок исключается сравнением `entity == player`; мёртвые сущности и друзья по-прежнему исключаются.
- Обработчики клиентских тиков, клавиш и сетевых событий зарегистрированы на FML event bus; обработчик выгрузки мира — на Forge event bus.


## Обновление скорости наведения и атаки

- Частота атак по умолчанию: 13 CPS (атаки выполняются клиентским тик-обработчиком).
- Максимальный шаг наведения по yaw и pitch: 20 градусов за тик.
- Сглаживание по умолчанию: 1.0 (без дополнительного замедления поворота).
- При первом запуске новой версии старый конфиг автоматически обновляется для новых параметров наведения; остальные пользовательские настройки сохраняются.


### Выбор целей

Текущая версия выбирает только других игроков (`EntityPlayer`). Мобы и прочие сущности не являются целями. Игрок, использующий мод, мёртвые игроки и игроки из списка друзей исключаются.
