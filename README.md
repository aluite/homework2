# Домашнее задание 2 — «Тетрис» (JavaFX)

Дисциплина: «Языки и методы программирования». Вариант 9 — **Тетрис**.
Автор: Очеретянский Александр Сергеевич.

## Версии
- JDK 21
- JavaFX 21.0.5 (подключается через Maven, отдельная установка не нужна)
- Maven 3.8+

## Запуск
Из корневой папки проекта (там, где лежит `pom.xml`):

```
mvn javafx:run
```

Проверки (модель и запись результата):

```
mvn test
```

### Запуск из IDE (IntelliJ IDEA)
1. File → Open → выбрать папку проекта с `pom.xml`, дождаться загрузки Maven-зависимостей.
2. Открыть Maven-панель → `tetris` → Plugins → `javafx` → `javafx:run`.

Абсолютные пути к файлам не используются.

## Правила и управление
- Поле 10 столбцов × 20 строк, семь фигур: I, O, T, S, Z, J, L.
- ← / → — сдвиг, ↑ — поворот на 90°, ↓ — ускоренное падение, P (или кнопка) — пауза.
- Заполненные горизонтальные линии удаляются: 100 очков за линию, за k линий одновременно — 100×k.
- Партия заканчивается, если новая фигура не помещается в стартовую позицию.
- Состояния: ожидание, игра, пауза, завершено. На паузе модель не меняется, игровые команды не действуют.

## Результаты
- После каждой **завершённой** партии в конец файла `data/results.txt` добавляется одна строка (UTF-8), например:
  `05.12.2026 09:43 Score: 1100 Game: Tetris Result: GameOver`
- Файл находится в подкаталоге `data` **рабочей папки** приложения (при запуске `mvn javafx:run` из корня проекта — `data/results.txt` рядом с `pom.xml`). Если файла нет, он создаётся.
- Закрытие окна или «Новая игра» во время незавершённой партии запись не создают.
- Если запись невозможна, на экране завершения показывается сообщение об ошибке и итог партии; об успешном сохранении в этом случае не сообщается.
- Пример файла: `data/results.example.txt`.

## Звук
Короткий сигнал при окончании игры: `src/main/resources/sounds/gameover.wav`, загружается из ресурсов через `AudioClip`. Если ресурс недоступен, на экране завершения показывается предупреждение, игра продолжает работать.

## Структура
```
src/main/java/ru/hw2/tetris/
  Main.java                    запуск JavaFX
  model/   GameModel, Piece, Tetromino, GameState    правила и состояние (без JavaFX)
  view/    GameView                                  отображение
  controller/ GameController                         команды, таймер, переходы состояний
  storage/ ResultStorage, SoundPlayer                запись результата и звук
src/main/resources/sounds/gameover.wav
src/test/java/...                                    проверки модели и записи результата
```

## 🎮 Screenshots

\<p align="center">   \<i>A look inside the game — from the main menu to the final score.\</i> \</p>

\<table>   \<tr>     \<td width="50%">       \<p align="center">\<b>🏠 Main Menu\</b>\</p>       \<img src="screenshots/main-menu.webp" width="100%" alt="Tetris Main Menu"/>     \</td>     \<td width="50%">       \<p align="center">\<b>🕹️ Gameplay\</b>\</p>       \<img src="screenshots/gameplay.webp" width="100%" alt="Tetris Gameplay"/>     \</td>   \</tr>   \<tr>     \<td width="50%">       \<p align="center">\<b>⏸️ Pause Screen\</b>\</p>       \<img src="screenshots/pause.webp" width="100%" alt="Tetris Pause"/>     \</td>     \<td width="50%">       \<p align="center">\<b>🏆 Game Over\</b>\</p>       \<img src="screenshots/game-over.webp" width="100%" alt="Tetris Game Over"/>     \</td>   \</tr> \</table>

