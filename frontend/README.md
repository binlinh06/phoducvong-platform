# Frontend — Phở Bò Đức Vọng (1 Codebase, 3 Layout theo Vai trò)

Thư mục này được giữ chỗ sẵn trong Mono-repo cho ứng dụng Frontend Mobile-first (khởi tạo từ **Tuần 2 — T05**).

- **Thiết kế chuẩn & Design System:** Figma `Pho-bo-Duc-Vong` + `pho-bo-mvp-ui/design-system/pho-bo-duc-vong/MASTER.md` (WCAG 2.1 AA).
- **3 phân hệ giao diện:**
  1. Khách hàng (`Customer` / `Guest QR` `DINE_IN_QR`)
  2. Quầy / Bếp (`Staff` / `POS` / `KDS`)
  3. Quản lý & Quản trị (`Manager` / `Admin`)
- **API Base URL:** gọi tập trung qua `api-gateway` (`http://localhost:8080/api/v1/...`).
