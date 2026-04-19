# Báo cáo Bài 5: "Nhập gia tùy tục" - Trải nghiệm Đa ngôn ngữ (I18N)

## 1. Thiết kế Kiến trúc & Logic

### Sơ đồ luồng hoạt động (Data flow)
1. **User Request**: Khách hàng truy cập trang web hoặc bấm vào link đổi ngôn ngữ với tham số `?lang=xx`.
2. **DispatcherServlet**: Tiếp nhận request.
3. **LocaleChangeInterceptor**: "Đánh chặn" request để kiểm tra xem có tham số `lang` trên URL không.
   - Nếu có: Báo cho `LocaleResolver` để đổi ngôn ngữ và lưu lại cấu hình mới xuống client qua Cookie.
4. **LocaleResolver (CookieLocaleResolver)**: Làm nhiệm vụ lưu trữ và lấy ngôn ngữ hiện tại của người dùng thông qua Cookie.
5. **Controller**: Xử lý request bình thường và điều hướng trả về view (`index.html`).
6. **Thymeleaf Template**: Lấy các thẻ text `#{...}`. Dựa vào bộ ngôn ngữ (Locale) đã được resolver xác định, Spring sẽ lấy từ khóa từ file `ResourceBundleMessageSource` (`language_xx.properties`).
   - *Bẫy dữ liệu (Fallback)*: Nếu Locale là một ngôn ngữ không được hỗ trợ (v.d `ar`), Spring không tìm thấy `language_ar.properties` và sẽ lùi về bản `.properties` gốc (`language.properties` - Tiếng Anh) như cấu hình mặc định (tạm bỏ qua fallback về System Locale).
7. **Trình duyệt**: Hiển thị HTML cho người dùng.

### Công cụ đánh chặn URL
Spring sử dụng **`LocaleChangeInterceptor`** để "đánh chặn" các URL và phát hiện xem có ai yêu cầu đổi ngôn ngữ không (thông qua tham số `lang`).

### Lựa chọn bộ lưu trữ: SessionLocaleResolver hay CookieLocaleResolver?
Chúng tôi quyết định sử dụng **`CookieLocaleResolver`**. 
**Lý do**: Yêu cầu số 2 của Sếp ghi rõ: *"Web phải nhớ được ngôn ngữ khách hàng đã chọn. Hôm sau họ vào lại, không cần bấm nút, web vẫn phải tự biết họ thích tiếng Nhật mà không bắt họ phải chọn lại."*
- `SessionLocaleResolver`: Chỉ nhớ cấu hình trong một phiên (session) hoạt động. Nếu tắt trình duyệt và hôm sau vào lại, session sẽ bị mất -> bắt người dùng phải chọn lại ngôn ngữ (Không đáp ứng yêu cầu).
- `CookieLocaleResolver`: Cho phép cấu hình thời gian sống (`Max-Age`), chẳng hạn như 30 ngày. Thông tin này ghi trên trình duyệt của người dùng. Dù hôm sau vào lại, Cookie vẫn còn thì website tự động biết người dùng thích ngôn ngữ gì.

## 2. Kịch bản Test rủi ro (Bẫy dữ liệu)
**Bẫy dữ liệu**: "Khách nhập URL `?lang=ar`"
- **Thử nghiệm**: Truy cập `/` sau đó thay URL thành `/?lang=ar`.
- **Cách hệ thống xử lý**:
  - `LocaleChangeInterceptor` đánh chặn và đọc được `ar`.
  - Spring đi tìm file `language_ar.properties`.
  - Hệ thống không có file này nên không tìm thấy. Nhờ cấu hình `messageSource.setFallbackToSystemLocale(false);`, Spring sẽ tự động "lùi về" (fallback) file tài nguyên mặc định không có hậu tố là `language.properties` chứa các từ vựng tiếng Anh.
  - **Kết quả hiển thị**: Trang web hiển thị giao diện tiếng Anh bình thường, không xảy ra lỗi (Error 500) hay trắng trang. 
