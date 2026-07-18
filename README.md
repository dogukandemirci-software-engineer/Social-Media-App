# Social Media Service

Spring Boot 4 / Java 21 tabanlı sosyal medya REST API.

---

## Gereksinimler

- Java 21+
- Docker (PostgreSQL için)

---

## Kurulum ve Çalıştırma

### 1. PostgreSQL'i başlat

```bash
docker-compose up -d
```

Bu komut `localhost:5432` üzerinde `dev_db` veritabanını başlatır.

### 2. Uygulamayı çalıştır

```bash
./gradlew bootRun
```

Uygulama `http://localhost:8080` adresinde ayağa kalkar.  
Flyway migration otomatik çalışır, tablolar oluşturulur.  
`DataInitializer` hazır ADMIN kullanıcısını oluşturur.

---

## Yapılandırma (application.properties)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dev_db
spring.datasource.username=postgres
spring.datasource.password=postgres

app.token.expiry-hours=24
app.upload.dir=uploads
```

---

## Hazır ADMIN Kullanıcısı

Uygulama ilk ayağa kalktığında otomatik oluşturulur:

| Alan      | Değer      |
|-----------|------------|
| username  | `admin`    |
| password  | `admin123` |
| role      | `ADMIN`    |

`DataInitializer` sınıfı yalnızca `admin` kullanıcısı yoksa oluşturur (idempotent).

---

## Kimlik Doğrulama

Spring Security kullanılmaz. Her korumalı istekte `Authorization` header'ı zorunludur:

```
Authorization: Bearer <accessToken>
```

Token login ile üretilir, veritabanında aktif olarak saklanır ve 24 saat geçerlidir. Logout ile devre dışı bırakılır.

---

## API Uç Noktaları

### AUTH

| Method | Path | Açıklama | Auth |
|--------|------|----------|------|
| POST | `/api/auth/signup` | Yeni kullanıcı kaydı (rol: USER) | Hayır |
| POST | `/api/auth/login` | Giriş; token üretir | Hayır |
| POST | `/api/auth/logout` | Mevcut token'ı sonlandırır | Evet |
| GET | `/api/auth/me` | Aktif kullanıcı bilgisi | Evet |

### USERS

| Method | Path | Açıklama | Auth |
|--------|------|----------|------|
| GET | `/api/users/{id}` | Kullanıcı profili | Evet |
| PUT | `/api/users/me/password` | Kendi şifresini güncelle | Evet |
| DELETE | `/api/users/me` | Kendi hesabını sil | Evet |
| DELETE | `/api/admin/users/{id}` | Herhangi bir kullanıcıyı sil | ADMIN |

### POSTS

| Method | Path | Açıklama | Auth |
|--------|------|----------|------|
| POST | `/api/posts` | Post oluştur (multipart: description + image) | Evet |
| GET | `/api/posts` | Tüm postları listele | Evet |
| GET | `/api/posts/{id}` | Post detayı (yorumlar dahil) | Evet |
| PUT | `/api/posts/{id}` | Post güncelle (sahip veya ADMIN) | Evet |
| DELETE | `/api/posts/{id}` | Post sil (sahip veya ADMIN) | Evet |
| POST | `/api/posts/{id}/view` | Görüntülenme sayacını artır | Evet |

### COMMENTS

| Method | Path | Açıklama | Auth |
|--------|------|----------|------|
| POST | `/api/posts/{id}/comments` | Yorum ekle | Evet |
| GET | `/api/posts/{id}/comments` | Yorumları listele | Evet |
| DELETE | `/api/comments/{id}` | Yorum sil (yorum sahibi / post sahibi / ADMIN) | Evet |

### LIKES

| Method | Path | Açıklama | Auth |
|--------|------|----------|------|
| POST | `/api/posts/{id}/likes` | Postu beğen (kullanıcı başına tek) | Evet |
| DELETE | `/api/posts/{id}/likes` | Beğeniyi geri al | Evet |

---

## Örnek Akış

```
1. POST /api/auth/signup      → kullanıcı oluştur
2. POST /api/auth/login       → token al
3. POST /api/posts            → post oluştur (multipart/form-data)
4. POST /api/posts/{id}/view  → görüntülenme artır
5. POST /api/posts/{id}/likes → beğen
6. POST /api/posts/{id}/comments → yorum ekle
7. GET  /api/posts/{id}       → detay (likeCount, viewCount, commentCount, comments)
8. PUT  /api/users/me/password → şifre güncelle
9. POST /api/auth/logout      → çıkış
```

---

## Hata Yanıt Formatı

Tüm hata yanıtları tutarlı JSON formatındadır:

```json
{
  "status": 409,
  "message": "Username already taken",
  "timestamp": "2026-05-12T15:34:46.491"
}
```

| HTTP Kodu | Kullanım |
|-----------|----------|
| 400 | Geçersiz istek / validation hatası |
| 401 | Token yok, geçersiz veya süresi dolmuş |
| 403 | Yetkisiz işlem |
| 404 | Kaynak bulunamadı |
| 409 | Çakışma (duplicate username, zaten beğenilmiş) |
| 500 | Sunucu hatası |

---

## Varsayımlar ve Kısıtlar

- Resimler `uploads/` klasörüne kaydedilir; `/uploads/<filename>` URL'i ile erişilir.
- Token sona erme süresi varsayılan olarak 24 saattir (`app.token.expiry-hours`).
- `POST /api/posts/{id}/view` her çağrıda sayacı artırır (aynı kullanıcı birden fazla kez artırabilir).
- Kullanıcı silindiğinde tüm post, yorum, beğeni ve token'ları cascade silinir; beğenilen postların `likeCount` değeri güncellenir.
- Spring Security bağımlılığı yoktur; yalnızca `spring-security-crypto` modülü BCrypt şifreleme için kullanılmaktadır.
