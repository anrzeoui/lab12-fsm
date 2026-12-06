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

## Хэсэг B — Шилжилт бүрийн JUnit тест ба хүснэгт

Доорх **15 үндсэн тохиолдол** нь 2 constructor эхлэл ба 13 үндсэн FSM шилжилтийг тус тусад нь шалгасан. Тестийн нэр нь `src/test/java/mn/edu/must/sqat/GumballMachineTest.java` дахь бодит `@Test` методын нэртэй таарна. `refill(n<=0)`-ийн 3 хамгаалалтын тохиолдлыг үндсэн 13 шилжилтийн тоог өөрчлөхгүйгээр тусад нь тэмдэглэсэн.

| № | Эх төлөв | Event | Guard | Очих төлөв | JUnit тест |
|---:|---|---|---|---|---|
| S1 | `[ * ]` | `GumballMachine(3)` | `n>0` | IDLE | `initial_positive_startsIdle` |
| S2 | `[ * ]` | `GumballMachine(0)` | `n==0` | SOLD_OUT | `initial_zero_startsSoldOut` |
| T1 | IDLE | `insertCoin` | `gumballs>0` | READY | `idle_insertCoin_toReady` |
| T2 | IDLE | `ejectCoin` | - | IDLE | `idle_ejectCoin_ignored` |
| T3 | IDLE | `turnCrank` | - | IDLE | `idle_turnCrank_ignored` |
| T4 | IDLE | `refill(3)` | `n>0` | IDLE | `idle_refillPositive_staysIdle` |
| T5 | READY | `insertCoin` | extra coin | READY | `ready_insertCoin_ignored` |
| T6 | READY | `ejectCoin` | - | IDLE | `ready_ejectCoin_toIdle` |
| T7 | READY | `turnCrank` | `gumballs>1` | IDLE | `ready_turnCrank_nonlast_toIdle` |
| T8 | READY | `turnCrank` | `gumballs==1` | SOLD_OUT | `ready_turnCrank_last_toSoldOut` |
| T9 | READY | `refill(2)` | `n>0` | READY | `ready_refillPositive_staysReady` |
| T10 | SOLD_OUT | `insertCoin` | - | SOLD_OUT | `soldOut_insertCoin_ignored` |
| T11 | SOLD_OUT | `ejectCoin` | - | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | `turnCrank` | - | SOLD_OUT | `soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | `refill(2)` | `n>0` | IDLE | `soldOut_refillPositive_toIdle` |

Нэмэлт guard шалгалтууд (`n=0` ба `n=-2` хоёул `false`):

| Эх төлөв | Event | Guard | Очих төлөв | JUnit тест |
|---|---|---|---|---|
| IDLE | `refill(n)` | `n<=0` | IDLE | `idle_refillNonPositive_ignored` |
| READY | `refill(n)` | `n<=0` | READY | `ready_refillNonPositive_ignored` |
| SOLD_OUT | `refill(n)` | `n<=0` | SOLD_OUT | `soldOut_refillNonPositive_ignored` |

**Тестийн oracle:** Үндсэн 15 тест тус бүрт return, төлөв, гүйцэтгэсэн бохины тоо (`getDispensed`) болон үлдэгдлийг (`getGumballs`) шалгасан; зоос хүлээн авалт/буцаалтын чухал замуудад `hasCoin`-ийг мөн шалгасан. Харин T8 (`READY -> SOLD_OUT`) тестэд `hasCoin`-ийг зориуд орхисон бөгөөд энэ нь B-ийн шилжилтийн хамралтын **хязгаарлалт** юм: бүх event/state шилжилт шалгагдсан ч global I3 инвариант заавал хадгалагдана гэдгийг батлахгүй. Үүнийг C-ийн бүх дарааллын explorer тусад нь нягталсан.

### B шатны бодит JUnit үр дүн ба хүрээ

`results/mvn-test-B.txt`: **18 тест**, Failures=0, Errors=0, Skipped=0, **BUILD SUCCESS**.

Шилжилтийн тестүүд сонгосон event бүр дээр state, return, gumballs, dispensed зөв гарсныг харуулсан. Гэвч шилжилтийн 100% хамралт нь бүх төлөвийн дотоод талбар ба бүх дарааллын I1–I3 инвариантуудыг автоматаар батлахгүй.

## Хэсэг C — Итератив гүн өсгөх model checker

`ExplorerTest.allSequencesDepthZeroThroughFive_preserveInvariants` JUnit тест нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` гэсэн 4 event-ийн урт 0–5 бүх дарааллыг эхлэлийн 0, 1, 3 бохьтой машинаас ажиллуулсан. Хоосон дарааллыг оруулж **3 × (1 + 4 + 16 + 64 + 256 + 1024) = 4095** тохиолдлыг тоолсон. Энэ нь exhaustive search боловч зөвхөн тогтоосон гүн, event багц, эхлэлд хүчинтэй.

- Бодитоор шалгасан дараалал: **4095**
- Инвариант зөрчсөн дараалал: **210**
- Хамгийн богино сөрөг жишээ: `initial=1; sequence=[insertCoin, turnCrank]; invariant=I3: hasCoin <=> READY; finalState=SOLD_OUT; gumballs=0; hasCoin=true`
- Нотолгоо: [`results/checker-bug.txt`](results/checker-bug.txt) — `BUILD FAILURE` (зөрчил олсон нь checker ажилласны нотолгоо).

**Хамгийн богино гэдгийн үндэслэл:** шалгалт гүн 0, 1, 2, 3, 4, 5 гэсэн дарааллаар хийгдэж, зөрчил гарсан ч нийт хайлтыг дуусгасан. Анх олдсон хоёр event-ийн дараалалд `READY`-гаас `SOLD_OUT` руу шилжихэд зоосын төлөв үлдэж I3-ыг зөрчсөн. B-ийн T8 тест эцсийн state, үлдэгдэл, dispensed-ийг шалгасан боловч зоосын төлөвийг шалгаагүй тул үүнийг илрүүлээгүй.

## Хэсэг D1 — Сөрөг жишээг регресс тест болгох

C-ээр олсон `new GumballMachine(1) → insertCoin → turnCrank` дарааллыг `regression_lastGumball_insertCoin_turnCrank_clearsCoin` нэртэй ердийн JUnit тест болгож нэмсэн. Хүлээгдсэн I3 төлөвийг `assertFalse(m.hasCoin())` гэж ил тод шалгасан.

Засвараас өмнөх `results/mvn-test-regression-red.txt`: **19 тест**, Failures=1, Errors=0, `BUILD FAILURE`. Үндсэн `src/main` код энэ үед Starter commit-тэй ижил хэвээр байсан.

## Хэсэг D2 — Алдааны засвар ба дахин шалгалт

Хамгийн сүүлийн бохь гарах `turnCrank()`-ийн `else` салаанд `hasCoin = false;` оноолт дутсан. `state = SOLD_OUT`-оос өмнө зоосын төлөвийг цэвэрлэснээр I3 сэргэсэн. Үндсэн кодын өөрчлөлт зөвхөн D2 commit-д хийгдсэн.

Засварын бодит diff:

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..40b9a17 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -64,6 +64,7 @@ public class GumballMachine {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
         return true;
```

- `results/checker-clean.txt`: CHECKER_TOTAL=4095, CHECKER_VIOLATIONS=0; `BUILD SUCCESS`.
- `results/mvn-test-final.txt`: **20 тест**, Failures=0, Errors=0, Skipped=0, `BUILD SUCCESS`.

**Баталгааны хүрээ:** 4095 дараалалд инвариантын зөрчил 0 байгаа нь зөвхөн 0/1/3 эхлэл, 4 тодорхой event, урт ≤5 гэсэн хязгаартай баталгаа юм. Илүү урт дараалал, өөр хэмжээтэй `refill`, `int` overflow, олон урсгалын зэрэгцээ хэрэглээ зэрэг зан төлөвийг энэ checker бүрэн хамраагүй. Тиймээс бүх боломжит орчинд систем алдаагүй гэсэн нотолгоо биш.

## Дүгнэлт

Mermaid FSM нь event, guard, ажиглагдах төлөв солигдох дүрмийг урьдчилан тодорхойлж тест зохиох үндэс болсон. Тус бүрдээ жижиг JUnit тест ашигласнаар 13 үндсэн шилжилт болон хоёр эхлэлийг системтэйгээр хамарсан. Гэхдээ шилжилтийн хамралт сайн байсан ч шилжилтийн эцсийн дотоод талбар бүрийг шалгаагүйгээс I3 зөрчигдөж байгааг B анзаараагүй. Ижил FSM дээр iterative-deepening checker 4095 богино дарааллыг гүйцэтгэж, хамгийн богино алдаатай дарааллыг хэвлэсэн. Үүнийг регресс тест болгон бэхжүүлснээр алдааг засахаас өмнө улаан, зассаны дараа ногоон байгааг шалгасан. Алдааг зассны дараах checker гүн 5 хүртэл зөрчилгүй байсан ч шалгасан эхлэл, event, гүнээр хязгаарлагдана. TLA+ зэрэг формал загвар шалгагч нь төлөв, шилжилт, инвариантуудыг загварын түвшинд тодорхойлж, илүү олон зам, fairness, liveness зэрэг чанарыг судлах боломжтой; харин Java checker нь бодит хэрэгжүүлэлтийг шууд ажиллуулснаараа ялгаатай. Иймээс загвараас тест гаргах болон инвариант шалгах хоёр арга бие биенээ нөхөж, дан ганц аргаас илүү найдвартай дүгнэлт өгсөн.

## AI хэрэгслийн хэрэглээ

ChatGPT-ийн тусламжтайгаар FSM-ийн Mermaid дүрслэл, transition тестийн хувилбар, бүх богино дарааллыг гүйцэтгэх Java checker болон тайлангийн бүтцийг бэлтгэсэн. Туршилтын тоо, counterexample, Maven PASS/FAIL зэрэг нотолгоо нь Debian дээр ажиллуулсан `results/` файлуудтай тааруулсан бодит үр дүн юм.

## Нотолгооны файлууд

`results/`: `environment.txt`, `mvn-test-B.txt`, `checker-bug.txt`, `mvn-test-regression-red.txt`, `checker-clean.txt`, `mvn-test-final.txt`. `docs/`: `fsm.md`, `transitions.md`, `fix-D2.diff`. `target/` нь Git-д ороогүй.
