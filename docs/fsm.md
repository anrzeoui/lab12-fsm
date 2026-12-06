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
