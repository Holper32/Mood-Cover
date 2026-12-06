# Проект 4. MoodCover

Генератор атмосферных PNG-изображений на основе алгоритма **fractal flame**
и идеи **Chaos Game**. Такие картинки музыкальный сервис мог бы использовать
для обложек плейлистов или экрана «сейчас играет»:

```text
mood-cover --width 1920 --height 1080 --iterations 2500 --seed 42 --output result.png
```

Сначала делается однопоточный рендерер, который по конфигу рисует изображение.
Затем многопоточная версия и benchmark, который честно показывает, насколько
она быстрее.

Главное в этом проекте — не картинки, а **многопоточность на честной задаче**.
Генерация упирается в процессор: сделать корректную однопоточную версию,
распараллелить её без гонок и, самое важное, **измерить** результат.

Статья про алгоритм: <https://flam3.com/flame_draves.pdf>

Задание разбито на три merge request'а. Делай их по очереди.

---

## Быстрый старт

```bash
./gradlew run     # запустить программу
./gradlew check   # тесты и линтеры — ровно то, что проверяет CI
```

Нужен **JDK 25 или новее**. Gradle ставить не нужно — в проекте лежит `gradlew`,
он скачает нужную версию сам.

## Где что лежит

| Файл | О чём |
|---|---|
| [TASK.md](TASK.md) | Задание: этапы MR1–MR3, обязательные тесты, баллы |
| [HELP.md](HELP.md) | Работа с шаблоном: установка, команды, IDEA, линтеры, как сдавать |

Свой код складывай в `src/main/java/academy/moodcover/`.

# MR1: Ядро генерации фрактального пламени (Fractal Flame)

Реализовано базовое функциональное ядро генератора фрактального пламени по алгоритму Скотта Дрейвса (Chaos Game) в однопоточном режиме, экспорт в PNG и набор юнит-тестов.

## Что сделано

### 1. Модели данных (`academy.moodcover.model`)
* `Point` — иммутабельная точка на плоскости `(x, y)`.
* `AffineParams` — коэффициенты аффинного преобразования $(a, b, c, d, e, f)$ и метод применения преобразования к точке.
* `RgbColor` — представление цвета в нормализованных каналах $[0.0, 1.0]$ с поддержкой линейного смешивания (`blendWith`).
* `WeightedVariation` — связка нелинейной вариации и её веса для вероятностного выбора.
* `RenderConfig` — конфигурация рендера (ширина, высота, количество итераций, `seed`, путь сохранения, списки аффинных преобразований и вариаций).

### 2. Нелинейные вариации (`academy.moodcover.variation`)
* Общий интерфейс `Variation` и 6 базовых вариаций:
    * `Linear` — тождественное преобразование.
    * `Sinusoidal` — синусоидальное преобразование $(\sin x, \sin y)$.
    * `Spherical` — сферическая инверсия с защитой от деления на ноль (`EPSILON`).
    * `Swirl` — вихревое закручивание в зависимости от $r^2$.
    * `Horseshoe` — «подкова» с проверкой на нулевой радиус.
    * `Handkerchief` — «платок» с корректным вычислением угла через `Math.atan2(x, y)`.

### 3. Движок рендеринга и экспорт (`academy.moodcover.render`)
* `FlameRender` — реализация алгоритма Chaos Game:
    * Детерминированная генерация палитры функций и случайных выборов через `Random(seed)`.
    * Фаза прогрева (`WARMUP_ITERATIONS = 20`) для выхода стартовой точки на аттрактор без записи в буфер.
    * Основной цикл итераций со взвешенным выбором вариации (метод рулетки), смешиванием цветов и проекцией координат из $[-1, 1]$ в пиксели экрана.
* `FractalBuffer` — накопление гистограммы попаданий и цвета по пикселям, логарифмическая нормализация яркости и сборка `BufferedImage`.
* `PngWriter` — создание родительских директорий и сохранение итогового изображения в формат PNG с обработкой ошибок через `UncheckedIOException`.

## 2MR — Конфигурация, CLI, пресеты и валидация

## Что сделано:

* **CLI-интерфейс (`RenderCommand` на базе Picocli):**
    * Реализована поддержка параметров `--width`, `--height`, `--iterations`, `--seed`, `--threads`, `--output`, `--preset`, `--palette`, `--functions`, `--affine-params`, `--config`.
    * Настроен стандартный вывод ошибок и кодов завершения Picocli.

* **Чтение и слияние конфигураций (`JsonLoader`, `JsonDto`, `RenderConfigService`):**
    * Добавлена десериализация JSON-конфигураций через Jackson.
    * Реализована иерархия приоритетов параметров: **флаги CLI > JSON-конфиг > значения пресета (`MoodPreset`) > базовые значения по умолчанию**.
    * Пропущенные в JSON или CLI поля автоматически заполняются значениями выбранного пресета.

* **Пресеты настроения, палитры и вариации (`MoodPreset`, `ColorPalette`, `ParamConverter`):**
    * Добавлены пресеты `chill`, `energy`, `focus`, `party` с индивидуальными размерами, количеством итераций, палитрами, весами функций и аффинными матрицами.
    * Реализованы цветовые палитры (`warm`, `cold`, `neon`, `pastel`, `mono`) и подключено окрашивание фрактала по палитре в `FlameRender`.
    * Добавлено логирование прогресса рендера через `System.Logger`.

* **Валидация входных данных (`CommonParams`):**
    * Проверка на положительные значения (`> 0`) для `width`, `height`, `iterations`, `threads`.
    * Проверка расширения `.png` у выходного файла.
    * Отклонение пустых списков функций и аффинных преобразований, неизвестных трансформаций/палитр/пресетов и синтаксически невалидного JSON с понятными сообщениями об ошибках.

# MoodCover — MR3: Многопоточность, Benchmark и бонусные возможности

## Что сделано в MR3

- **Многопоточный рендеринг (`FlameRender`):**
    - Общее количество итераций делится равномерно между заданным количеством потоков (`--threads`) с помощью `ExecutorService` (`Executors.newFixedThreadPool`).
    - Каждый поток работает с собственным экземпляром `Random(seed + workerIndex)` и пишет попадания в локальный `FractalBuffer` без блокировок и гонок данных.
    - После завершения всех задач локальные буферы детерминированно объединяются (`FractalBuffer.merge`) в единый буфер.
- **Benchmark и замер производительности (`BenchmarkRunner`, `BenchmarkHtmlFormatter`):**
    - Добавлен вывод времени выполнения рендера в миллисекундах при обычном запуске.
    - Реализован режим `--benchmark`, который прогоняет рендер на `1, 2, 4, 8` потоках, считает время выполнения и коэффициент ускорения (`speedup`), выводит Markdown-таблицу в консоль и сохраняет отчёт в HTML (`--benchmark-out`).
- **Бонусные улучшения:**
    - **Gamma correction (`FractalBuffer`):** логарифмическая нормализация яркости с гамма-коррекцией ($\gamma = 2.2$).
    - **Радиальная симметрия (`--symmetry`):** поворот точек вокруг центра `(0, 0)` на углы $\frac{2\pi s}{N}$ при отрисовке.
    - **Batch-генерация (`--count`):** генерация серии изображений (`name_1.png`, `name_2.png`, ...) за один запуск со сдвигом `seed`.

---

## Команды для запуска


## Команды для запуска

### 1. Запуск с разными пресетами настроения
```bash
./gradlew run --args="--preset chill --threads 4 -o chill.png"

./gradlew run --args="--preset energy --threads 4 -o energy.png"
```

### 2. Комбинация пресетов и цветовых палитр (`--palette`)
Доступные палитры: `warm`, `cool`, `neon`, `pastel`, `monochrome`:
```bash

./gradlew run --args="--preset energy --palette neon --threads 4 -o energy_neon.png"

./gradlew run --args="--preset focus --palette monochrome --width 1920 --height 1080 --iterations 2000000 --threads 4 -o focus_mono.png"
```

### 3. Радиальная симметрия (`--symmetry`)
```bash
./gradlew run --args="--preset chill --symmetry 3 --threads 4 -o sym_3.png"

./gradlew run --args="--preset energy --palette neon --width 1920 --height 1080 --iterations 2000000 --symmetry 5 --threads 4 --seed 42 --output docs/showcase.png"

./gradlew run --args="--preset melancholy --palette cool --width 1600 --height 1600 --iterations 2500000 --symmetry 8 --threads 4 --seed 777 -o mandala_8.png"
```

### 4. Многопоточный рендеринг и сравнение скорости (`--threads`)
```bash
./gradlew run --args="-w 1600 -h 900 -i 2000000 -s 42 -t 1 -o render_1t.png"

./gradlew run --args="-w 1600 -h 900 -i 2000000 -s 42 -t 2 -o render_2t.png"

./gradlew run --args="-w 1600 -h 900 -i 2000000 -s 42 -t 4 -o render_4t.png"

./gradlew run --args="-w 1600 -h 900 -i 2000000 -s 42 -t 8 -o render_8t.png"
```

### 5. Встроенный Benchmark и HTML-отчёт (`--benchmark`)
Прогоняет рендер на `1, 2, 4, 8` потоках, выводит таблицу времени и `Speedup` в консоль и сохраняет отчёт в HTML:
```bash
./gradlew run --args="-w 1280 -h 720 -i 1000000 --benchmark"

./gradlew run --args="--preset energy --width 1280 --height 720 --iterations 1500000 --symmetry 4 --benchmark --benchmark-out reports/benchmark_report.html"
```

### 6. Пакетная генерация серии изображений (`--count`)
Создаёт файлы `batch/pack_1.png`, `batch/pack_2.png`, ..., `batch/pack_5.png` со сдвигом `seed`:
```bash
./gradlew run --args="--preset chill --palette pastel --symmetry 4 --count 5 --threads 4 --seed 100 --output batch/pack.png"
```


### 7. Запуск через JSON-конфигурацию (`--config`)
```bash
./gradlew run --args="--config config.json"

./gradlew run --args="--config config.json --threads 8 --symmetry 4 --output override.png"
```


