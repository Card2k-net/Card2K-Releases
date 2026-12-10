# Card2K — bản phát hành

Plugin Minecraft **Card2K**: nạp thẻ cào, chuyển khoản ngân hàng và PayOS ngay trong game, kết nối với web
[E-Bot](https://e-bot.sang0023.io.vn).

Repo này chỉ chứa **file phát hành** (JAR đã ký) để tải về, không có mã nguồn.

## Tải về

Bản mới nhất: **https://github.com/Card2k-net/Card2K-Releases/releases/latest**

1. Tải file `Card2K-x.y.z.jar` ở mục **Assets**.
2. Tắt máy chủ, xoá file Card2K cũ trong thư mục `plugins/`, chép file mới vào.
3. Bật máy chủ lại.

Từ bản 1.0.3, plugin tự báo khi có bản mới: trong console và cho admin khi vào game (`/c2k status` cũng hiện).

## Yêu cầu

Minecraft 1.8.8 → 26.x (CraftBukkit, Spigot, Paper và các bản fork, Folia), Java 8 trở lên. Một file JAR dùng cho mọi
loại máy chủ.

## Kiểm tra file tải về

**Cách nhanh nhất:** mở https://e-bot.sang0023.io.vn/kiem-tra-plugin, chọn (hoặc kéo thả) file JAR Card2K — trang cho
biết đó có phải bản chính thức hay không. File không được gửi đi đâu: trình duyệt tự tính mã SHA-256 của file, chỉ mã đó
được gửi để so với các bản đã ký ở đây. Nhận plugin Card2K từ nguồn khác (nhóm chat, người quen…) thì kiểm tra trước khi cài.

**Tự kiểm bằng máy của bạn** (không cần mạng). Mỗi bản phát hành có:

| File | Là gì |
|---|---|
| `Card2K-x.y.z.jar` | Plugin |
| `Card2K-x.y.z.jar.sha256` | Mã SHA-256 của file JAR |
| `Card2K-x.y.z.jar.integrity`, `Card2K-x.y.z.jar.integrity.sig` | Chữ ký Ed25519 bằng khoá phát hành chính thức |
| `card2k-release-public.pem` | Khoá công khai để kiểm chữ ký (cũng có trong repo này) |

Kiểm tra chữ ký (cần Java 17 trở lên — Java 11 chưa có thuật toán chữ ký Ed25519): tải [`ReleaseIntegrity.java`](ReleaseIntegrity.java) trong repo này, đặt cùng
thư mục với file JAR, hai file `.integrity`, `.integrity.sig` và `card2k-release-public.pem`, rồi chạy:

```
java ReleaseIntegrity.java verify Card2K-x.y.z.jar card2k-release-public.pem
```

Hiện `Card2K release verified: Card2K-x.y.z.jar` là đúng file chính thức. Báo lỗi thì đừng dùng file đó.

Dấu vân tay khoá công khai (SHA-256 của khoá dạng DER):
`f20f4453d187bbcaa0e4877ff07a2316976fa1775fe0bedbad8b05b93756bc46`
