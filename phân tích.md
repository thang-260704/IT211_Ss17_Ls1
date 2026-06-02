# IT211_Ss17_Ls1 - Phân tích logic JWT

## 1. Nguyên nhân JWT không hợp lệ

Trong mã nguồn ban đầu, JWT được tạo bằng một Secret Key:

```java
Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

Sau đó token được ký bằng key này:

```java
.signWith(key, SignatureAlgorithm.HS256)
```

Tuy nhiên, khi xác minh token, chương trình lại tạo ra một Secret Key mới:

```java
Key differentKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

và dùng key mới này để kiểm tra token:

```java
.setSigningKey(differentKey)
```

Đây là nguyên nhân chính khiến JWT không hợp lệ.

JWT hoạt động dựa trên chữ ký điện tử. Khi server tạo token, chữ ký được sinh ra từ Header + Payload kết hợp với Secret Key. Khi server xác minh token, nó phải dùng đúng Secret Key ban đầu để kiểm tra chữ ký. Nếu dùng Secret Key khác, chữ ký được tính lại sẽ không khớp với chữ ký trong token. Vì vậy, thư viện JJWT sẽ báo token không hợp lệ.

---

## 2. Liên hệ với cấu trúc JWT

Một JWT gồm 3 phần:

```text
Header.Payload.Signature
```

Trong đó:

* Header chứa loại token và thuật toán ký.
* Payload chứa thông tin như subject, userId, roles, thời gian tạo và thời gian hết hạn.
* Signature là chữ ký được tạo từ Header + Payload bằng Secret Key.

Phần Signature có vai trò đảm bảo token không bị giả mạo hoặc chỉnh sửa. Nếu payload bị thay đổi hoặc secret key dùng để verify khác với key dùng để ký, token sẽ không vượt qua bước xác minh.

---

## 3. Cách sửa lỗi

Cách sửa là phải dùng cùng một Secret Key cho cả hai bước:

1. Tạo JWT.
2. Xác minh JWT.

Trong bài đã sửa, biến `key` được tạo một lần và dùng lại ở cả hai nơi:

```java
.signWith(key)
```

và:

```java
.verifyWith(key)
```

Nhờ đó, JJWT có thể xác minh chữ ký của token thành công và trích xuất được dữ liệu trong payload như `subject`, `userId`, và `roles`.

---

## 4. Kết quả sau khi sửa

Sau khi sửa code, chương trình sẽ:

1. Tạo JWT thành công.
2. Xác minh JWT thành công bằng đúng Secret Key.
3. In ra thông tin trong payload:

```text
JWT is valid and verified!
Subject: user@movieticket.com
User ID: 123
Roles: USER
```

Điều này chứng minh token được tạo đúng, chữ ký hợp lệ và thông tin trong payload có thể được đọc sau khi xác minh.
