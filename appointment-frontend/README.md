# Randevu Sistemi - Frontend

React tabanlı randevu yönetim sistemi frontend uygulaması.

## Özellikler

- İş Yeri Kayıt ve Giriş
- Müşteri Giriş (İsim veya Telefon numarası ile)
- İş Yeri Paneli
  - Randevu saatleri oluşturma
  - Randevu saatlerini yönetme
  - Randevuları görüntüleme ve durum güncelleme
- Müşteri Paneli
  - İş yeri kodu ile giriş
  - Müsait randevu saatlerini görüntüleme
  - Randevu alma
  - Randevuları görüntüleme ve iptal etme

## Teknolojiler

- React 18
- Vite
- React Router
- Axios
- CSS3

## Kurulum

```bash
npm install
```

## Çalıştırma

```bash
npm run dev
```

Uygulama `http://localhost:5173` adresinde açılacaktır.

## API Bağlantısı

Frontend, Spring Boot backend uygulaması ile iletişim kurar. Backend varsayılan olarak `http://localhost:8080/api` adresinde çalışır.

API URL'yi değiştirmek için `src/api/api.js` dosyasındaki `API_BASE_URL` değerini güncelleyin.

## Proje Yapısı

```
businessappointment-frontend/
├── src/
│   ├── api/
│   │   └── api.js          # API çağrıları
│   ├── contexts/
│   │   └── AuthContext.jsx   # Kimlik doğrulama context'i
│   ├── pages/
│   │   ├── Home.jsx          # Ana sayfa
│   │   ├── BusinessLogin.jsx   # İş yeri giriş
│   │   ├── BusinessRegister.jsx # İş yeri kayıt
│   │   ├── BusinessDashboard.jsx # İş yeri paneli
│   │   ├── UserLogin.jsx     # Müşteri giriş
│   │   └── UserDashboard.jsx  # Müşteri paneli
│   ├── App.jsx             # Ana uygulama bileşeni
│   └── index.css           # Global stiller
└── package.json
```

## Sayfalar

### Ana Sayfa (/)
İş yeri ve müşteri giriş seçeneklerini gösterir.

### İş Yeri Giriş (/business/login)
İş yerlerinin e-posta ve şifre ile giriş yapmasını sağlar.

### İş Yeri Kayıt (/business/register)
Yeni iş yeri hesabı oluşturur.

### İş Yeri Paneli (/business/dashboard)
- Randevu saatleri oluşturma
- Randevu saatlerini görüntüleme ve silme
- Randevuları görüntüleme
- Randevu durumlarını güncelleme (Bekliyor → Onaylandı/İptal)

### Müşteri Giriş (/user/login)
Müşterilerin isim veya telefon numarası ile giriş yapmasını sağlar.

### Müşteri Paneli (/user/dashboard)
- İş yeri kodu ile giriş
- Müsait randevu saatlerini görüntüleme
- Randevu alma
- Randevuları görüntüleme ve iptal etme

## Backend API

Frontend, Spring Boot backend API'si ile çalışır. API endpoint'leri:

- `/api/businesses/*` - İş yeri işlemleri
- `/api/users/*` - Müşteri işlemleri
- `/api/appointments/*` - Randevu işlemleri
- `/api/businesses/{code}/slots` - Müsait randevu saatleri (public)

## Lisans

MIT
