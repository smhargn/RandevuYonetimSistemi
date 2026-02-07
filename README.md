<div align="center">

# 📅 Business Appointment System

**Randevuyla Çalışan İşletmeler İçin Kapsamlı Yönetim Sistemi**

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.2-green.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

## 📋 İçindekiler

- [Hakkında](#hakkında)
- [Özellikler](#özellikler)
- [Teknoloji Stack](#teknoloji-stack)
- [Kurulum](#kurulum)
- [Kullanım](#kullanım)
- [API Dokümantasyonu](#api-dokümantasyonu)
- [Güvenlik](#güvenlik)
- [Lisans](#lisans)

---

## Hakkında

Business Appointment System, kuaför salonları, güzellik merkezleri, kliniker, spor salonları gibi randevuyla çalışan işletmeler için geliştirilmiş tam kapsamlı bir yönetim sistemidir. İşletme sahipleri müşterilerinin randevularını kolayca yönetebilir, çalışanlarını atayabilir ve hizmetlerini tanımlayabilirler.

## Özellikler

### 🏢 İşletme Yönetimi
- Çoklu şube desteği
- İşletme profili yönetimi
- Benzersiz işletme kodu ile kolay erişim

### 👥 Çalışan Yönetimi
- Çalışan ekleme/düzenleme/silme
- Hizmet atama
- Çalışma saatleri yönetimi
- Performans raporları

### 💇 Hizmet Yönetimi
- Hizmet kategorileri
- Fiyatlandırma ve süre ayarları
- Hizmet görünürlük kontrolü

### 📅 Takvim & Müsaitlik
- Çalışma saatleri şablonları
- Tatil günleri yönetimi
- Zaman dilimi override (özel saatler)
- Gerçek zamanlı müsaitlik durumu

### 👤 Müşteri Yönetimi (CRM)
- Müşteri veritabanı
- Müşteri notları
- Müşteri etiketleme
- Doğum günü hatırlatmaları
- Randevu geçmişi

### 📊 Raporlama & Analitik
- Dashboard özeti
- Randevu raporları
- Gelir raporları
- Hizmet popülaritesi
- Çalışan performansı

## Teknoloji Stack

### Backend
| Teknoloji | Versiyon |
|-----------|----------|
| Java | 21 |
| Spring Boot | 4.0.2 |
| Spring Security | - |
| Spring Data JPA | - |
| Hibernate | 7.x |
| JWT (jjwt) | 0.12.3 |
| H2 Database | Dev |
| PostgreSQL | Prod |
| Maven | - |

### Frontend
| Teknoloji | Versiyon |
|-----------|----------|
| React | 18 |
| Vite | Latest |
| React Router | Latest |
| Axios | Latest |
| Tailwind CSS | - |
| Lucide Icons | - |

## Kurulum

### Gereksinimler
- Java 21+
- Node.js 18+
- PostgreSQL 16+ (production için)
- Maven 3.8+

### Backend Kurulumu

```bash
# Repository'ü klonlayın
git clone https://github.com/kullanici/businessappointment.git
cd businessappointment

# Environment dosyası oluşturun
cp .env.example .env

# .env dosyasını düzenleyin
# JWT_SECRET, DB_URL, DB_USERNAME, DB_PASSWORD değerlerini girin

# Uygulamayı çalıştırın
./mvnw spring-boot:run

# Windows için
mvnw.cmd spring-boot:run
```

Backend `http://localhost:8080` adresinde çalışacaktır.

### Frontend Kurulumu

```bash
# Frontend dizinine gidin
cd frontend

# Bağımlılıkları yükleyin
npm install

# Environment dosyası oluşturun
cp .env.example .env

# Development server'ı başlatın
npm run dev
```

Frontend `http://localhost:5173` adresinde çalışacaktır.

### Docker ile PostgreSQL

```bash
# Docker Compsile ile PostgreSQL başlatın
docker-compose up -d

# Backend'i production profile ile çalıştırın
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## Kullanım

### İşletme Kaydı

1. `/business/register` sayfasına gidin
2. İşletme bilgilerinizi girin
3. E-posta ve şifre belirleyin
4. Benzersiz bir işletme kodu oluşturun

### Müşteri Randevusu

1. Ana sayfadan işletme kodunu girin
2. Hizmet seçin
3. Müsait zaman dilimini seçin
4. Telefon numaranız ile giriş yapın
5. Randevunuzu oluşturun

## API Dokümantasyonu

Swagger UI aracılığıyla tüm API endpoint'lerini inceleyebilirsiniz:

```
http://localhost:8080/swagger-ui/index.html
```

### Ana Endpoint'ler

#### Authentication
| Method | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/businesses/login` | İşletme girişi |
| POST | `/api/businesses/register` | İşletme kaydı |
| POST | `/api/users/login` | Müşteri girişi |

#### Appointments
| Method | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/appointments` | Randevu listesi |
| POST | `/api/appointments` | Randevu oluştur |
| PUT | `/api/appointments/{id}/status` | Durum güncelle |
| DELETE | `/api/appointments/{id}` | Randevu iptal |

#### Services
| Method | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/businesses/me/services` | Hizmet listesi |
| POST | `/api/businesses/me/services` | Hizmet ekle |
| PUT | `/api/businesses/me/services/{id}` | Hizmet güncelle |
| DELETE | `/api/businesses/me/services/{id}` | Hizmet sil |

## Güvenlik

### Uygulanan Güvenlik Önlemleri

- ✅ JWT tabanlı kimlik doğrulama
- ✅ BCrypt şifreleme (12 rounds)
- ✅ Rate limiting (IP başına 100 istek/dakika)
- ✅ CORS yapılandırması
- ✅ Input validation (@Valid, @NotNull, @NotBlank)
- ✅ SQL injection koruması (JPQL)
- ✅ IDOR koruması (kullanıcı yetki kontrolü)
- ✅ Environment variable yapılandırması
- ✅ H2 console production'da kapalı

### Environment Değişkenleri

```bash
# JWT
JWT_SECRET=min-256-bit-secret-key

# Database
DB_URL=jdbc:postgresql://localhost:5432/businessappointment
DB_USERNAME=businessadmin
DB_PASSWORD=secure-password

# CORS
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com

# Rate Limiting
RATE_LIMIT_ENABLED=true
RATE_LIMIT_REQUESTS=100
RATE_LIMIT_WINDOW=60000
```

## Proje Yapısı

```
businessappointment/
├── src/main/java/business/appointment/
│   ├── config/          # Konfigürasyon sınıfları
│   ├── controller/      # REST controllers
│   ├── dto/             # Request/Response DTOs
│   ├── entity/          # JPA entities
│   ├── exception/       # Özel exceptionlar
│   ├── repository/      # JPA repositories
│   ├── security/        # JWT, Security
│   └── service/         # Business logic
├── src/main/resources/
│   ├── application.properties
│   └── application-prod.properties
├── frontend/
│   ├── src/
│   │   ├── components/  # React bileşenleri
│   │   ├── context/     # Auth context
│   │   ├── pages/       # Sayfa bileşenleri
│   │   ├── services/    # API client
│   │   └── utils/       # Yardımcı fonksiyonlar
│   └── package.json
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Lisans

Bu proje MIT Lisansı altında lisanslanmıştır. Detaylar için [LICENSE](LICENSE) dosyasına bakın.

---

<div align="center">

**⭐ Eğer projeyi beğendiyseniz, yıldız vermeyi unutmayın!**

</div>
