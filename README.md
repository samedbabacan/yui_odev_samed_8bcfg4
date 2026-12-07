[README.md](https://github.com/user-attachments/files/35973312/README.md)
# Finansal İşlem ve Para Transferi Sistemi

Müşterilerin hesaplarında bakiye tuttuğu, hesaba para yatırıp çekebildiği ve hesaplar arasında para transferi yapabildiği bir finansal işlem yönetim sistemi (backend).

Odak noktaları: **veri tutarlılığı**, **eşzamanlı kullanıma dayanıklılık**, **silinmeyen işlem geçmişi** ve **raporlama**.

## Özellikler

- **Müşteri ve hesap yönetimi:** müşteri oluşturma, güncelleme, listeleme; bir müşteriye birden fazla hesap; hesap detayı ve bakiye sorgulama; hesabı aktif/pasif yapma
- **Finansal işlemler:** para yatırma, para çekme, hesaplar arası transfer; tutar ve bakiye kontrolleri; her işleme benzersiz işlem numarası ve durum (`PENDING`, `SUCCESS`, `FAILED`)
- **İşlem geçmişi:** hesap bazlı geçmiş; tarih aralığı, işlem türü, en az/en çok tutar filtreleri; sayfalama ve sıralama; işlem detayı
- **Raporlama:** toplam para girişi/çıkışı, günlük/haftalık/aylık işlem raporu, hesap bazlı hareket raporu, başarılı/başarısız işlem istatistikleri
- **Başarısız işlemler de kaydedilir** (sebebiyle birlikte)

## Teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil / çatı | Java 21, Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Validation) |
| Veritabanı | PostgreSQL 18 |
| Migration | Flyway |
| API dokümantasyonu | springdoc-openapi (Swagger UI) |
| Test | JUnit 5, AssertJ |
| Paketleme | Maven, Docker, Docker Compose |

## Hızlı başlangıç (Docker Compose)

Gereksinim: Docker Desktop (veya Docker Engine + Compose).

```bash
docker compose up --build
```

İlk çalıştırmada imaj derlendiği için birkaç dakika sürebilir. `Started MoneytransferApplication` yazısı göründüğünde:

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

Durdurmak için `Ctrl + C`, ardından:

```bash
docker compose down
```

Veritabanı verilerini de silmek için `docker compose down -v`.

## Geliştirme ortamında çalıştırma (IDE)

1. PostgreSQL'i bir Docker kutusunda başlat:

   ```bash
   docker run --name moneytransfer-db -e POSTGRES_PASSWORD=local123 -e POSTGRES_DB=moneytransfer -p 5432:5432 -v moneytransfer-data:/var/lib/postgresql -d postgres:18
   ```

2. `MoneytransferApplication` sınıfını çalıştır (veya `./mvnw spring-boot:run`, Windows'ta `.\mvnw.cmd spring-boot:run`).

Bağlantı ayarları `src/main/resources/application.properties` içindedir (`localhost:5432`, kullanıcı `postgres`). Buradaki şifre yalnızca yerel geliştirme içindir; gerçek bir ortamda ortam değişkeniyle veya bir gizli bilgi yöneticisiyle verilmelidir. Docker Compose, bağlantı bilgilerini `SPRING_DATASOURCE_*` ortam değişkenleriyle ezer.

Tablolar uygulama açılırken Flyway tarafından oluşturulur (`src/main/resources/db/migration`).

## API özeti

Tüm uçların ayrıntılı, denenebilir dokümantasyonu Swagger UI'dadır.

| Metot | Adres | Açıklama |
|---|---|---|
| POST | `/customers` | Müşteri oluştur |
| GET | `/customers` | Müşterileri listele |
| PUT | `/customers/{id}` | Müşteri adını güncelle |
| POST | `/accounts` | Müşteriye hesap aç (`customerId`, `initialBalance`) |
| GET | `/accounts` | Hesapları listele |
| GET | `/accounts/{id}` | Hesap detayı ve bakiye |
| PATCH | `/accounts/{id}/activate` | Hesabı aktif yap |
| PATCH | `/accounts/{id}/deactivate` | Hesabı pasif yap |
| POST | `/accounts/{id}/deposit` | Para yatır (`amount`) |
| POST | `/accounts/{id}/withdraw` | Para çek (`amount`) |
| POST | `/transfers` | Transfer (`fromId`, `toId`, `amount`) |
| GET | `/accounts/{id}/transactions` | İşlem geçmişi (filtre, sayfalama, sıralama) |
| GET | `/transactions/{id}` | İşlem detayı |
| GET | `/accounts/{id}/report` | Hesap raporu: toplam giriş/çıkış, başarılı/başarısız sayısı |
| GET | `/reports/transactions` | Dönemsel rapor: `period=DAILY\|WEEKLY\|MONTHLY`, `startDate`, `endDate` |

İşlem geçmişi filtreleri: `type` (`DEPOSIT`, `WITHDRAW`, `TRANSFER`), `startDate`, `endDate` (`yyyy-MM-dd`), `minAmount`, `maxAmount`, `page`, `size`, `sort` (örneğin `createdAt,desc`).

### Örnek istekler

```bash
# Müşteri oluştur
curl -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" -d '{"name":"Ali"}'

# Hesap aç
curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" -d '{"customerId":1,"initialBalance":500}'

# Para yatır
curl -X POST http://localhost:8080/accounts/1/deposit \
  -H "Content-Type: application/json" -d '{"amount":50}'

# Transfer
curl -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" -d '{"fromId":1,"toId":2,"amount":100}'

# İşlem geçmişi (yalnızca çekmeler, 20 TL ve üzeri)
curl "http://localhost:8080/accounts/1/transactions?type=WITHDRAW&minAmount=20&sort=createdAt,desc"
```

## Hata yönetimi

Tüm hatalar aynı biçimde döner:

```json
{ "timestamp": "2026-12-07T09:17:43Z", "status": 404, "error": "Not Found", "message": "Hesap bulunamadı." }
```

| Kod | Ne zaman? |
|---|---|
| 400 | Geçersiz tutar, yetersiz bakiye, pasif hesap, hatalı istek gövdesi veya parametre |
| 404 | Müşteri, hesap veya işlem bulunamadı |
| 409 | Kilit çakışması (veritabanı işlemi sonlandırdı), istek tekrar denenebilir |

## Veritabanı şeması

Migration dosyaları: `src/main/resources/db/migration`

| Dosya | İçerik |
|---|---|
| `V1__create_customer_and_account.sql` | `customer` ve `account` tabloları |
| `V2__add_account_active.sql` | `account.active` sütunu |
| `V3__create_money_transaction.sql` | `money_transaction` tablosu |

- `account.balance` → `NUMERIC(19,2)` ve `CHECK (balance >= 0)`
- `money_transaction`: benzersiz `reference_no` (UUID), `type`, `status`, `from_account_id`, `to_account_id` (yatırmada gönderen, çekmede alıcı boştur), `amount > 0`, `failure_reason`, `created_at`
- İşlem kayıtlarını silen veya değiştiren bir uç yoktur; geçmiş korunur.

## Mimari özet

```
İstek → Controller → Service → Repository → PostgreSQL
                       ↓ hata olursa
              Exception → GlobalExceptionHandler → 400 / 404 / 409
```

```
src/main/java/com/example/moneytransfer
├── controller   # HTTP isteklerini karşılar
├── service      # İş kuralları, transaction ve kilit yönetimi
├── repository   # Veritabanı erişimi
├── entity       # Tablolara karşılık gelen sınıflar ve enum'lar
├── dto          # Dışarıya verilen sade cevap modelleri
└── exception    # Hata sınıfları ve global hata yakalayıcı
```

Ana tasarım kararları:

- **Para tutarı:** Java'da `BigDecimal`, veritabanında `NUMERIC(19,2)`. `double` yuvarlama hatası yapabileceği için kullanılmadı.
- **Tutarlılık:** Bir işlemin tüm adımları (bakiye değişikliği ve işlem kaydı) tek `@Transactional` içindedir; hata olursa hepsi geri alınır.
- **Eşzamanlılık:** Para hareketi yapan işlemler hesap satırını kilitler (pessimistic write lock, `SELECT ... FOR UPDATE`). Transferde iki hesap **her zaman küçük numaradan büyüğe** kilitlenir; böylece karşılıklı transferlerde deadlock oluşmaz.
- **Başarısız işlemlerin kaydı:** Transfer hata verip geri alındıktan sonra `FAILED` kaydı **ayrı bir transaction'da** yazılır; aksi halde geri alma bu kaydı da silerdi.
- **Katmanlı yapı:** İş kuralları Service'te, bakiye ve aktiflik kuralları `Account` sınıfında tutulur; yatırma, çekme ve transfer aynı kuralları kullanır.
- **DTO:** İşlem listesi ve raporlar entity yerine sade cevap modelleriyle döner.

Ayrıntılı tasarım kararları ve elenen alternatifler için `docs/MIMARI.md` dosyasına bakınız.

## Testler

```bash
./mvnw test          # Windows: .\mvnw.cmd test
```

- **Birim testleri:** `AccountTest`, hesap iş kurallarını doğrular (yatırma, çekme, yetersiz bakiye, pasif hesap).

<!-- Entegrasyon testi eklenince bu bölümü güncelle. -->

## Bilinen sınırlar ve olası iyileştirmeler

- Kimlik doğrulama ve yetkilendirme yoktur.
- Geçersiz bir `sort` alanı gönderilirse `400` yerine `500` döner; izin verilen alanlar tanımlanıp `400` dönülmelidir.
- `PENDING` durumu tanımlıdır ama işlemler fiilen doğrudan `SUCCESS` veya `FAILED` olur.
- Dönemsel raporlar kayıtları belleğe alıp gruplar; çok büyük veride gruplama veritabanında (`GROUP BY`) yapılmalıdır.
- İstek doğrulaması (`@Valid`) yerine kontroller Service katmanında yapılır.
- Müşteri ve hesap uçları entity döner; bunlar da DTO'ya çevrilebilir.
- Tekrarlanan isteklere karşı koruma (idempotency anahtarı) yoktur.
- Şifreler yerel geliştirme içindir; gerçek ortamda gizli bilgi yönetimi gerekir.

## Yapay zekâ kullanımı

Bu projede yapay zekâ asistanı, kod iskeleti oluşturma, hata ayıklama ve dokümantasyon için kullanılmıştır. Tasarım kararlarının ve kodun anlaşılması geliştiricinin sorumluluğundadır.
