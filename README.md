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