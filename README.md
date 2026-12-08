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