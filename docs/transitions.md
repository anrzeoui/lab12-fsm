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
