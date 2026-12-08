# Лаборатори №12 — Загварт суурилсан тест

**Овог нэр:*Х.Цогтбаяр*
**Оюутны код:*B232270072*
**Хичээл:** F.CSA313

## Зорилго

Бохь зарагч машины төлөвийн загварыг боловсруулах,
шилжилтийн 100% хамралттай тест бичих, bounded model
checker ашиглан инвариантуудыг шалгах.

## Ажлын орчин

### Java

```text
$ java -version
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
```

### Maven

```text
$ mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.118+deb13-amd64", arch: "amd64", family: "unix"
```

## Хэсэг A. FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignore (false)
    IDLE --> IDLE : turnCrank / ignore (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / return extra coin (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / return coin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignore (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

### Төлөвүүд

- IDLE — Зоос хийгээгүй, бохь байгаа.
- READY — Зоос хийсэн, бохь авах боломжтой.
- SOLD_OUT — Бохь дууссан.

### Инвариантууд

- I1: gumballs >= 0
- I2: state == SOLD_OUT <=> gumballs == 0
- I3: hasCoin == true <=> state == READY

## Хэсэг B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | Start | Constructor | n > 0 | IDLE | initialIdle |
| 2 | Start | Constructor | n == 0 | SOLD_OUT | initialSoldOut |
| 3 | IDLE | insertCoin | - | READY | idleInsertCoin |
| 4 | IDLE | ejectCoin | - | IDLE | idleEjectCoin |
| 5 | IDLE | turnCrank | - | IDLE | idleTurnCrank |
| 6 | IDLE | refill(n) | n > 0 | IDLE | idleRefill |
| 7 | READY | insertCoin | - | READY | readyInsertCoin |
| 8 | READY | ejectCoin | - | IDLE | readyEjectCoin |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankToIdle |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankToSoldOut |
| 11 | READY | refill(n) | n > 0 | READY | readyRefill |
| 12 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOutInsertCoin |
| 13 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOutEjectCoin |
| 14 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOutTurnCrank |
| 15 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOutRefill |
| 16 | Дурын | refill(n) | n <= 0 | Өөрчлөлтгүй | invalidRefill |

### Тестийн үр дүн

- Tests run: 16
- Failures: 0
- Errors: 0
- Transition coverage: 13/13 = 100%

Тестийн гаралт: [mvn-test-B.txt](results/mvn-test-B.txt)

### Юуг баталсан, юуг баталж чадаагүй вэ?

Шилжилтийн тестүүд нь FSM загварын бүх 13 үндсэн
шилжилтийн очих төлөв, буцаах утга болон бохины
үлдэгдлийг сонгосон оролтууд дээр шалгасан.

Гэвч шилжилтийн 100% хамралт нь бүх боломжит үйлдлийн
дараалал зөв ажиллахыг батлахгүй.

Мөн эдгээр тестэд hasCoin талбарыг тусад нь
шалгаагүй тул бүх инвариант хангагдсан гэж
дүгнэх боломжгүй.

## Хэсэг C. Mini bounded model checker

Model checker нь insertCoin, ejectCoin, turnCrank,
refill(2) гэсэн дөрвөн үйлдлийн боломжит бүх дарааллыг
0-5 гүнд, 0, 1, 3 гэсэн эхлэлийн утгууд дээр шалгасан.

### Checker-ийн үр дүн

- Checked sequences: 4095
- Violating sequences: 196
- Non-violating sequences: 3899
- Tests run: 1
- Failures: 1
- BUILD FAILURE

Гаралт: [checker-bug.txt](results/checker-bug.txt)

### Хамгийн богино сөрөг жишээ

```text
Initial gumballs: 1
Depth: 2
Sequence: [insertCoin, turnCrank]
Broken invariants: [I3]
State: SOLD_OUT
Gumballs: 0
Has coin: true
```

Нэг бохьтой машинд зоос хийж, бариулыг эргүүлэхэд
сүүлийн бохь гарч SOLD_OUT төлөвт шилжсэн боловч
hasCoin талбар true хэвээр үлдсэн.

Энэ нь I3 буюу hasCoin == true зөвхөн READY төлөвт
байх ёстой гэсэн инвариантыг зөрчиж байна.

### B хэсгийн тест яагаад алдааг илрүүлээгүй вэ?

readyTurnCrankToSoldOut тест нь очих төлөв, буцаах
утга, бохины үлдэгдэл болон гаргасан бохины тоог
шалгасан боловч hasCoin талбарыг шалгаагүй.

Иймээс шилжилтийн хамралт 100% байсан ч I3 инвариантын
зөрчлийг илрүүлээгүй. Model checker бүх боломжит богино
дарааллын эцсийн төлөв дээр инвариантуудыг шалгаснаар
уг алдааг илрүүлсэн.

## Хэсэг D. Алдааг засах ба дахин баталгаажуулах

### D1. Regression test

Checker-ийн илрүүлсэн хамгийн богино сөрөг жишээнд
үндэслэн regressionLastGumballClearsCoin тестийг бичсэн.

Засварын өмнөх үр дүн:

- Tests run: 17
- Failures: 1
- Errors: 0
- Skipped: 0
- BUILD FAILURE

hasCoin() нь false байх ёстой боловч true байсан
тул regression test унасан.

Гаралт: [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

### D2. Алдааны засвар

turnCrank() методын hasCoin = false үйлдэл зөвхөн
gumballs > 0 нөхцөлд ажиллаж байсан.

Сүүлийн бохь гарахад SOLD_OUT төлөвт шилжсэн боловч
hasCoin талбар true хэвээр үлдэж, I3 инвариантыг
зөрчиж байсан.

Үүнийг засахын тулд hasCoin = false мөрийг
if нөхцөлийн гадна байрлуулсан.

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
         }
```

### Засварын дараах checker-ийн үр дүн

```text
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample:
None
```

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Regression test | FAIL | PASS |
| Model checker | FAIL | PASS |

### Эцсийн тестийн үр дүн

- GumballMachineTest: 17
- ExplorerTest: 1
- Tests run: 18
- Failures: 0
- Errors: 0
- Skipped: 0
- Total time: 2.625 s
- BUILD SUCCESS

Гаралтын файлууд:

- [checker-clean.txt](results/checker-clean.txt)
- [mvn-test-final.txt](results/mvn-test-final.txt)

### Bounded model checker бүрэн баталгаа мөн үү?

Гүн 5 хүртэл зөрчилгүй байгаа нь программ бүх боломжит
нөхцөлд алдаагүй гэсэн бүрэн баталгаа биш юм.
Checker нь зөвхөн 0, 1, 3 гэсэн эхлэлийн утгууд,
дөрвөн үйлдэл болон тав хүртэлх урттай дарааллыг шалгасан.
Илүү урт дараалал болон бусад оролтын утгуудад
алдаа байх боломжтой.

## Дүгнэлт

Энэ лабораториор бохь зарагч машины FSM загварыг
боловсруулж, бүх 13 үндсэн шилжилтийг тестэлсэн.
Загварт суурилсан тест нь шилжилт бүрийн хүлээгдэж
буй үр дүнг системтэй шалгах боломж олгосон.
Гэвч шилжилтийн 100 хувийн хамралттай байсан ч
hasCoin талбарын алдааг илрүүлж чадаагүй.
Model checker ашиглан 4095 боломжит дарааллыг шалгаж,
196 зөрчилтэй дарааллыг илрүүлсэн.
Хамгийн богино сөрөг жишээнд үндэслэн regression test
бичиж, алдааг зассаны дараа бүх 18 тест амжилттай ажилласан.
Загварт суурилсан тест болон инвариант шалгалт нь
бие биеэ нөхдөг боловч хязгаарлагдмал шалгалт нь
программ бүрэн алдаагүйг батлахгүй.
TLA+ болон TLC model checker нь системийг формал
загвараар тодорхойлж, төлөвийн орон зай болон
инвариантуудыг шалгах замаар энэ лабораторийн
model checking хэсгийг илүү өргөн хүрээнд хэрэгжүүлдэг.