
# PHẦN 1 - PHÂN TÍCH LOGIC

## 1. Phân tích lỗi logic

Đoạn code hiện tại:

```java
@Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.id = :orderId")
void cancelFraudulentOrder(@Param("orderId") Long orderId);
```

Mặc dù code biên dịch thành công nhưng câu lệnh UPDATE sẽ không được thực thi đúng trong Spring Data JPA.

Nguyên nhân là:

* Spring Data JPA mặc định xem @Query là truy vấn SELECT.
* Khi thực hiện UPDATE hoặc DELETE bằng JPQL thì bắt buộc phải khai báo thêm annotation @Modifying.
* Nếu thiếu @Modifying:

    * Hibernate không hiểu đây là truy vấn thay đổi dữ liệu.
    * EntityManager không thực thi update xuống database.
    * Dữ liệu trạng thái đơn hàng vẫn giữ nguyên.

---

## 2. Vì sao không báo lỗi biên dịch?

Vì:

* @Query chỉ là annotation mô tả chuỗi JPQL.
* Java compiler không kiểm tra logic runtime của JPA.
* Lỗi chỉ xuất hiện khi ứng dụng chạy thực tế.

Do đó:

* Application vẫn start thành công.
* Repository vẫn được tạo.
* Nhưng câu lệnh UPDATE không hoạt động đúng.

---

## 3. Hậu quả nghiệp vụ

Nếu Admin thực hiện hủy đơn hàng gian lận:

* Đơn hàng vẫn giữ trạng thái PROCESSING.
* Kho vận tiếp tục xử lý đóng gói.
* Bộ phận giao hàng tiếp tục vận chuyển.
* Có thể gây:

    * thất thoát hàng hóa
    * giao nhầm đơn gian lận
    * mất chi phí vận chuyển
    * sai lệch dữ liệu hệ thống

---

## 4. Cách xử lý đúng

Cần bổ sung:

```java
@Modifying
@Transactional
```

Ý nghĩa:

* @Modifying:

    * thông báo đây là câu lệnh thay đổi dữ liệu.

* @Transactional:

    * đảm bảo transaction được commit.
    * dữ liệu được cập nhật thật xuống database.

---

## 5. Edge Case đề xuất

### Trường hợp:

Admin cố hủy:

* đơn hàng không tồn tại
* đơn hàng đã DELIVERED
* đơn hàng đã CANCELLED

### Hệ thống nên xử lý:

* Không cho update.
* Throw exception rõ ràng.
* Trả message phù hợp.

Ví dụ:

```text
Cannot cancel delivered order
```

Hoặc:

```text
Order not found
```