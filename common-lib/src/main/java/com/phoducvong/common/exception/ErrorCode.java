package com.phoducvong.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Common
    SUCCESS("COMMON-000", "Thành công", 200),
    VALIDATION_ERROR("COMMON-400", "Dữ liệu đầu vào không hợp lệ", 400),
    UNAUTHORIZED("COMMON-401", "Chưa xác thực hoặc phiên đăng nhập không hợp lệ", 401),
    FORBIDDEN("COMMON-403", "Bạn không có quyền truy cập chức năng này", 403),
    RESOURCE_NOT_FOUND("COMMON-404", "Không tìm thấy dữ liệu yêu cầu", 404),
    CONFLICT("COMMON-409", "Dữ liệu bị xung đột hoặc đã tồn tại", 409),
    DUPLICATE_REQUEST("COMMON-409-IDEM", "Yêu cầu trùng lặp đang được hoặc đã được xử lý", 409),
    TOO_MANY_REQUESTS("COMMON-429", "Quá nhiều yêu cầu, vui lòng thử lại sau", 429),
    INTERNAL_ERROR("COMMON-500", "Lỗi hệ thống nội bộ", 500),
    SERVICE_UNAVAILABLE("COMMON-503", "Dịch vụ tạm thời gián đoạn, vui lòng thử lại", 503),

    // Auth & User (SRS Section 4.2: MSG-AUTH-*)
    AUTH_INVALID_CREDENTIALS("MSG-AUTH-002", "Email, số điện thoại hoặc mật khẩu không chính xác", 401),
    AUTH_ACCOUNT_LOCKED("MSG-AUTH-003", "Tài khoản bị khóa tạm thời do đăng nhập sai quá số lần cho phép", 423),
    AUTH_TOKEN_EXPIRED("MSG-AUTH-005", "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại", 401),
    AUTH_TOKEN_INVALID("MSG-AUTH-006", "Token xác thực không hợp lệ", 401),
    USER_ALREADY_EXISTS("MSG-USER-003", "Email hoặc số điện thoại đã được đăng ký", 409),
    ROLE_ESCALATION_DENIED("MSG-USER-002", "Manager không được gán quyền vượt cấp hoặc thao tác ngoài phạm vi cửa hàng", 403),

    // Catalog & Menu (MSG-MENU-*, MSG-OPTION-*)
    PRODUCT_NOT_FOUND("MSG-MENU-002", "Không tìm thấy món ăn", 404),
    PRODUCT_SOLD_OUT("MSG-ORDER-002", "Một số món đã hết hàng, vui lòng cập nhật giỏ hàng", 409),
    REQUIRED_OPTION_MISSING("MSG-OPTION-001", "Vui lòng chọn đầy đủ các tùy chọn bắt buộc trước khi thêm món", 400),
    INVALID_PRICE("MSG-ADMIN-003", "Giá bán không hợp lệ (không được âm)", 400),
    DATA_IN_USE("MSG-ADMIN-002", "Không thể xóa dữ liệu vì đang được liên kết với dữ liệu nghiệp vụ khác", 409),

    // Order & POS (MSG-ORDER-*, MSG-POS-*)
    CART_EMPTY("MSG-CART-002", "Giỏ hàng đang trống", 400),
    ORDER_NOT_FOUND("MSG-ORDER-006", "Không tìm thấy đơn hàng", 404),
    ORDER_INVALID_TRANSITION("MSG-ORDER-007", "Không thể chuyển trạng thái đơn hàng ngược hoặc bỏ qua quy trình", 409),
    ORDER_CANNOT_CANCEL("MSG-ORDER-008", "Đơn hàng đã được xác nhận, không thể tự hủy trực tuyến", 409),
    TABLE_HAS_OPEN_ORDER("MSG-POS-001", "Bàn đang có đơn mở, không thể xóa hoặc chuyển sang trạng thái trống", 409),

    // Payment & Voucher (MSG-VOUCHER-*, MSG-PAY-*)
    VOUCHER_INVALID("MSG-VOUCHER-002", "Mã giảm giá đã hết hạn, hết lượt sử dụng hoặc không đủ điều kiện áp dụng", 400),
    PAYMENT_FAILED("MSG-PAY-002", "Thanh toán thất bại hoặc đã bị hủy", 400),
    PAYMENT_CHECKSUM_INVALID("MSG-PAY-004", "Chữ ký bảo mật giao dịch không hợp lệ", 400),

    // Kitchen & Inventory (MSG-STOCK-*, MSG-SHIFT-*)
    STOCK_INSUFFICIENT("MSG-STOCK-003", "Số lượng xuất vượt quá tồn kho hiện tại", 409),
    SHIFT_OVERLAP("MSG-SHIFT-002", "Ca làm việc bị trùng lịch phân công", 409);

    private final String code;
    private final String defaultMessage;
    private final int httpStatus;
}
