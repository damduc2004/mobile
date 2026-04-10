# CinemaHub — Ứng dụng đặt vé xem phim với Firebase

Ứng dụng Android cho phép người dùng đăng nhập, xem danh sách phim, chọn suất chiếu, đặt ghế và nhận thông báo nhắc giờ chiếu — tất cả được đồng bộ real-time qua Firebase.

---

## Tính năng chính

| Tính năng | Mô tả |
|---|---|
| Xác thực | Đăng nhập / Đăng ký bằng Firebase Authentication |
| Danh sách phim | Load từ Firestore, tự động seed dữ liệu demo khi lần đầu chạy |
| Chọn suất chiếu | Dropdown hiển thị rạp + giờ chiếu, load ghế đã đặt theo suất |
| Sơ đồ ghế | Grid 5×8 (40 ghế), phân biệt trống / đang chọn / đã đặt |
| Đặt vé | Lưu ticket vào Firestore, ngăn đặt trùng ghế |
| Thông báo tức thì | Push notification "Đặt vé thành công" ngay sau khi đặt |
| Nhắc giờ chiếu | AlarmManager nhắc trước 30 phút (fallback 5s nếu đã qua giờ) |
| Vé của tôi | Lịch sử vé đã đặt của tài khoản hiện tại |

---

## Công nghệ sử dụng

- **Firebase Authentication** — đăng nhập email/password
- **Cloud Firestore** — lưu phim, rạp, suất chiếu, vé, người dùng
- **Firebase Cloud Messaging (FCM)** — nhận thông báo từ server
- **AlarmManager + BroadcastReceiver** — lên lịch nhắc nhở cục bộ
- **Material Design 3** — giao diện tối (dark theme) với bảng màu vàng đặc trưng

---

## Cấu trúc dự án

```
com.example.firebasebt/
├── MainActivity.java            # Splash screen, kiểm tra quyền thông báo
├── LoginActivity.java           # Đăng nhập / Đăng ký
├── MovieListActivity.java       # Danh sách phim
├── BookingActivity.java         # Chọn suất chiếu & đặt ghế
├── MyTicketsActivity.java       # Lịch sử vé
├── adapters/
│   ├── MovieAdapter.java        # RecyclerView danh sách phim
│   ├── SeatAdapter.java         # Grid sơ đồ ghế ngồi
│   └── TicketAdapter.java       # RecyclerView danh sách vé
├── data/
│   └── FirebaseRepository.java  # Tầng truy cập Firestore & Auth
├── models/
│   ├── Movie.java
│   ├── Showtime.java
│   └── Ticket.java
├── notifications/
│   ├── CinemaMessagingService.java  # FCM handler
│   ├── ReminderReceiver.java        # BroadcastReceiver nhắc giờ
│   └── ReminderScheduler.java       # Lên lịch AlarmManager
└── utils/
    └── TimeFormatter.java
```

---

## Cài đặt & Chạy

### Yêu cầu môi trường

| Thành phần | Phiên bản |
|---|---|
| Android Studio | Meerkat (2024.1+) |
| Android Gradle Plugin (AGP) | 8.7.2 |
| Gradle Wrapper | 8.9 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 (Android 7.0) |
| JDK | 11 |

---

### Bước 1 — Clone & mở project

```bash
git clone https://github.com/damduc2004/mobile.git
```

Mở bằng Android Studio → **File > Open** → chọn thư mục project.

---

### Bước 2 — Cấu hình Firebase

1. Truy cập [console.firebase.google.com](https://console.firebase.google.com) → **Add project**.
2. Trong project vừa tạo, vào **Authentication > Sign-in method** → bật **Email/Password**.
3. Vào **Firestore Database > Create database** → chọn **Start in test mode** (hoặc cấu hình rules phù hợp).
4. Vào **Project settings > Your apps** → thêm Android app với **Package name**: `com.example.firebasebt`.
5. Tải file `google-services.json` và đặt vào thư mục `app/` (thay thế file cũ nếu có).

> **Firestore Security Rules** tối thiểu để chạy được:
> ```
> rules_version = '2';
> service cloud.firestore {
>   match /databases/{database}/documents {
>     match /{document=**} {
>       allow read, write: if request.auth != null;
>     }
>   }
> }
> ```

---

### Bước 3 — Sync & Build

Trong Android Studio:
- **File > Sync Project with Gradle Files** (hoặc nhấn biểu tượng voi trên toolbar).
- Chờ Gradle sync xong — lần đầu sẽ tải dependencies (~3 phút nếu mạng chậm).
- Nếu gặp lỗi **AGP version incompatible**: kiểm tra `gradle/libs.versions.toml` có `agp = "8.7.2"` và `gradle-wrapper.properties` dùng `gradle-8.9-bin.zip`.

---

### Bước 4 — Chạy ứng dụng

1. Kết nối thiết bị thật (bật **USB Debugging**) hoặc khởi động máy ảo (AVD, API 24+).
2. Nhấn **Run ▶** hoặc `Shift+F10`.
3. Lần đầu chạy, ứng dụng sẽ tự động tạo 3 phim + 6 suất chiếu demo vào Firestore.

---

### Bước 5 — Cấp quyền thông báo (Android 13+)

Khi splash screen hiện lên, hệ thống sẽ hỏi quyền **POST_NOTIFICATIONS**. Chọn **Allow** để nhận:
- Thông báo tức thì sau khi đặt vé thành công.
- Nhắc nhở trước giờ chiếu 30 phút (hoặc sau 5 giây nếu suất chiếu sắp bắt đầu — dùng để test).

> Nếu từ chối, vào **Cài đặt điện thoại > Ứng dụng > CinemaHub > Thông báo** để bật lại.

---

### Lưu ý khi test

- **Đặt vé** yêu cầu phải đăng nhập trước (nếu chưa có tài khoản, dùng nút **Đăng ký nhanh**).
- Ghế màu **đỏ** = đã có người đặt (không thể chọn lại).
- Ghế màu **vàng** = đang được bạn chọn.
- Mỗi lần **Tải lại** trên màn hình phim sẽ gọi lại Firestore; dữ liệu demo chỉ seed một lần duy nhất.
- Để reset dữ liệu demo: xóa collection `movies` trên Firestore Console → mở lại app.

---

## Ảnh chụp màn hình

### Đăng nhập
<img width="274" height="624" alt="Login" src="docs/images/login.png" />

### Danh sách phim
<img width="281" height="636" alt="Movie List" src="docs/images/movies.png" />

### Đặt vé — Chọn ghế
<img width="283" height="632" alt="Seat Selection" src="docs/images/seat-selection.png" />
<img width="281" height="630" alt="Booking Summary" src="docs/images/book.png" />

### Dữ liệu vé trên Firebase
<img width="1920" height="1080" alt="Firestore Tickets" src="docs/images/firestore-tickets.png" />

### Thông báo nhắc giờ chiếu
<img width="288" height="659" alt="Push Notification" src="docs/images/notification.png" />
