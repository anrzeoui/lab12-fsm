# Лаборатори №12 — Загварт суурилсан тест ба bounded model checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)  
**Оюутан:** Ө. Анар  
**Оюутны код:** B242270129  
**Систем:** `GumballMachine` — `IDLE`, `READY`, `SOLD_OUT` FSM

## Ажлын орчин — бодит тушаалын гаралт

```text
$ java -version
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment (build 21.0.12.1+1-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.12.1+1-1-deb13u1-Debian, mixed mode, sharing)

$ mvn -version
[1mApache Maven 3.9.9[m
Maven home: /usr/share/maven
Java version: 21.0.12.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.113+deb13-amd64", arch: "amd64", family: "unix"
```

## Хэсэг A — Төлөвийн машины спецификаци ба Mermaid FSM

Машинд `IDLE` (зоосгүй), `READY` (зоос орсон), `SOLD_OUT` (бараа 0) гэсэн **3 төлөв** бий. Дараах диаграмд анхны төлөв тогтоох **2**, үндсэн үйлдлийн **13** шилжилтийг guard болон үр дүнтэй нь дүрслэв. Диаграм нь хэрэгжүүлэлтийн алдааг бус, `GumballMachine.java`-ийн толгой дахь **зөв байх ёстой загварыг** дүрсэлнэ.

```mermaid
stateDiagram-v2
    [*] --> IDLE: GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT: GumballMachine(n) [n == 0]

    IDLE --> READY: insertCoin / hasCoin=true; true
    IDLE --> IDLE: ejectCoin / ignored; false
    IDLE --> IDLE: turnCrank / ignored; false
    IDLE --> IDLE: refill(n) [n > 0] / gumballs += n; true

    READY --> READY: insertCoin / extra coin returned; false
    READY --> IDLE: ejectCoin / hasCoin=false; true
    READY --> IDLE: turnCrank [gumballs > 1] / dispense; hasCoin=false; true
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / dispense; hasCoin=false; true
    READY --> READY: refill(n) [n > 0] / gumballs += n; true

    SOLD_OUT --> SOLD_OUT: insertCoin / coin returned; false
    SOLD_OUT --> SOLD_OUT: ejectCoin / ignored; false
    SOLD_OUT --> SOLD_OUT: turnCrank / ignored; false
    SOLD_OUT --> IDLE: refill(n) [n > 0] / gumballs += n; true

    note right of SOLD_OUT
        refill(n) with n <= 0 is ignored
        in ALL THREE states (returns false).
        It leaves stock and coin unchanged.
    end note
```

**Тоо:** `IDLE`-аас 4, `READY`-аас 5 (`turnCrank` хоёр guard-тай), `SOLD_OUT`-оос 4 үндсэн шилжилт = **13**, мөн эхлэлийн **2**. `refill(n<=0)` нь аль ч төлөвт `false` буцааж, бүх талбарыг хэвээр үлдээнэ; энэ хамгаалалтын тохиолдлыг диаграмын тэмдэглэл болон B-ийн 3 нэмэлт тестэд шалгасан. Guard-тай шилжилтүүдийг салгаж зурсан тул `READY + turnCrank`-ийн хоёр зам нэгтгэгдээгүй.

**Инвариант:** I1 `gumballs>=0`; I2 `(state==SOLD_OUT) == (gumballs==0)`; I3 `hasCoin == (state==READY)`. Эдгээр нь нэг удаагийн event-ийн хүссэн return болон state-ээс илүү хүчтэй, бүх дарааллын турш хадгалагдах шаардлагууд юм.
