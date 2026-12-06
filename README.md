# MP3 Speech Editor

Ứng dụng desktop (Java Swing) để làm việc với file MP3:

- **Trích xuất câu thoại:** nhận dạng giọng nói trong file MP3 (Tiếng Việt, English, 日本語) bằng [Vosk](https://alphacephei.com/vosk/). Kết quả là danh sách câu kèm thời điểm bắt đầu/kết thúc. Người dùng có thể sửa hoặc xoá câu rồi lưu vào CSDL.
- **Ghép file:** chọn nhiều file MP3 đã lưu, đặt khoảng thời gian cần lấy của từng file, rồi cắt và ghép thành một file mới bằng FFmpeg. Thông tin file ghép được lưu vào CSDL.

Dự án được tổ chức theo mô hình **MVC cổ điển với Observer pattern**.

---

## Yêu cầu

| Thành phần | Ghi chú |
|---|---|
| **Windows** | Lệnh FFmpeg được gọi qua `cmd.exe` |
| **JDK 21** | `pom.xml` dùng `<release>21</release>` |
| **Maven** | Có sẵn trong Eclipse (m2e) |
| **SQL Server** | Lưu file, câu thoại và file ghép |
| **FFmpeg** | Lệnh `ffmpeg` phải chạy được từ PATH |
| **Model Vosk** | Mỗi ngôn ngữ cần một model, xem mục *Cài đặt* bên dưới |

## Cài đặt

### 1. Model nhận dạng giọng nói

Tải 3 model sau từ <https://alphacephei.com/vosk/models> và giải nén vào `D:\downloads\model\`:

```
D:\downloads\model\vosk-model-small-vn-0.4
D:\downloads\model\vosk-model-small-en-us-0.15
D:\downloads\model\vosk-model-small-ja-0.22
```

Nếu đặt ở chỗ khác, sửa đường dẫn trong [`src/model/SupportedLanguage.java`](src/model/SupportedLanguage.java).

### 2. Cơ sở dữ liệu

Tạo database `MP3Editor` trên SQL Server. Repo chưa có sẵn script tạo bảng. Script dưới đây được dựng lại từ các câu SQL trong `src/model/dao`, có thể cần chỉnh kiểu dữ liệu cho khớp với nhu cầu:

```sql
CREATE TABLE Language (
    LanguageID   INT PRIMARY KEY,
    Code         VARCHAR(2)    NOT NULL UNIQUE,
    LanguageName NVARCHAR(20)  NOT NULL UNIQUE
);

-- LanguageID phải khớp với SupportedLanguage.java
INSERT INTO Language VALUES (1, 'vi', N'Tiếng Việt'), (2, 'en', N'English'), (3, 'ja', N'日本語');

CREATE TABLE AudioFile (
    FileID     INT IDENTITY PRIMARY KEY,
    FileName   NVARCHAR(255) NOT NULL,
    FilePath   NVARCHAR(MAX) NOT NULL,
    LanguageID INT NOT NULL REFERENCES Language(LanguageID),
    Duration   TIME,
    CreateAt   DATETIME2
);

CREATE TABLE SentenceSegment (
    ID        INT IDENTITY PRIMARY KEY,
    STT       INT,
    FileID    INT NOT NULL REFERENCES AudioFile(FileID),
    StartTime TIME NOT NULL,
    EndTime   TIME NOT NULL,
    Text      NVARCHAR(MAX)
);

CREATE TABLE MergedFile (
    MergedFileID INT IDENTITY PRIMARY KEY,
    FileName     NVARCHAR(255) NOT NULL,
    FilePath     NVARCHAR(MAX) NOT NULL,
    Duration     TIME,
    CreateAt     DATETIME2
);

CREATE TABLE MergedFileSegment (
    ID                INT IDENTITY PRIMARY KEY,
    MergedFileID      INT NOT NULL REFERENCES MergedFile(MergedFileID),
    FileID            INT NOT NULL REFERENCES AudioFile(FileID),
    SegmentOrder      INT  NOT NULL,
    StartTimeOverride TIME NOT NULL,
    EndTimeOverride   TIME NOT NULL
);
```

Sau đó cấu hình kết nối: sao chép [`db.properties.example`](db.properties.example) thành **`db.properties`** ở thư mục gốc project rồi điền thông tin máy của bạn:

```properties
db.url=jdbc:sqlserver://localhost;databaseName=MP3Editor;encrypt=true;trustServerCertificate=true;
db.user=sa
db.password=mat_khau_cua_ban
```

- `db.properties` đã nằm trong `.gitignore`, nên mật khẩu không bị đưa lên git.
- Ứng dụng tìm file này trong thư mục chạy; khi chạy từ Eclipse, đó là thư mục gốc project. Muốn dùng file ở chỗ khác, thêm tham số JVM `-Ddb.config=D:\duong\dan\db.properties`.
- Nếu thiếu file hoặc thiếu khoá, ứng dụng báo lỗi kèm đường dẫn file mà nó đang tìm.

### 3. Thư mục xuất file ghép

File ghép và các đoạn cắt tạm được ghi vào `D:\downloads\output`; ứng dụng tự tạo thư mục nếu chưa có. Muốn đổi chỗ, sửa hằng `OUTPUT_DIR` trong [`src/model/service/AudioMergeService.java`](src/model/service/AudioMergeService.java).

## Chạy ứng dụng

1. Trong Eclipse: **File → Import → Existing Maven Projects**, chọn thư mục dự án.
2. Chuột phải vào project, chọn **Maven → Update Project** để tải thư viện.
3. Chạy lớp **`app.MainApp`** (Run As → Java Application).

## Cách dùng

**Trích xuất file MP3**
1. Bấm *Chọn file* và chọn một file `.mp3`.
2. Chọn ngôn ngữ, rồi bấm *🧠 Trích xuất AI*. Ứng dụng tạo file `.wav` cùng thư mục với file MP3 rồi nhận dạng giọng nói.
3. Muốn sửa một câu: chọn câu trong bảng, nhập nội dung mới vào ô bên dưới rồi bấm *✏️ Sửa*. Muốn xoá: chọn câu rồi bấm *❌ Xoá*.
4. Bấm *💾 Lưu* để lưu file và các câu vào CSDL.

**Ghép file MP3**
1. Bảng trên liệt kê các file đã lưu. Click vào một file để thêm nó vào bảng ghép bên dưới.
2. Sửa cột *Bắt đầu* / *Kết thúc* theo dạng `HH:mm:ss`. Tổng thời gian sau ghép được tính lại ngay.
3. Bấm *📼 Ghép thành file mới*, rồi bấm *💾 Xuất file* để lưu thông tin file ghép vào CSDL.

Trong lúc trích xuất, ghép hoặc lưu, giao diện vẫn phản hồi bình thường nhưng các nút thao tác bị khoá và có dòng chữ "⏳ Đang xử lý...".

---

## Kiến trúc MVC

```
Người dùng thao tác ──► View ──(listener)──► Controller ──(gọi lệnh)──► Model
                         ▲                                              │
                         └──────────── PropertyChangeEvent ◄────────────┘
                              (View tự đọc Model và vẽ lại)
```

| Tầng | Trách nhiệm | Không được phụ thuộc vào |
|---|---|---|
| **Model** | Giữ trạng thái, chạy nghiệp vụ, truy cập CSDL/FFmpeg/Vosk. Phát sự kiện khi trạng thái đổi, kể cả thông báo (`status`) và trạng thái bận (`busy`). | View, Controller, Swing/AWT |
| **View** | Dựng giao diện Swing. Đăng ký quan sát Model, tự vẽ lại và tự hiện hộp thoại thông báo. Chuyển thao tác người dùng cho Controller qua các `addXxxListener`. | DAO, service, Controller |
| **Controller** | Nhận thao tác từ View, đọc dữ liệu người dùng nhập và gọi Model. Không tự cập nhật View. | DAO, service, Swing |

### Cấu trúc thư mục

```
src/
├── app/MainApp.java                 Điểm khởi chạy
├── model/
│   ├── ObservableModel.java         Lớp cơ sở: observer, status, busy, chạy tác vụ nền
│   ├── ExtractModel.java            Trạng thái + nghiệp vụ màn hình trích xuất
│   ├── MergeModel.java              Trạng thái + nghiệp vụ màn hình ghép
│   ├── StatusMessage.java           Thông báo (INFO / WARNING / ERROR)
│   ├── SupportedLanguage.java       Ngôn ngữ hỗ trợ + đường dẫn model Vosk
│   ├── MergeItem.java               Một đoạn cần cắt để ghép
│   ├── AudioFile, Language, SentenceSegment, MergedFile, MergedFileSegment   (entity)
│   ├── dao/                         Truy cập SQL Server bằng JDBC
│   ├── service/                     AudioExtractService, AudioMergeService,
│   │                                SpeechProcessor (Vosk), VideoProcessor (FFmpeg), FileManager
│   └── util/TimeUtil.java           Đọc/định dạng thời gian HH:mm:ss
├── view/
│   ├── MainView, FileUploadView, AudioMergerView
│   ├── SentenceTableModel.java      Adapter cho JTable, đọc dữ liệu thẳng từ ExtractModel
│   └── StatusDialog.java            Hiển thị StatusMessage thành hộp thoại
└── controller/
    ├── MainController.java          Điều hướng, lắp Model → View → Controller
    ├── FileUploadController.java
    └── AudioMergerController.java
```

### Luồng xử lý và đa luồng

- Tác vụ nặng (nhận dạng giọng nói, cắt/ghép FFmpeg, đọc/ghi CSDL) chạy ở luồng nền qua `ObservableModel.runInBackground(...)`. Luồng nền chỉ làm việc trên bản sao dữ liệu đầu vào.
- Khi xong, kết quả được áp vào Model và sự kiện được phát **trên luồng giao diện** (Swing EDT). `MainController` truyền luồng này vào Model dưới dạng `Executor`. Nhờ vậy View không bao giờ đọc phải dữ liệu đang bị luồng nền sửa, mà Model cũng không cần import Swing.
- Khi Model đang bận, các thao tác mới bị từ chối kèm thông báo "Đang xử lý, vui lòng chờ".

Ví dụ khi người dùng sửa ô *Kết thúc* trong bảng ghép:
1. `AudioMergerView` không ghi giá trị vào bảng mà báo cho `AudioMergerController`.
2. Controller gọi `MergeModel.setItemTime(...)`.
3. Model kiểm tra định dạng. Nếu hợp lệ, Model cập nhật đoạn và phát `items`; nếu sai, Model giữ giá trị cũ và phát `status` lỗi.
4. View nhận sự kiện: vẽ lại bảng và tổng thời gian, hoặc hiện hộp thoại lỗi.

---

## Lưu ý

- File `.wav` sinh ra khi trích xuất và các file `cut_*.mp3` trong thư mục output không được tự xoá.
- Khi ghép, ứng dụng tạo file `filelist.txt` trong thư mục làm việc để truyền danh sách đoạn cho FFmpeg.
- Các entity có annotation JPA, nhưng ứng dụng truy cập CSDL hoàn toàn bằng JDBC trong `model/dao`.
