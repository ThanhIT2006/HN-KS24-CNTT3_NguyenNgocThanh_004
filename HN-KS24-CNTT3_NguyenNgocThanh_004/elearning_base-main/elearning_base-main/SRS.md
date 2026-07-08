# SOFTWARE REQUIREMENTS SPECIFICATION (SRS)
## Hệ Thống Hỏi Đáp và Đánh Giá Uy Tín (Reputation & Q&A System)

Tài liệu này đặc tả các yêu cầu nghiệp vụ và kỹ thuật liên quan đến việc nâng cấp hệ thống hỏi đáp (Q&A), tính năng đánh giá (Voting) và hệ thống điểm uy tín (Reputation Score) cho dự án Elearning.

---

### Yêu Cầu Từ Khách Hàng (Customer Request)
Dưới đây là email mô tả tính năng mới từ Cố vấn Học tập (Khách hàng):
> *"Anh muốn làm diễn đàn hỏi đáp cho từng khóa học giống như StackOverflow để kích thích học viên tương tác. Mọi người có thể đặt câu hỏi và trả lời. Người khác có thể bấm Upvote (Thích) hoặc Downvote (Không thích) cho câu trả lời đó. Quy tắc cộng điểm Uy tín (Reputation) cho User: 1 lượt Upvote được +5 điểm, 1 lượt Downvote bị -2 điểm. Nếu một User bị vote âm quá nhiều dẫn đến điểm Uy tín nhỏ hơn 0, hệ thống sẽ tự động khóa mõm, không cho phép User đó đăng thêm câu trả lời nào nữa."*

---

## 1. Thiết Kế Cấu Trúc Dữ Liệu (Data Structure Design)

Để hỗ trợ tính năng Diễn đàn Hỏi đáp và Đánh giá bài viết/câu trả lời, cấu trúc cơ sở dữ liệu hiện tại cần được mở rộng và bổ sung các thực thể mới.

### 1.1. Cập nhật Thực thể Hiện có

Chúng ta cần bổ sung thuộc tính **Điểm uy tín** vào thực thể người dùng hiện tại:
*   **Thực thể ảnh hưởng:** [User.java]
*   **Thuộc tính bổ sung:**
    *   `reputationPoints` (`int` hoặc `Integer`): Lưu trữ điểm uy tín hiện tại của người dùng.
    *   **Giá trị mặc định:** `100` (hoặc `0` tùy cấu hình hệ thống, đề xuất `100` để đảm bảo người dùng mới có thể đăng bài bình thường).

### 1.2. Các Thực thể Mới Thiết kế

Dưới đây là các thực thể mới cần được xây dựng để phục vụ cho luồng nghiệp vụ Hỏi - Đáp và Đánh giá:

#### A. Thực thể Câu hỏi (`Question`)
Quản lý các câu hỏi do học viên hoặc giảng viên đặt ra trong phạm vi các khóa học.
*   **Các thuộc tính:**
    *   `id` (`Long`): Khóa chính, tự động tăng.
    *   `title` (`String`): Tiêu đề ngắn gọn của câu hỏi.
    *   `content` (`String`): Nội dung chi tiết/mô tả câu hỏi.
    *   `course` (`Course`): Liên kết Many-to-One tới thực thể [Course.java] để xác định câu hỏi thuộc khóa học nào.
    *   `author` (`User`): Liên kết Many-to-One tới thực thể [User.java] xác định người đăng câu hỏi.
    *   `createdAt` (`LocalDateTime`): Thời điểm câu hỏi được tạo.

#### B. Thực thể Câu trả lời (`Answer`)
Lưu trữ các câu trả lời cho từng câu hỏi.
*   **Các thuộc tính:**
    *   `id` (`Long`): Khóa chính, tự động tăng.
    *   `content` (`String`): Nội dung chi tiết của câu trả lời.
    *   `question` (`Question`): Liên kết Many-to-One tới thực thể `Question`.
    *   `author` (`User`): Liên kết Many-to-One tới thực thể [User.java] xác định người trả lời.
    *   `voteCount` (`int`): Tổng số lượt vote (Upvotes - Downvotes). Mặc định là `0`. Trường này đóng vai trò cache giúp tối ưu hóa hiệu năng truy vấn danh sách.
    *   `createdAt` (`LocalDateTime`): Thời điểm câu trả lời được tạo.

#### C. Thực thể Lịch sử Vote (`VoteHistory`)
Lưu trữ chi tiết lịch sử bình chọn nhằm đảm bảo nguyên tắc: **Mỗi người dùng chỉ được phép vote tối đa 1 lần cho 1 câu trả lời.**
*   **Các thuộc tính:**
    *   `id` (`Long`): Khóa chính, tự động tăng.
    *   `user` (`User`): Liên kết Many-to-One tới thực thể [User.java] xác định người thực hiện vote.
    *   `answer` (`Answer`): Liên kết Many-to-One tới thực thể `Answer`.
    *   `voteType` (`String`/`Enum`): Giá trị chỉ chấp nhận `UPVOTE` hoặc `DOWNVOTE`.
    *   `votedAt` (`LocalDateTime`): Thời điểm thực hiện vote.
*   **Ràng buộc duy nhất (Unique Constraint):**
    *   Tạo chỉ mục duy nhất kết hợp giữa `user_id` và `answer_id`: `UNIQUE KEY (user_id, answer_id)`. Ràng buộc này đảm bảo không có bản ghi trùng lặp nào của cùng một người dùng trên cùng một câu trả lời trong cơ sở dữ liệu.

---

## 2. Quy Tắc Đồng Bộ Dữ Liệu (Trigger/Cascade Logic)

Hệ thống phải tự động đồng bộ hóa điểm số bình chọn và điểm uy tín của tác giả mỗi khi có hành động bình chọn xảy ra. Việc đồng bộ này được thực hiện trong cùng một Database Transaction ở tầng Service để tránh rách dữ liệu.

### 2.1. Logic Xử Lý Trạng Thái Vote

| Trạng thái hiện tại | Hành động yêu cầu | Thay đổi `voteCount` của Answer | Thay đổi `reputationPoints` của Tác giả (Author) | Trạng thái bản ghi `VoteHistory` |
| :--- | :--- | :--- | :--- | :--- |
| **Chưa vote** | Bấm **Upvote** | `+1` | `+5` điểm | Thêm mới bản ghi với loại `UPVOTE` |
| **Chưa vote** | Bấm **Downvote** | `-1` | `-2` điểm | Thêm mới bản ghi với loại `DOWNVOTE` |
| **Đang là UPVOTE** | Bấm **Upvote** lần nữa (Hủy) | `-1` | `-5` điểm | Xóa bản ghi `VoteHistory` hiện tại |
| **Đang là DOWNVOTE** | Bấm **Downvote** lần nữa (Hủy) | `+1` | `+2` điểm | Xóa bản ghi `VoteHistory` hiện tại |
| **Đang là DOWNVOTE** | Đổi sang **Upvote** | `+2` | `+7` điểm *(Hoàn lại 2đ bị phạt + Cộng thêm 5đ)* | Cập nhật `voteType` từ `DOWNVOTE` thành `UPVOTE` |
| **Đang là UPVOTE** | Đổi sang **Downvote** | `-2` | `-7` điểm *(Khấu trừ 5đ upvote + Phạt thêm 2đ)* | Cập nhật `voteType` từ `UPVOTE` thành `DOWNVOTE` |

### 2.2. Minh họa Luồng Xử Lý (Sequence Workflow)

```mermaid
sequenceDiagram
    autonumber
    actor User as Người dùng Vote
    participant VS as VoteService
    participant VHR as VoteHistoryRepository
    participant AR as AnswerRepository
    participant UR as UserRepository

    User->>VS: Thực hiện Vote (Answer ID, VoteType)
    VS->>VHR: Tìm kiếm VoteHistory cũ của User cho Answer
    alt Chưa từng Vote
        VS->>VHR: Lưu VoteHistory mới (UPVOTE/DOWNVOTE)
        VS->>AR: Cập nhật voteCount (tăng/giảm) của Answer
        VS->>UR: Cập nhật reputationPoints (cộng/trừ) của Tác giả câu trả lời
    else Đã có VoteHistory cũ
        alt Bấm trùng loại Vote (Yêu cầu hủy vote)
            VS->>VHR: Xóa bản ghi VoteHistory cũ
            VS->>AR: Hoàn tác voteCount của Answer
            VS->>UR: Hoàn tác reputationPoints của Tác giả câu trả lời
        else Bấm ngược loại Vote (Yêu cầu chuyển vote)
            VS->>VHR: Cập nhật voteType (UPVOTE <-> DOWNVOTE)
            VS->>AR: Cập nhật voteCount (tăng/giảm kép: +/- 2)
            VS->>UR: Cập nhật reputationPoints (cộng/trừ kép: +/- 7)
        end
    end
    VS-->>User: Trả về kết quả thành công và tổng số vote mới
```

---

## 3. Quy Tắc Phạt (Penalty Rule)

Nhằm đảm bảo chất lượng phản hồi trên cộng đồng, hệ thống sẽ giới hạn và tước quyền đăng câu trả lời mới nếu điểm uy tín của thành viên không đạt yêu cầu tối thiểu.

### 3.1. Đặc Tả Nghiệp Vụ
*   **Ngưỡng phạt tối thiểu (Penalty Threshold):** `0` (nghĩa là điểm uy tín `< 0`).
*   **Mô tả:** Nếu một người dùng có `reputationPoints < 0`, tài khoản của họ sẽ bị khóa quyền trả lời các câu hỏi. Luồng đăng câu trả lời mới sẽ chặn thao tác này và trả về thông báo lỗi chi tiết.

### 3.2. Logic Kiểm tra Luồng Đăng Câu Trả Lời Mới

Quy trình đăng câu trả lời mới được kiểm tra chặt chẽ như sau:

```mermaid
flowchart TD
    A([Bắt đầu: Gửi yêu cầu câu trả lời mới]) --> B[Xác thực thông tin Người dùng đăng bài]
    B --> C[Lấy thông tin reputationPoints của Người dùng]
    C --> D{reputationPoints < 0?}
    D -- Đúng (Thỏa mãn quy tắc phạt) --> E[Tước quyền đăng câu trả lời]
    E --> F[Ném lỗi BusinessException: 403 Forbidden\nMessage: "Tài khoản của bạn đã bị tước quyền trả lời..."]
    D -- Sai (Hợp lệ) --> G[Lưu câu trả lời vào Database]
    G --> H[Trả về kết quả thành công: 200 OK]
    F --> I([Kết thúc])
    H --> I
```

### 3.3. Mã lỗi & Định dạng Phản hồi lỗi
Khi người dùng bị phạt thực hiện đăng câu trả lời mới, hệ thống sẽ trả về mã lỗi HTTP `403 Forbidden` thông qua định dạng chuẩn `ApiResponse`:

```json
{
  "data": null,
  "message": "Tài khoản của bạn đã bị tước quyền trả lời do điểm uy tín quá thấp (hiện tại: -5 điểm). Vui lòng cải thiện uy tín bằng các hoạt động tích cực khác.",
  "code": 403
}
```
