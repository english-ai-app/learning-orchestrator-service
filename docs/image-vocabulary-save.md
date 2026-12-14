# Lưu từ vựng sau khi nhận diện ảnh

Sau `POST /saga/image-vocabulary`, người dùng chọn từ và chủ đề trên màn camera.
App tải ảnh bằng API media của learning-service, rồi gọi API tạo từ hiện có cho mỗi label khác nhau:

```http
POST /saga/vocabulary
X-Action-User: <thông tin người dùng do gateway cung cấp>
```

```json
{
  "wordText": "chair",
  "source": "IMAGE",
  "exampleSentences": [],
  "imageUrl": "<URL ảnh do API media trả về>",
  "collectionId": 11,
  "collectionIds": [11, 12]
}
```

`collectionId` vẫn bắt buộc như các cách thêm trước. `collectionIds` là danh sách chủ đề bổ sung,
không bắt buộc và không thay thế `collectionId`. Danh tính người lưu lấy từ gateway, không tin `userId` trong body.

`VocabularyCreationSaga` chạy lần lượt:

1. `ai-participant-service`: strategy `IMAGE` dùng LLM đang cấu hình để sinh nghĩa tiếng Việt,
   định nghĩa tiếng Anh, IPA, loại từ, dạng từ, bốn ví dụ có bản dịch, ba đáp án nhiễu cho từng loại
   và tối đa hai từ đồng nghĩa. Dùng lại bộ kiểm tra ví dụ: hai câu đầu 5–6 từ, hai câu sau 7–12 từ,
   tất cả chứa dạng từ mục tiêu. Nội dung lỗi được yêu cầu tạo lại tối đa ba lần.
2. `content-service`: lưu từ, nghĩa và ví dụ; bổ sung phát âm từ từ điển, tạo audio TTS cho ví dụ
   và tạo audio của từ nếu từ điển không có. Dùng cơ chế dọn audio và rollback hiện có.
3. `learning-service`: lưu một `UserVocabulary` nguồn `IMAGE`, gắn ảnh, khởi tạo SRS và mastery
   theo quy tắc hiện có; gắn vào các chủ đề không trùng nhau. Mọi chủ đề đều phải thuộc người lưu.
   Các thao tác này nằm trong một transaction. Khi bước learning lỗi, Saga bù trừ bước content.

Hai nút lưu trên màn camera cùng dùng hành vi hiện có: từ mới được thêm vào SRS ngay khi lưu.
Không có API đăng ký học riêng trong luồng này.

App kiểm tra chủ đề trước khi tải ảnh, chặn bấm lưu liên tiếp, gộp các label trùng nhau,
dùng lại ảnh đã tải và bỏ qua các từ đã xác nhận lưu thành công khi thử lại sau lỗi giữa chừng.
Mỗi từ chạy một Saga riêng; cả danh sách không phải một transaction chung.

Thời gian chờ lưu từ của orchestrator lấy từ `VOCABULARY_SAGA_RESPONSE_TIMEOUT_MS`, mặc định 180 giây;
app chờ 190 giây. Khi thay đổi cấu hình server cần điều chỉnh thời gian chờ phía app tương ứng.
Timeout chỉ kết thúc việc chờ HTTP, không hủy Saga đang chạy; lỗi mất kết nối sau khi server đã lưu
chưa có cơ chế idempotency xuyên phiên. Cần kiểm tra kho từ trước khi gửi lại trong trường hợp không rõ kết quả.

Cần triển khai đồng bộ ai-participant-service, orchestrator, content-service và learning-service
trước khi dùng bản app mới. Không cần thay đổi schema dữ liệu cho các trường message bổ sung.
