# PluginNap — bản phát hành

**PluginNap** (trước đây là **Card2K**) nhận nạp thẻ cào và chuyển khoản ngay trong Minecraft, tự đối soát giao dịch, phát thưởng và lưu lịch sử.
Chủ máy chủ có thể kết nối [E-Bot](https://e-bot.sang0023.io.vn) để dùng PayOS và quản lý cài đặt trên web.

[Tải bản chính thức](https://github.com/Card2k-net/Card2K-Releases/releases/latest) ·
[Chọn JAR theo nền tảng](#chọn-jar-theo-nền-tảng) ·
[Thiết lập lần đầu](#thiết-lập-lần-đầu) ·
[Báo lỗi hoặc góp ý](#báo-lỗi-hoặc-góp-ý)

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

## Chọn JAR theo nền tảng

Bản ổn định **1.2.0** hiện có JAR Bukkit. Hai JAR Velocity và BungeeCord đã qua kiểm thử, đang chờ bản phát hành
chính thức có chữ ký. Khi bản đó lên, tải đúng file trong mục **Assets** của cùng một release.

| Nền tảng | Tên JAR | Nơi cài | Trạng thái |
| --- | --- | --- | --- |
| CraftBukkit / Spigot / Paper / Folia | `Card2K-X.Y.Z.jar` | `plugins/` của máy chủ Minecraft chạy PluginNap. | Có trong bản ổn định. |
| Velocity | `Card2K-X.Y.Z-velocity.jar` | `plugins/` của proxy Velocity. Máy nạp cài JAR Bukkit. | Bản thử đạt trên Velocity 4.3.1 #45, Java 25. |
| BungeeCord | `Card2K-X.Y.Z-bungeecord.jar` | `plugins/` của proxy BungeeCord. Máy nạp cài JAR Bukkit. | Bản thử đạt trên BungeeCord #2111, Java 21. |

Từ bản đầu tiên có proxy, **cả ba JAR phát hành cùng phiên bản và cùng tag**. Mỗi JAR đi kèm SHA-256 và chữ ký
riêng. Công bố bản phát hành sau khi cả ba bộ file đã tải lên và đối chiếu. Giữ tên JAR Bukkit để máy chủ cũ tiếp tục
nhận đúng file qua trình tự cập nhật hiện có.

### Thiết lập lần đầu

1. Tải JAR cho máy chủ Minecraft, [xác minh file](#kiểm-tra-file-tải-về), rồi chép vào `plugins/`. Bật máy chủ để
   PluginNap tạo thư mục `plugins/Card2K/`.
2. Chọn phương thức nạp. Với thẻ cào, điền `card.partner_id` và `card.partner_key` trong `secrets.yml`.
   Với SePay hoặc ThueAPIBank, cài ngân hàng trong `banking.yml` và khoá cổng trong `secrets.yml`. Với PayOS,
   gõ `/c2k connect` và thiết lập PayOS trên web E-Bot.
3. Đặt phần thưởng trong `rewards.yml`. Dùng `/c2k thuong xem <số tiền>` để xem trước các lệnh thưởng, rồi gõ
   `/c2k reload` sau khi lưu cấu hình.
4. Gõ `/c2k status`. Thử `/napthe` và `/napbank gui` bằng tài khoản người chơi để xem giao diện đã mở đúng.

| File cấu hình trong bản 1.2.0 | Dùng để làm gì |
| --- | --- |
| `config.yml` và `banking.yml` | Bật phương thức nạp, chọn nhà mạng, mệnh giá và cấu hình cổng chuyển khoản. |
| `gui.yml` và `messages.yml` | Chỉnh menu, chữ Dialog/Form và thông báo trong Minecraft. |
| `rewards.yml` | Đặt tỷ lệ, mốc, lệnh thưởng và khuyến mãi. |
| `secrets.yml` | Lưu khoá cổng thanh toán và token. Giữ riêng file này cùng các bản sao lưu. |
| `ebot.yml` và `discord.yml` | Thiết lập kết nối E-Bot và bot Discord riêng. Các tài liệu cấu hình chi tiết do plugin tạo trong cùng thư mục. |

### Cập nhật và cài proxy

- **Cập nhật Bukkit.** Sao lưu thư mục `plugins/Card2K/` và dữ liệu. Tắt máy chủ, thay JAR cũ bằng JAR mới rồi khởi động.
  Nếu đã bật tự cập nhật, PluginNap có thể đặt sẵn JAR đã xác minh cho lần khởi động tới. Xem `/c2k status`.
- **Khi có bản proxy chính thức.** Cài JAR đúng nền tảng vào proxy. Chọn một máy nạp chạy PluginNap Bukkit, rồi đặt
  `payment-server=<tên máy nạp>` trong `plugins/card2k/config.properties` trên Velocity hoặc
  `plugins/Card2K/config.properties` trên BungeeCord. Khởi động lại proxy. Người chơi ở máy khác gõ `/napthe`,
  chuyển sang máy nạp rồi bấm **Mở nạp thẻ**. Cập nhật JAR proxy bằng tay.

## Yêu cầu

Minecraft 1.8.8 → 26.x trên CraftBukkit, Spigot, Paper, các fork tương thích và Folia. Các máy chủ này dùng cùng một JAR
PluginNap. Phiên bản Java phải đáp ứng yêu cầu của phần mềm máy chủ bạn cài. Các phiên bản Minecraft và loại client quyết
định giao diện nạp khả dụng như mô tả ở trên.

## Xử lý sự cố và hỗ trợ

| Hiện tượng | Kiểm tra trước |
| --- | --- |
| Plugin không lên sau khi thay JAR | Kiểm tên JAR và nền tảng, phiên bản Java, log khi khởi động và chữ ký của JAR. |
| Không thấy Dialog trên Java | Kiểm phiên bản client và Paper. Trên phiên bản cũ, mở menu rương bằng `/napthe gui`. |
| Bedrock hiện menu rương | Kiểm Geyser/Floodgate và `gui.screen`. Cài Floodgate ở máy nhận giao diện theo cách triển khai của máy chủ. |
| QR hoặc cổng nạp chưa hoạt động | Kiểm phương thức đang bật, nguồn cấu hình đang dùng trong `/c2k status` và trạng thái ghép nối E-Bot nếu dùng PayOS. |
| Bot Discord không chạy | Gõ `/c2k discord status` để xem gói tính năng, kết nối và quyền kênh. |

### Báo lỗi hoặc góp ý

Chọn mẫu phù hợp trong [GitHub Issues](https://github.com/Card2k-net/Card2K-Releases/issues/new/choose). Báo lỗi nên ghi
phiên bản PluginNap, nền tảng, phiên bản Minecraft/Java, bước tái hiện và đoạn log liên quan đã ẩn dữ liệu nhạy cảm.
Issues là công khai. Giữ riêng mật khẩu, token, khoá đối tác, mã thẻ và tệp cấu hình chứa các giá trị đó.

## Kiểm tra file tải về

**Cách nhanh nhất:** mở https://e-bot.sang0023.io.vn/kiem-tra-plugin, chọn (hoặc kéo thả) file JAR PluginNap — trang cho
biết đó có phải bản chính thức hay không. File không được gửi đi đâu: trình duyệt tự tính mã SHA-256 của file, chỉ mã đó
được gửi để so với các bản đã ký ở đây. Nhận plugin PluginNap từ nguồn khác (nhóm chat, người quen…) thì kiểm tra trước khi cài.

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
