# 🎮 Tetris

### JavaFX Desktop Game

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-blue)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.8%2B-C71A36?logo=apachemaven)](https://maven.apache.org/)
[![Status](https://img.shields.io/badge/Status-Completed-success)]()

**Домашнее задание №2** · Дисциплина «Языки и методы программирования» · Вариант 9

Классическая игра «Тетрис», реализованная на Java с использованием JavaFX. Проект демонстрирует принципы разделения игровой логики, пользовательского интерфейса, обработки событий и хранения результатов.

**Автор:** Очеретянский Александр Сергеевич

---

## 📑 Contents

- [About](#-about)
- [Tech Stack](#-tech-stack)
- [Gameplay](#-gameplay)
- [Controls](#-controls)
- [Game States](#-game-states)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Results Storage](#-results-storage)
- [Sound Effects](#-sound-effects)
- [Installation & Launch](#-installation--launch)
- [Testing](#-testing)
- [Screenshots](#-screenshots)

---

## 💡 About

Tetris — реализация классической головоломки, в которой игрок управляет падающими фигурами и старается заполнять горизонтальные линии игрового поля.

**Основные возможности:**

- Семь классических типов фигур: I, O, T, S, Z, J, L.
- Перемещение и поворот фигур.
- Ускоренное падение.
- Автоматическое удаление заполненных линий.
- Подсчёт очков.
- Система игровых состояний.
- Пауза и продолжение игры.
- Сохранение результатов завершённых партий.
- Звуковой сигнал при окончании игры.

---

## ⚙️ Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | JDK 21 | Основной язык программирования |
| JavaFX | 21.0.5 | Графический интерфейс |
| Maven | 3.8+ | Сборка и управление зависимостями |
| JUnit | Согласно pom.xml | Автоматизированные проверки |

JavaFX подключается через Maven. Отдельная установка JavaFX не требуется.

---

## 🎯 Gameplay

**Размер игрового поля:** 10 × 20 ячеек.

**Типы фигур:**

`I` · `O` · `T` · `S` · `Z` · `J` · `L`

### Scoring System

| Событие | Начисление |
|---|---:|
| Удаление одной линии | 100 очков |
| Одновременное удаление нескольких линий | 100 × количество линий |

Заполненные горизонтальные линии автоматически удаляются, а расположенные выше блоки смещаются вниз.

Игра завершается, если новая фигура не может быть размещена в стартовой позиции.

---

## 🎮 Controls

| Key | Action |
|---|---|
| ← | Перемещение влево |
| → | Перемещение вправо |
| ↑ | Поворот фигуры на 90° |
| ↓ | Ускоренное падение |
| P | Пауза / продолжение |

Для управления паузой также предусмотрена кнопка в интерфейсе.

---

## 🔄 Game States

Приложение поддерживает четыре игровых состояния:

| State | Description |
|---|---|
| Waiting | Ожидание начала игры |
| Playing | Активный игровой процесс |
| Paused | Игра приостановлена |
| Game Over | Завершение игровой партии |

Во время паузы игровая модель не изменяется, а игровые команды не обрабатываются.

---

## 🏗️ Architecture

Проект построен с разделением ответственности между основными компонентами.

| Component | Responsibility |
|---|---|
| `Main` | Запуск JavaFX-приложения |
| `model` | Игровая логика, фигуры и состояние игры |
| `view` | Отображение игрового интерфейса |
| `controller` | Обработка пользовательских команд, таймер и управление состояниями |
| `storage` | Сохранение результатов и воспроизведение звука |

Такое разделение позволяет изолировать игровую логику от графического интерфейса и операций ввода-вывода.

---

## 📁 Project Structure

```text
Tetris/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ru/hw2/tetris/
│   │   │       ├── Main.java
│   │   │       │
│   │   │       ├── model/
│   │   │       │   ├── GameModel.java
│   │   │       │   ├── Piece.java
│   │   │       │   ├── Tetromino.java
│   │   │       │   └── GameState.java
│   │   │       │
│   │   │       ├── view/
│   │   │       │   └── GameView.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   └── GameController.java
│   │   │       │
│   │   │       └── storage/
│   │   │           ├── ResultStorage.java
│   │   │           └── SoundPlayer.java
│   │   │
│   │   └── resources/
│   │       └── sounds/
│   │           └── gameover.wav
│   │
│   └── test/
│       └── java/
│           └── ... (tests)
│
├── data/
│   ├── results.txt
│   └── results.example.txt
│
├── screenshots/
│
├── pom.xml
└── README.md
```

---

## 💾 Results Storage

Результаты завершённых партий сохраняются в файл:

`data/results.txt`

**Особенности реализации:**

- Кодировка UTF-8.
- Новые результаты добавляются в конец файла.
- Файл создаётся автоматически при отсутствии.
- Используются относительные пути.
- Каждая завершённая партия создаёт одну запись.

**Пример записи:**

```text
05.12.2026 09:43 Score: 1100 Game: Tetris Result: GameOver
```

**Важные особенности:**

- Незавершённые партии не сохраняются.
- Закрытие окна не создаёт запись.
- Запуск новой игры до завершения предыдущей не создаёт запись.
- При ошибке сохранения на экране завершения отображается соответствующее сообщение и итог партии.

Пример файла с результатами находится в `data/results.example.txt`.

---

## 🔊 Sound Effects

Для звукового сопровождения используется `AudioClip` из JavaFX.

**Звуковой ресурс:**

```text
src/main/resources/sounds/gameover.wav
```

При завершении игровой партии воспроизводится короткий звуковой сигнал.

Если ресурс недоступен, приложение показывает предупреждение на экране завершения. Работа игры при этом не нарушается.

---

## 🚀 Installation & Launch

### Requirements

- JDK 21
- Maven 3.8+

### 1. Open project

Открой корневую папку проекта, содержащую `pom.xml`.

### 2. Run application

Выполни команду:

```bash
mvn javafx:run
```

### 3. Run tests

Для запуска автоматизированных проверок:

```bash
mvn test
```

### IntelliJ IDEA

1. Выбери `File → Open`.
2. Открой папку проекта.
3. Дождись загрузки Maven-зависимостей.
4. Открой Maven-панель.
5. Перейди в `tetris → Plugins → javafx → javafx:run`.

> Приложение использует относительные пути. При запуске команды из корневой папки проекта результаты находятся в `data/results.txt` рядом с `pom.xml`.

---

## 🧪 Testing

Для проверки проекта предусмотрены автоматизированные тесты, охватывающие:

- Игровую модель.
- Основные игровые механики.
- Запись результатов.

Запуск всех тестов:

```bash
mvn test
```

---

## 📸 Screenshots

*Take a look at the game interface and its main gameplay states.*

| 🏠 Main Menu | 🕹️ Gameplay |
|:---:|:---:|
| ![Main Menu](screenshots/main-menu.webp) | ![Gameplay](screenshots/gameplay.webp) |
| ⏸️ Pause Screen | 🏆 Game Over |
| ![Pause Screen](screenshots/pause.webp) | ![Game Over](screenshots/game-over.webp) |

---

## 👨‍💻 Author

**Очеретянский Александр Сергеевич**

Java Developer · Applied Informatics Student

---

<p align="center">
  <i>Built with Java ☕ and JavaFX.</i>
  <br>
  <sub>Educational project · Programming Languages and Methods · Variant 9</sub>
</p>
