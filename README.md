# Жеткізілімдерді басқару жүйесі

## 1. Жоба туралы

Бұл — жеткізілімдерді тіркеуге және қадағалауға арналған оқу backend-жүйесі. Клиенттер HTTP сұраулары мен JSON арқылы жеткізілім жасайды және өз жеткізілімдерін қарайды. Әкімші барлық жеткізілімдерді басқаруға, курьер тағайындауға және жеткізілім күйін өзгертуге құқылы.

Жоба браузерге арналған дайын сайт емес. Негізгі бөлігі — Spring Boot негізіндегі REST API. Сонымен бірге тапсырма талабына сай жеке TCP клиенті мен сервері берілген.

### Пәндік саланы талдау

Жеткізілімді басқару саласында клиент жөнелтілімнің бастапқы және соңғы мекенжайын, сондай-ақ күтілетін жеткізу күнін көрсетіп, тапсырыс жасайды. Жүйе тапсырысты тіркеп, оған бірегей бақылау нөмірін береді. Әкімші тапсырысты өңдеп, курьер тағайындайды және жеткізілімнің күйін жаңартады. Клиент өзінің тапсырыстарын ID немесе бақылау нөмірі арқылы қарай алады.

Пәндік саладағы негізгі нысандар — клиент, курьер және жеткізілім. Бір клиент бірнеше жеткізілім жасай алады. Бір курьерге бірнеше жеткізілім тағайындалуы мүмкін, ал әр жеткізілімге бір клиент және ең көбі бір курьер байланысады. Жүйе мекенжай мен күнді тексеріп, рөлге сәйкес әрекеттерді шектейді. Жеткізілімнің күйі `CREATED` күйінен басталып, өңдеу барысында өзгеруі мүмкін.

Тапсырысты өңдеу сызбасы:

```mermaid
flowchart LR
    C[Клиент] -->|JSON арқылы тапсырыс жібереді| API[REST API]
    API --> V{DTO деректерін тексеру}
    V -->|Қате дерек| E[400 қатесі]
    V -->|Дерек дұрыс| S[Service тапсырысты өңдейді]
    S --> T[Tracking number тағайындайды]
    T --> R[Repository арқылы сақтау]
    R --> DB[(H2 дерекқоры)]
    DB --> R
    R --> S
    S --> API
    API -->|201 Created жауабы| C
    A[Әкімші] -->|Күйін өзгертеді немесе курьер тағайындайды| API
```

## 2. Негізгі технологиялар

| Технология | Қолданылуы |
|---|---|
| Java 21 | Қолданбаның негізгі тілі және компиляция нұсқасы |
| Spring Boot 3.5.16 | Қолданбаны іске қосу және Spring компоненттерін баптау |
| Spring Web | REST endpoint-тер мен HTTP сұрауларын өңдеу |
| Spring Data JPA | Entity нысандарын дерекқорда сақтау және іздеу |
| Bean Validation | Кіріс деректерін тексеру |
| Spring Security | USER және ADMIN рөлдері бойынша қолжетімділікті шектеу |
| H2 Database | Жергілікті демонстрациялық дерекқор |
| Maven | Тәуелділіктерді басқару, құрастыру және тестілеу |

Жоба коды мен есептер UTF-8 кодировкасымен өңделеді. Java класстарының, API endpoint-терінің, JSON өрістерінің және жеткізілім күйлерінің код атаулары бағдарламалық келісім бойынша ағылшын тілінде сақталған.

## 3. Қолданушы рөлдері

| Рөл | Қолжетімді әрекеттер |
|---|---|
| USER | Жаңа жеткізілім жасау және өз жеткізілімдерін көру |
| ADMIN | Барлық жеткізілімдерді көру, өңдеу, күйін өзгерту, курьер тағайындау және жеткізілімді жою |

Демо тіркелгілер:

| Рөл | Пайдаланушы аты | Құпия сөз |
|---|---|---|
| USER | customer@example.com | user123 |
| ADMIN | admin@example.com | admin123 |

Бұл тіркелгілер тек оқу демонстрациясына арналған. Тіркелгілер SecurityConfig ішінде жадта сақталады, ал құпия сөздер BCrypt арқылы кодталады. Жүйеде тіркелу endpoint-і жоқ. USER тіркелгісі customer@example.com клиентімен байланыстырылған.

## 4. Жүйенің құрылымы

Қолданбада Controller, Service және Repository қабаттары бір-бірінен бөлек орналасқан:

| Қабат | Міндеті | Жоба мысалы |
|---|---|---|
| Controller | HTTP сұрауын қабылдайды, DTO валидациясын іске қосады және жауап қайтарады | DeliveryController |
| Service | Жеткізілім жасау, tracking number шығару, клиент иелігін тексеру, курьер тағайындау сияқты бизнес ережелерін орындайды | DeliveryService |
| Repository | JPA арқылы дерекқордан жазба іздейді, сақтайды және жояды | DeliveryRepository, CustomerRepository, CourierRepository |
| Entity | Дерекқор кестелерінің Java нысандарын сипаттайды | Customer, Courier, Delivery |
| DTO | API арқылы қабылданатын және жіберілетін деректер пішімін анықтайды | DeliveryCreateRequest, DeliveryResponse |

### Жаңа жеткізілім сұрауы қалай өңделеді

1. Клиент /api/deliveries endpoint-іне JSON форматындағы POST сұрауын жібереді.
2. DeliveryController сұрауды қабылдап, @Valid арқылы DTO деректерін тексереді.
3. DeliveryService кірген пайдаланушыны анықтайды, Customer нысанын табады, Delivery Entity жасайды, CREATED күйін қойып, бірегей tracking number жасайды.
4. DeliveryRepository Delivery Entity нысанын Spring Data JPA арқылы H2 дерекқорына сақтайды.
5. Қолданба DeliveryResponse DTO нысанын JSON ретінде қайтарады. Жаңа жеткізілім үшін HTTP жауабы 201 Created болады.

Қысқаша ағын:

```text
JSON сұрауы → Controller және DTO тексеруі → Service → Repository → H2
```

## 5. Деректер моделі және JPA байланыстары

Дерекқорда үш негізгі Entity бар:

| Entity | Негізгі өрістері |
|---|---|
| Customer | id, fullName, email, phone |
| Courier | id, fullName, phone, available |
| Delivery | id, trackingNumber, originAddress, destinationAddress, status, createdAt, estimatedDeliveryDate, customer_id, courier_id |

Байланыстар:

- Бір Customer бірнеше Delivery нысанын иелене алады: Customer жағында @OneToMany.
- Әр Delivery бір Customer-ге тиесілі: Delivery жағында @ManyToOne.
- Бір Courier-ге бірнеше Delivery тағайындалуы мүмкін: Courier жағында @OneToMany.
- Әр Delivery-ге ең көбі бір Courier тағайындалады: Delivery жағында @ManyToOne. Курьер әлі тағайындалмаса, courier_id бос болады.

```mermaid
erDiagram
    CUSTOMER ||--o{ DELIVERY : жасайды
    COURIER o|--o{ DELIVERY : орындайды
    CUSTOMER {
        long id PK
        string fullName
        string email UK
        string phone
    }
    COURIER {
        long id PK
        string fullName
        string phone UK
        boolean available
    }
    DELIVERY {
        long id PK
        string trackingNumber UK
        string originAddress
        string destinationAddress
        string status
        date estimatedDeliveryDate
        long customer_id FK
        long courier_id FK
    }
```

### Жеткізілім күйлері

| Код | Мағынасы |
|---|---|
| CREATED | Жеткізілім жасалды |
| ASSIGNED | Курьер тағайындалды |
| IN_TRANSIT | Жеткізілім жолда |
| DELIVERED | Жеткізілім жеткізілді |
| CANCELLED | Жеткізілім тоқтатылды |

Жеткізілімге бөлек id және trackingNumber беріледі. id — дерекқордағы бастапқы кілт. trackingNumber — клиент жеткізілімді табу үшін қолданатын бірегей бақылау нөмірі, мысалы DEL-F11C2F83.

## 6. REST API

Барлық endpoint-тер http://localhost:8080 мекенжайында жұмыс істейді. /api/public/status endpoint-інен басқа сұрауларға HTTP Basic авторизациясы қажет.

| Әдіс | Endpoint | Рұқсат | Сәтті жауап | Қызметі |
|---|---|---|---|---|
| GET | /api/public/status | Кірусіз | 200 | Қолданбаның жұмыс күйін көрсету |
| GET | /api/deliveries | USER, ADMIN | 200 | USER үшін өз жеткізілімдері, ADMIN үшін барлық жеткізілімдер |
| GET | /api/deliveries/{id} | USER, ADMIN | 200 | ID бойынша жеткізілімді көру; USER үшін меншік иесі тексеріледі |
| GET | /api/deliveries/tracking/{trackingNumber} | USER, ADMIN | 200 | Бақылау нөмірі бойынша жеткізілімді іздеу |
| POST | /api/deliveries | USER, ADMIN | 201 | Жаңа жеткізілім жасау |
| PUT | /api/deliveries/{id} | ADMIN | 200 | Жеткізілім мекенжайлары мен күнін өзгерту |
| PATCH | /api/deliveries/{id}/status | ADMIN | 200 | Жеткізілім күйін өзгерту |
| PATCH | /api/deliveries/{id}/courier | ADMIN | 200 | Курьер тағайындау |
| DELETE | /api/deliveries/{id} | ADMIN | 204 | Жеткізілімді жою |
| GET | /api/admin/ping | ADMIN | 200 | Әкімші рөлінің қолжетімділігін тексеру |

### HTTP жауап кодтары

| Код | Мағынасы | Жоба мысалы |
|---|---|---|
| 200 OK | Сұрау сәтті орындалды | GET, PUT, PATCH және әкімші ping |
| 201 Created | Жаңа жазба жасалды | POST /api/deliveries |
| 204 No Content | Жазба сәтті жойылды, жауап денесі бос | DELETE /api/deliveries/{id} |
| 400 Bad Request | Сұрау деректері талаптарға сай емес | Бос мекенжай, қате email немесе өткен күн |
| 401 Unauthorized | Аутентификация жоқ немесе қате | Қорғалған endpoint-ке тіркелгісіз сұрау |
| 403 Forbidden | Пайдаланушы кірген, бірақ рөлі жеткіліксіз | USER әкімші endpoint-іне сұрау жібереді |
| 404 Not Found | Сұралған жазба табылмады | Жоқ жеткізілім ID-і |
| 409 Conflict | Сұрау деректері бар жазбамен қайшылыққа келді | Бірегей өріс қайталанған кезде |

## 7. DTO және деректерді тексеру

DTO деректерді API арқылы тасымалдайды. Entity дерекқор кестесін бейнелейді. Қолданба Entity нысандарын API жауабы ретінде тікелей жібермейді, оның орнына DeliveryResponse DTO қолданады.

| DTO және ереже | Тексерілетін мән |
|---|---|
| DeliveryCreateRequest | Жеткізілім жасауға қажетті өрістер |
| DeliveryUpdateRequest | Жеткізілім мекенжайлары мен күні |
| DeliveryResponse | Клиентке қайтарылатын жеткізілім деректері |
| @NotBlank | Бастапқы және жеткізу мекенжайлары бос болмауы керек |
| @Size(max = 255) | Мекенжай 255 таңбадан аспауы керек |
| @Email | customerEmail дұрыс пішімде болуы керек |
| @FutureOrPresent | Жеткізу күні бүгіннен ерте болмауы керек |
| @NotNull | Жеткізу күйі немесе курьер ID-і көрсетілуі керек |
| @Positive | Курьер ID-і нөлден үлкен болуы керек |

Валидация қатесі болғанда API HTTP 400 және қазақ тіліндегі түсіндірме қайтарады. Мысалы, destinationAddress бос болса, details ішінде осы өрістің қатесі беріледі.

## 8. Қауіпсіздік

Spring Security HTTP Basic аутентификациясын қолданады. Пайдаланушы аты мен құпия сөз сұрау тақырыбында жіберіледі. Құпия сөздер BCrypt арқылы хэштеледі.

| Сұрау жағдайы | Күтілетін жауап |
|---|---|
| Қорғалған endpoint-ке кірмей сұрау | 401 Unauthorized |
| USER әкімші endpoint-іне кіруге тырысады | 403 Forbidden |
| ADMIN әкімші endpoint-іне кіреді | 200 OK |

## 9. Дерекқор және демо деректер

Қолданба файлдық H2 дерекқорын қолданады. JDBC URL: `jdbc:h2:file:./data/deliverydb;DB_CLOSE_ON_EXIT=FALSE`. Дерекқор файлы жоба түбіріндегі `data` қалтасында жасалады. Қолданба іске қосылғанда демо клиент, курьер және бір жеткізілім қосылады немесе жаңартылады.

H2 Console мекенжайы: http://localhost:8080/h2-console

| Өріс | Мән |
|---|---|
| JDBC URL | jdbc:h2:file:./data/deliverydb;DB_CLOSE_ON_EXIT=FALSE |
| Пайдаланушы аты | sa |
| Құпия сөз | Бос қалдырыңыз |

Дерекқорға жазылған жеткізілімдерді көру үшін H2 Console-ға кіріп, SQL сұрауын орындауға болады:

```sql
SELECT * FROM DELIVERIES ORDER BY ID;
```

REST API арқылы жаңа жеткізілім сәтті жасалғаннан кейін оның жолы осы кестеде пайда болады.

Интеграциялық тесттер бөлек, жадтағы H2 дерекқорын қолданады. Сондықтан тест деректері негізгі файлдық дерекқорға жазылмайды.

## 10. Жобаны іске қосу

### IntelliJ IDEA арқылы

1. IntelliJ IDEA ішінде pom.xml орналасқан delivery-management-system қалтасын ашыңыз.
2. JDK 21 жобаның SDK-сы ретінде таңдалғанын тексеріңіз.
3. DeliveryManagementApplication.java файлын ашыңыз.
4. main әдісінің жанындағы жасыл Run батырмасын басыңыз.
5. Консольде Started DeliveryManagementApplication және Tomcat порт 8080-де іске қосылды деген жолдарды күтіңіз.

### Maven арқылы

Терминалда жоба түбірінен:

```powershell
mvn spring-boot:run
```

Егер Windows PowerShell mvn командасын таппаса, IntelliJ IDEA ішіндегі Maven терезесін ашып, жоба → Lifecycle → spring-boot:run пәрменін іске қосыңыз.

### API жұмысын тексеру

Қазақша әріптер PowerShell терезесінде дұрыс көрінуі үшін алдымен:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
```

Қолданбаның жалпы күйі:

```powershell
curl.exe http://localhost:8080/api/public/status
```

USER атынан GET сұрауы:

```powershell
curl.exe -i -u "customer@example.com:user123" http://localhost:8080/api/deliveries
```

Жеткізілім жасау мысалы PowerShell ішінде:

```powershell
$body = @{ originAddress = "Warehouse A"; destinationAddress = "Abay Ave 10, Almaty"; estimatedDeliveryDate = "2099-05-20" } | ConvertTo-Json
$token = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("customer@example.com:user123"))
$headers = @{ Authorization = "Basic $token" }
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/deliveries" -Method Post -Headers $headers -ContentType "application/json; charset=utf-8" -Body $body -UseBasicParsing
"HTTP: $($response.StatusCode)"
[System.Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray())
```

Жарамсыз дерек мысалы: destinationAddress мәнін бос жолға ауыстырыңыз. Дұрыс валидация кезінде жауап HTTP 400 болады.

## 11. TCP клиенті мен сервері

TCP демонстрациясы REST API-ден бөлек жұмыс істейді. Сервер 9090 портын тыңдайды. Клиент бір жолдық команда жібереді, сервер жауап қайтарады. PING командасына PONG жауабы беріледі. STATUS және HELP командалары да қолданылады.

Алдымен жобаны IntelliJ IDEA Maven терезесіндегі Lifecycle → compile арқылы компиляциялаңыз немесе Maven пәрменін орындаңыз.

Бірінші PowerShell терезесінде серверді іске қосыңыз:

```powershell
java -cp target\classes kz.university.delivery.tcp.TcpServer
```

Екінші PowerShell терезесінде клиентті іске қосыңыз:

```powershell
java -cp target\classes kz.university.delivery.tcp.TcpClient PING
```

Күтілетін клиент жауабы: Сервер жауабы: PONG.

## 12. Автоматтандырылған тесттер

DeliveryApiIntegrationTest ішінде 15 интеграциялық сценарий бар. Олар Spring Boot контексті, MockMvc, қауіпсіздік және тестке арналған H2 дерекқоры арқылы API әрекеттерін тексереді.

| № | Сценарий | Күтілетін жауап |
|---:|---|---|
| 1 | USER жеткізілімдер тізімін алады | 200 |
| 2 | USER өз жеткізілімін ID арқылы ашады | 200 |
| 3 | Жоқ жеткізілім сұралады | 404 |
| 4 | Жарамды деректермен жеткізілім жасалады | 201 |
| 5 | Міндетті мекенжай бос жіберіледі | 400 |
| 6 | Email қате пішімде беріледі | 400 |
| 7 | Өткен жеткізу күні беріледі | 400 |
| 8 | Мекенжай 255 таңбадан ұзын болады | 400 |
| 9 | ADMIN мекенжайларды өзгертеді | 200 |
| 10 | ADMIN жеткізілім күйін өзгертеді | 200 |
| 11 | ADMIN курьер тағайындайды | 200 |
| 12 | ADMIN жеткізілімді жояды | 204 |
| 13 | Қорғалған endpoint авторизациясыз шақырылады | 401 |
| 14 | USER әкімші endpoint-іне кіреді | 403 |
| 15 | ADMIN әкімші endpoint-іне кіреді | 200 |

IntelliJ IDEA ішінде тесттерді іске қосу: Maven терезесі → жоба → Lifecycle → clean, содан кейін test. Терминалда Maven орнатылған болса, mvn clean test пәрменін қолдануға болады.

Соңғы сәтті тест нәтижесі: 15 тест орындалды, сәтсіздік — 0, қате — 0, өткізіп жіберілген тест — 0. BUILD SUCCESS. Тесттер 5,482 секундта орындалды, Maven жалпы уақыты 8,461 секунд болды. Тексеру уақыты: 2026 жылғы 15 желтоқсан, 02:20:44 (+05:00).

## 13. Қолмен тексерілген нәтижелер

| Тексеру | Нақты нәтиже |
|---|---|
| Spring Boot іске қосылды | Tomcat 8080 портында жұмыс істеді |
| USER жаңа жеткізілім жасады | HTTP 201; ID 3; tracking number DEL-F11C2F83; күйі CREATED |
| destinationAddress бос жіберілді | HTTP 400; міндетті мекенжай туралы қазақша қате қайтарылды |
| USER әкімші endpoint-іне кірді | HTTP 403 |
| ADMIN әкімші endpoint-іне кірді | HTTP 200; қазақша рұқсат хабарламасы |
| TCP клиенті PING жіберді | Сервер PONG жауабын қайтарды |

## 14. Демонстрация скриншоттары

### TCP сервері

![TCP серверінің PING қабылдап, PONG жібергені](screenshots/tcp-server-result.png)

### TCP клиенті

![TCP клиентінің PONG жауабы](screenshots/tcp-client.png)

### API күйі

![Қолданбаның қазақ тіліндегі API жауабы](screenshots/api-status.png)

### Жеткізілім жасау

![USER сұрауы HTTP 201 жауабымен жаңа жеткізілім жасады](screenshots/api-create-201.png)

### Деректерді тексеру

![Бос мекенжайға HTTP 400 және қазақша валидация жауабы](screenshots/api-validation-400.png)

### USER рөлін тексеру

![USER рөлімен әкімші endpoint-іне сұрау HTTP 403 қайтарды](screenshots/user-403.png)

### ADMIN рөлін тексеру

![ADMIN сұрауы HTTP 200 жауабын және қазақша рұқсат хабарламасын қайтарды](screenshots/admin-access.png)
