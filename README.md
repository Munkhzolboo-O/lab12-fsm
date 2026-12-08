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

