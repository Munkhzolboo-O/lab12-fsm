# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Оюутан:** Oyunsuren Munkhzolboo
**Оюутны код:** B210910878

## 1. Ажлын орчин

```text
openjdk version "17.0.20.1" 2026-08-18 LTS
OpenJDK Runtime Environment Microsoft-14940689 (build 17.0.20.1+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-14940689 (build 17.0.20.1+1-LTS, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\maven\apache-maven-3.9.16
Java version: 17.0.20.1, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## 2. Хэсэг A — FSM загвар

```mermaid
stateDiagram-v2
    [*] --> IDLE : constructor [n > 0]
    [*] --> SOLD_OUT : constructor [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignore (false)
    IDLE --> IDLE : turnCrank / ignore (false)
    IDLE --> IDLE : refill [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / reject coin (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false (true)
    READY --> READY : refill [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / reject coin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignore (false)
    SOLD_OUT --> IDLE : refill [n > 0] / gumballs+=n (true)
```

Нийт 3 төлөв, 13 үндсэн шилжилт, 2 эхлэлийн шилжилттэй.
refill(n <= 0) үед false буцааж, төлөв болон үлдэгдлийг өөрчлөхгүй.

### Инвариантууд

- I1: gumballs >= 0
- I2: (state == SOLD_OUT) == (gumballs == 0)
- I3: hasCoin == (state == READY)


## 3. Хэсэг B — Шилжилтийн тест

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | Эхлэл | constructor | n > 0 | IDLE | initial_idle |
| 2 | Эхлэл | constructor | n == 0 | SOLD_OUT | initial_soldOut |
| 3 | IDLE | insertCoin | - | READY | idle_insertCoin_ready |
| 4 | IDLE | ejectCoin | - | IDLE | idle_ejectCoin_idle |
| 5 | IDLE | turnCrank | - | IDLE | idle_turnCrank_idle |
| 6 | IDLE | refill | n > 0 | IDLE | idle_refill_idle |
| 7 | READY | insertCoin | - | READY | ready_insertCoin_ready |
| 8 | READY | ejectCoin | - | IDLE | ready_ejectCoin_idle |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_idle |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_soldOut |
| 11 | READY | refill | n > 0 | READY | ready_refill_ready |
| 12 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOut_insertCoin_soldOut |
| 13 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOut_ejectCoin_soldOut |
| 14 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOut_turnCrank_soldOut |
| 15 | SOLD_OUT | refill | n > 0 | IDLE | soldOut_refill_idle |
| Нэмэлт | Дурын | refill | n <= 0 | Өөрчлөлтгүй | Тусдаа тест хийгээгүй |

### Тестийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| Үндсэн шилжилт | 13/13 |
| Эхлэлийн шилжилт | 2/2 |
| Tests run | 15 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Exit code | 0 |

BUILD SUCCESS

Нотолгоо: results/mvn-test-B.txt

Бүх 13 үндсэн шилжилт болон 2 эхлэлийн шилжилтийг тусдаа тестээр шалгасан.
Тестүүд нь очих төлөв, буцаах утга, бохины үлдэгдэл болон гаргасан бохины тоо зөв байгааг баталсан.
Гэвч hasCoin талбарыг шалгаагүй тул бүх инвариант хангагдсан эсэхийг баталж чадахгүй.


## 4. Хэсэг C — Mini bounded model checker

ExplorerTest нь 4 event, 3 эхлэлийн утга (0, 1, 3),
0-5 хүртэлх гүнтэй бүх боломжит дарааллыг шалгана.

Нийт дараалал = 3 × (1 + 4 + 16 + 64 + 256 + 1024) = 4095.

### Checker-ийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| Checked sequences | 4095 |
| Violating sequences | 196 |
| Tests run | 1 |
| Failures | 1 |
| Exit code | 1 |

BUILD FAILURE

Нотолгоо: results/checker-bug.txt

### Хамгийн богино сөрөг жишээ

- Эхний бохины тоо: 1
- Дараалал: insertCoin -> turnCrank
- Зөрчигдсөн инвариант: I3
- Эцсийн төлөв: SOLD_OUT
- hasCoin: true (false байх ёстой)

Сүүлийн бохийг гаргахад машин SOLD_OUT төлөвт шилжсэн боловч
hasCoin талбар false болж өөрчлөгдөөгүй байна.

Хэсэг B-ийн ready_turnCrank_soldOut тест нь төлөв, буцаах утга,
бохины үлдэгдэл болон гаргасан бохины тоог шалгасан боловч
hasCoin талбарыг шалгаагүй учраас алдааг илрүүлээгүй.

Checker нь бүх богино дараалал дээр инвариантуудыг шалгаснаар
энэ алдааг илрүүлсэн. Гүнийг 0-ээс 5 хүртэл өсгөж хайсан тул
эхний олдсон сөрөг жишээ хамгийн богино байна.


## 5. Хэсэг D — Алдааг засах ба дахин баталгаажуулах

### D1 — Регресс тест

regression_lastGumballClearsCoin тестээр checker-ийн олсон
хамгийн богино сөрөг жишээг дахин гүйцэтгэсэн.

Засварын өмнөх үр дүн:

- Tests run: 16
- Failures: 1
- Errors: 0
- Exit code: 1
- BUILD FAILURE

SOLD_OUT төлөвт hasCoin нь false байх ёстой боловч true байсан.

Нотолгоо: results/mvn-test-regression-red.txt

### D2 — Кодын засвар

turnCrank() методын SOLD_OUT төлөвт шилжих хэсэгт
hasCoin = false; мөрийг нэмсэн.

```diff
 } else {
+    hasCoin = false;
     state = State.SOLD_OUT;
 }
```

### Засварын дараах үр дүн

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Регресс тест | FAIL | PASS |
| Checker exit code | 1 | 0 |

### Эцсийн тестийн үр дүн

| Үзүүлэлт | Үр дүн |
|---|---:|
| GumballMachineTest | 16 |
| ExplorerTest | 1 |
| Tests run | 17 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Exit code | 0 |

BUILD SUCCESS

Нотолгоо:

- results/checker-clean.txt
- results/mvn-test-final.txt

### Баталгаажуулалтын хязгаарлалт

Гүн 5 хүртэл зөрчилгүй байгаа нь программ бүрэн алдаагүй гэсэн
баталгаа биш юм.
Checker нь зөвхөн сонгосон 4 event, 3 эхлэлийн утга болон
5 хүртэлх урттай дарааллыг шалгасан.
Илүү урт дараалал, бусад оролтын утга болон шалгаагүй
шинж чанарт алдаа байх боломжтой.

## 6. Дүгнэлт

Энэхүү лабораторийн ажлаар FSM загварт суурилсан тест болон
хязгаарлагдмал гүнтэй model checker хэрэгжүүлсэн.
Загвараас тест гаргаснаар 13 үндсэн шилжилт болон 2 эхлэлийн
шилжилтийг бүрэн хамруулсан.
Гэвч шилжилтийн бүх тест амжилттай болсон ч hasCoin талбарын
алдаа илрээгүй.
Model checker нь 4095 дарааллыг шалгаж, I3 инвариантыг
зөрчсөн 196 дарааллыг илрүүлсэн.
Хамгийн богино сөрөг жишээг регресс тест болгон нэмснээр
алдааг дахин үүсгэж, засварыг баталгаажуулсан.
Засварын дараа бүх 17 тест амжилттай болж, шалгасан
дарааллуудад инвариантын зөрчил илрээгүй.
TLA+ зэрэг формаль загварчлалын хэрэгсэл нь Хэсэг C-ийн
санааг өргөжүүлж, илүү нарийн системийн төлөв, шилжилт болон
шинж чанарыг системтэйгээр шалгах боломж олгодог.
Иймээс загварт суурилсан тест болон инвариантын шалгалтыг
хослуулан ашиглах нь программын найдвартай байдлыг нэмэгдүүлдэг.


