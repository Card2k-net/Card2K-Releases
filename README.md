# Card2K — bản phát hành

**Card2K** nhận nạp thẻ cào và chuyển khoản ngay trong Minecraft, tự đối soát giao dịch, phát thưởng và lưu lịch sử.
Chủ máy chủ có thể kết nối [E-Bot](https://e-bot.sang0023.io.vn) để dùng PayOS và quản lý cài đặt trên web.

Repo này chỉ chứa **file phát hành** (JAR đã ký) để tải về, không có mã nguồn.

## Tính năng

| Nhóm | Dùng được gì |
| --- | --- |
| **Nạp thẻ cào** | `/napthe` mở màn hình nạp. Hỗ trợ Viettel, Vinaphone, Mobifone, Garena, Zing và Vcoin. Chủ máy chọn mệnh giá, nhà mạng và có thể bật sandbox để thử. |
| **Nạp chuyển khoản** | `/napbank gui` hoặc `/napbank <số tiền>` tạo mã QR qua SePay, ThueAPIBank hoặc PayOS. `/napbank clear` huỷ đơn đang chờ. PayOS dùng kết nối E-Bot. |
| **GUI cho Java và Bedrock** | Menu rương cho máy chủ cũ. Java Dialog trên Paper 1.21.7+ với client Java 1.21.6+, Bedrock Form qua Geyser/Floodgate. Chủ máy chỉnh chữ và bố cục, hoặc dùng menu DeluxeMenus. |
| **Phần thưởng và khuyến mãi** | Tỷ lệ nạp riêng theo thẻ và chuyển khoản, thưởng theo số tiền, nạp lần đầu, mốc tích luỹ, khuyến mãi theo ngày/giờ. |
| **Lịch sử, bảng top và điểm nạp** | `/lichsu` xem lịch sử cá nhân. `/topnap` xem ngày, tuần, tháng, năm hoặc toàn thời gian. Quản trị tra cứu bằng `/c2k lichsu`, xuất CSV bằng `/c2k xuat`, đặt điểm nạp hoặc bảng top trong thế giới. Có PlaceholderAPI cho scoreboard và hologram. |
| **Lưu dữ liệu** | SQLite mặc định cho một máy. MySQL/MariaDB để chia sẻ lịch sử, tổng nạp và bảng top giữa nhiều máy. Một giao dịch đã xử lý chỉ được phát thưởng một lần. |
| **Thông báo Discord** | Webhook gửi thông báo giao dịch, có thể chọn sự kiện và tùy chỉnh embed. Có tùy chọn [bot Discord riêng](#bot-discord-riêng). |
| **Cấu hình và cập nhật** | `/c2k status` xem trạng thái, `/c2k reload` đọc lại cấu hình, `/c2k connect` ghép máy chủ với E-Bot để dùng các mục quản lý trên web. Plugin tự bổ sung trường cấu hình còn thiếu và kiểm chữ ký trước khi đặt sẵn bản cập nhật. |

## Bot Discord riêng

Bot Discord Minecraft chạy bằng token của máy chủ và cần tính năng **Bot Discord Minecraft** trên E-Bot.

- `/server`, `/players` và `/help` để xem tình trạng máy chủ và danh sách người chơi online.
- Chat hai chiều, thông báo vào/ra/chết, máy chủ bật/tắt và nạp thành công.
- `/link` và `/unlink` để liên kết tài khoản, kèm gán role và đồng bộ nhóm LuckPerms/Vault khi đã cấu hình.
- `/kick`, `/ban` và kênh console riêng tư cho role được cấp quyền.

Kiểm tra bot trong Minecraft bằng `/c2k discord status`. Nếu chỉ cần thông báo giao dịch, dùng Discord Webhook.

## Tải về

Bản mới nhất: **https://github.com/Card2k-net/Card2K-Releases/releases/latest**

1. Tải file `Card2K-x.y.z.jar` ở mục **Assets** cho máy chủ Bukkit, Spigot, Paper, Folia hoặc fork tương thích.
2. Tắt máy chủ, xoá file Card2K cũ trong thư mục `plugins/`, chép file mới vào.
3. Bật máy chủ lại.

Từ bản 1.0.3, plugin tự báo khi có bản mới: trong console và cho admin khi vào game (`/c2k status` cũng hiện).

## Yêu cầu

Minecraft 1.8.8 → 26.x trên CraftBukkit, Spigot, Paper, các fork tương thích và Folia. Các máy chủ này dùng cùng một JAR
Card2K. Phiên bản Java phải đáp ứng yêu cầu của phần mềm máy chủ bạn cài. Các phiên bản Minecraft và loại client quyết
định giao diện nạp khả dụng như mô tả ở trên.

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
