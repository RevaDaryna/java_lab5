# Лабораторна робота №5. Інтероп Java 25 та Kotlin

Виконала: Рева Дарина, група ІА-43

## Опис

Двошаровий модуль: Java-частина зберігає дані, Kotlin-частина паралельно їх аналізує.

**Java** (`ua.kpi.comsys.polyglot.java`):
- `LogChunkRequest`, `LogAnalysisReport` — records, у `LogChunkRequest` є валідація в компактному конструкторі;
- `JavaServerLogRepository` — повертає чанк логів за індексом із затримкою 150–250 мс,
  або `null`, якщо сервер чи чанк невідомий;
- `package-info.java` з `@NullMarked` (JSpecify): усе в пакеті не-null за замовчуванням,
  `fetchLogChunk` позначений `@Nullable`.

**Kotlin** (`ua.kpi.comsys.polyglot.kotlin`):
- `clusterBadge()` — extension-функція для `JavaServerLogRepository`;
- `ServerTelemetryProcessor` — читає чанки паралельно через `coroutineScope` та `async`
  на диспетчері з віртуальних потоків (`newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()`),
  рахує `ERROR` і `WARN`. Якщо репозиторій повертає `null`, береться порожній рядок (`?: ""`).

**Java-клієнт** `ua.kpi.comsys.java.HybridApp` викликає Kotlin-код із Java.

## Варіант

N = 13, V = 13 mod 3 = 1 — аналітика логів серверів.

## Запуск

Потрібен JDK 25.

```bash
./gradlew test    # тести
./gradlew run     # HybridApp
```

Вивід `HybridApp`:
```
=== Java 25 - Kotlin Polyglot Interop Application ===
Extension Result: === CLUSTER: EU-WEST-COMSYS ===
Processed result: LogAnalysisReport[serverId=srv-01, totalErrors=3, totalWarnings=4, durationMs=252]
Custom range result: LogAnalysisReport[serverId=srv-02, totalErrors=1, totalWarnings=1, durationMs=220]
```
6 чанків по 150–250 мс обробились приблизно за 250 мс, тобто паралельно.

## Як Kotlin-код викликається з Java

| Механізм | Виклик із Java |
|---|---|
| extension-функція | `ExtensionsKt.clusterBadge(repo)` |
| `@JvmStatic` у `companion object` | `ServerTelemetryProcessor.create(repo)` без `.Companion` |
| `@JvmOverloads` | `analyzeLogsAsync("srv-01")` або `analyzeLogsAsync("srv-02", 0, 1)` |
| `@Throws(IOException::class)` | Java вимагає обробити `IOException` (кидається, якщо процесор закритий) |
| `future { }` | метод повертає `CompletableFuture<LogAnalysisReport>` |

Процесор реалізує `Closeable`, тому в Java його можна використовувати в try-with-resources.

## Null-safety

Kotlin компілюється з прапорцем `-Xjspecify-annotations=strict`, тому `fetchLogChunk`
у Kotlin має тип `String?`. Якщо прибрати `?: ""`, збірка падає з помилкою
`actual type is 'String?', but 'String' was expected`.

## Перевірка байткоду

```powershell
javap -v build\classes\kotlin\main\ua\kpi\comsys\polyglot\kotlin\ServerTelemetryProcessor.class | Select-String "major version"
```
Результат: `major version: 69` (Java 25).