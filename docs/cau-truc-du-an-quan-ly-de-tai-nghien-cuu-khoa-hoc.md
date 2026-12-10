# Cấu trúc dự án Quản lý đề tài nghiên cứu khoa học

## 1. Mục tiêu

Tài liệu này mô tả cấu trúc thư mục đề xuất cho dự án **Quản lý đề tài
nghiên cứu khoa học**, sử dụng:

-   **Frontend:** ReactJS + TypeScript + Vite
-   **Backend:** Java + Spring Boot + Maven
-   **Database:** MySQL
-   **Công cụ phát triển:** Visual Studio Code, IntelliJ IDEA, MySQL
    Workbench
-   **Quản lý mã nguồn:** Git và GitHub

Mục tiêu của cấu trúc là tách biệt Frontend, Backend và Database; tổ
chức mã nguồn rõ ràng; thuận tiện bảo trì, kiểm thử và mở rộng.

## 2. Nguyên tắc thiết kế

1.  Frontend và Backend nằm trong hai thư mục riêng.
2.  Frontend chịu trách nhiệm hiển thị giao diện, quản lý trạng thái
    giao diện và gọi API.
3.  Backend chịu trách nhiệm xác thực, phân quyền, xử lý nghiệp vụ và
    truy cập dữ liệu.
4.  MySQL lưu trữ dữ liệu của hệ thống.
5.  Các lớp Backend được phân chia theo trách nhiệm: Controller,
    Service, Repository, Entity và DTO.
6.  Frontend được tổ chức theo cả nhóm chức năng dùng chung và nhóm
    nghiệp vụ.
7.  Chỉ tạo thư mục hoặc tệp khi bắt đầu triển khai phần tương ứng;
    không cần tạo hàng loạt tệp rỗng từ đầu.

## 3. Cấu trúc tổng thể

``` text
quan-ly-de-tai-nghien-cuu-khoa-hoc/
│
├── frontend/                 # Mã nguồn ReactJS + TypeScript
│
├── backend/                  # Mã nguồn Java + Spring Boot
│
├── database/                 # SQL, migration và dữ liệu mẫu
│
├── docs/                     # Tài liệu dự án, sơ đồ và đặc tả
│
├── .gitignore                # Các tệp/thư mục không đưa lên Git
└── README.md                 # Giới thiệu và hướng dẫn chạy dự án
```

### Ý nghĩa các thư mục cấp cao

  -----------------------------------------------------------------------
  Thư mục                             Trách nhiệm
  ----------------------------------- -----------------------------------
  `frontend/`                         Xây dựng giao diện và tương tác với
                                      người dùng

  `backend/`                          Cung cấp REST API và xử lý nghiệp
                                      vụ

  `database/`                         Lưu các script SQL, migration và dữ
                                      liệu mẫu

  `docs/`                             Lưu tài liệu phân tích, thiết kế,
                                      UML, ERD và hướng dẫn

  `README.md`                         Giới thiệu dự án, công nghệ và cách
                                      cài đặt/chạy

  `.gitignore`                        Loại bỏ file build, file môi trường
                                      và cấu hình cá nhân khỏi Git
  -----------------------------------------------------------------------

## 4. Cấu trúc Frontend

Frontend sử dụng ReactJS, TypeScript và Vite.

``` text
frontend/
├── public/
├── src/
│   ├── @types/
│   ├── api/
│   ├── assets/
│   ├── components/
│   ├── features/
│   ├── hooks/
│   ├── layouts/
│   ├── pages/
│   ├── routes/
│   ├── templates/
│   ├── themes/
│   ├── utils/
│   ├── validators/
│   ├── App.tsx
│   └── main.tsx
│
├── .env.example
├── .gitignore
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

### 4.1. Giải thích các thư mục

  -----------------------------------------------------------------------
  Thư mục/tệp                         Chức năng
  ----------------------------------- -----------------------------------
  `public/`                           Tài nguyên tĩnh được phục vụ trực
                                      tiếp

  `@types/`                           TypeScript type/interface dùng
                                      chung

  `api/`                              Cấu hình Axios, API client và các
                                      hàm gọi API dùng chung

  `assets/`                           Hình ảnh, biểu tượng, font và tài
                                      nguyên giao diện

  `components/`                       Component dùng chung, không gắn
                                      riêng với một nghiệp vụ

  `features/`                         Mã nguồn được tổ chức theo từng
                                      chức năng nghiệp vụ

  `hooks/`                            Custom React Hooks dùng chung

  `layouts/`                          Khung giao diện như AdminLayout,
                                      AuthLayout

  `pages/`                            Các trang được gắn với route

  `routes/`                           Khai báo route, route bảo vệ và
                                      điều hướng

  `templates/`                        Mẫu bố cục hoặc mẫu giao diện có
                                      thể tái sử dụng

  `themes/`                           Cấu hình theme, màu sắc và kiểu
                                      hiển thị

  `utils/`                            Hàm tiện ích dùng chung

  `validators/`                       Quy tắc kiểm tra dữ liệu, có thể
                                      dùng Zod

  `App.tsx`                           Component gốc của ứng dụng

  `main.tsx`                          Điểm khởi chạy React

  `.env.example`                      Mẫu biến môi trường, không chứa
                                      thông tin bí mật thật
  -----------------------------------------------------------------------

### 4.2. Tổ chức thư mục `features/`

Các chức năng nghiệp vụ nên được tách thành module riêng:

``` text
features/
├── auth/
├── users/
├── research-topics/
├── registrations/
├── approvals/
├── assignments/
├── progress/
├── evaluations/
├── documents/
└── notifications/
```

Ý nghĩa dự kiến:

  Module               Chức năng
  -------------------- ----------------------------------------------------
  `auth/`              Đăng nhập, đăng xuất, thông tin phiên đăng nhập
  `users/`             Quản lý tài khoản và hồ sơ người dùng
  `research-topics/`   Quản lý đề tài nghiên cứu
  `registrations/`     Đăng ký đề tài và tiếp nhận đăng ký
  `approvals/`         Xét duyệt đề tài hoặc hồ sơ
  `assignments/`       Phân công người thực hiện, hướng dẫn hoặc nhiệm vụ
  `progress/`          Cập nhật và theo dõi tiến độ
  `evaluations/`       Hội đồng, đánh giá và nghiệm thu
  `documents/`         Hồ sơ và tệp đính kèm
  `notifications/`     Thông báo trong hệ thống

Một feature có thể chứa các phần cần thiết như `components/`, `hooks/`,
`services/`, `types/` và `schemas/`. Không bắt buộc feature nào cũng
phải có đầy đủ tất cả các thư mục này.

Ví dụ:

``` text
features/
└── research-topics/
    ├── components/
    ├── hooks/
    ├── services/
    ├── types/
    └── schemas/
```

**Quy ước:** Component chỉ phục vụ một nghiệp vụ nên đặt trong feature
tương ứng. Component dùng lại ở nhiều nghiệp vụ mới đặt trong
`src/components/`.

## 5. Cấu trúc Backend

Backend sử dụng Java, Spring Boot và Maven. Cấu trúc package đề xuất:

``` text
backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ute/researchmanagement/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── enums/
│   │   │       ├── exception/
│   │   │       ├── mapper/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       ├── service/
│   │   │       ├── util/
│   │   │       └── ResearchManagementApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── application-prod.properties
│   │
│   └── test/
│
├── .gitignore
└── pom.xml
```

### 5.1. Giải thích các package

  -----------------------------------------------------------------------
  Package                             Trách nhiệm
  ----------------------------------- -----------------------------------
  `config/`                           Cấu hình ứng dụng, CORS, cấu hình
                                      bean và các thành phần dùng chung

  `controller/`                       Tiếp nhận HTTP request, gọi service
                                      và trả HTTP response

  `dto/`                              Các đối tượng Request DTO và
                                      Response DTO

  `entity/`                           Các lớp ánh xạ dữ liệu với bảng
                                      trong MySQL

  `enums/`                            Các giá trị cố định như trạng thái
                                      đề tài, vai trò, trạng thái đăng ký

  `exception/`                        Exception tùy chỉnh và xử lý lỗi
                                      tập trung

  `mapper/`                           Chuyển đổi giữa Entity, DTO và các
                                      đối tượng liên quan

  `repository/`                       Truy vấn và thao tác dữ liệu thông
                                      qua Spring Data JPA

  `security/`                         Cấu hình Spring Security, JWT, xác
                                      thực và phân quyền

  `service/`                          Xử lý nghiệp vụ của hệ thống

  `util/`                             Các tiện ích dùng chung

  `src/test/`                         Unit test và integration test

  `resources/`                        Cấu hình và tài nguyên của ứng dụng

  `pom.xml`                           Khai báo dependency và cấu hình
                                      Maven
  -----------------------------------------------------------------------

### 5.2. Vai trò của các lớp trong một luồng xử lý

Ví dụ: Người dùng tạo đề tài nghiên cứu.

``` text
Client (React)
     |
     | HTTP POST /api/research-topics
     v
ResearchTopicController
     |
     | Gọi phương thức nghiệp vụ
     v
ResearchTopicService
     |
     | Kiểm tra nghiệp vụ, xử lý dữ liệu
     v
ResearchTopicRepository
     |
     | Spring Data JPA
     v
MySQL Database
```

Vai trò cụ thể:

-   **Controller:** Nhận request, kiểm tra đầu vào ở mức phù hợp và trả
    response.
-   **Service:** Chứa quy tắc nghiệp vụ, điều phối các thao tác.
-   **Repository:** Làm việc với dữ liệu.
-   **Entity:** Biểu diễn dữ liệu được ánh xạ với database.
-   **DTO:** Định nghĩa dữ liệu đầu vào và đầu ra của API.
-   **Mapper:** Chuyển đổi dữ liệu giữa các lớp khi cần.

Không nên trả Entity trực tiếp cho Frontend trong các API nghiệp vụ
thông thường. Nên dùng DTO để kiểm soát dữ liệu trao đổi.

### 5.3. Tổ chức theo module khi hệ thống phát triển

Ban đầu, có thể dùng các package phân tầng như cấu trúc ở mục 5. Khi số
lượng lớp tăng lên, cần tránh để một package chứa quá nhiều lớp không
liên quan.

Có thể chuyển dần sang tổ chức theo nghiệp vụ:

``` text
com/ute/researchmanagement/
├── auth/
│   ├── controller/
│   ├── service/
│   └── dto/
├── user/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   └── dto/
├── researchtopic/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   └── dto/
├── registration/
├── evaluation/
├── notification/
├── config/
├── security/
├── exception/
└── ResearchManagementApplication.java
```

Đây là một phương án tổ chức khác, không cần kết hợp máy móc với cấu
trúc phân tầng ban đầu. Nên chọn một cách nhất quán theo quy mô dự án.
Với giai đoạn đầu của đồ án, cấu trúc phân tầng ở mục 5 dễ tiếp cận hơn.

## 6. Cấu trúc Database

Thư mục `database/` dùng để lưu các script SQL và tài liệu liên quan:

``` text
database/
├── schema.sql
├── data.sql
└── migrations/
```

  -----------------------------------------------------------------------
  Tệp/thư mục                         Chức năng
  ----------------------------------- -----------------------------------
  `schema.sql`                        Tạo database, bảng, khóa chính,
                                      khóa ngoại và index nếu cần

  `data.sql`                          Dữ liệu mẫu phục vụ phát triển và
                                      kiểm thử

  `migrations/`                       Các script thay đổi cấu trúc
                                      database theo phiên bản
  -----------------------------------------------------------------------

Database sử dụng MySQL. Có thể quản lý và kiểm tra dữ liệu bằng MySQL
Workbench.

Nếu dự án sử dụng Flyway hoặc Liquibase để quản lý migration, cần thống
nhất một công cụ và quy trình migration. Không nên để nhiều nguồn script
thay đổi schema độc lập, gây khó kiểm soát phiên bản database.

## 7. Tài liệu dự án

Thư mục `docs/` có thể tổ chức như sau:

``` text
docs/
├── requirements/
├── diagrams/
│   ├── use-case/
│   ├── class/
│   ├── sequence/
│   └── erd/
├── api/
└── user-guide/
```

Nội dung dự kiến:

-   `requirements/`: Đặc tả yêu cầu chức năng và phi chức năng.
-   `diagrams/`: Sơ đồ Use Case, Class, Sequence và ERD.
-   `api/`: Tài liệu mô tả API.
-   `user-guide/`: Hướng dẫn sử dụng hệ thống.

Có thể điều chỉnh các thư mục tài liệu theo yêu cầu thực tế của báo cáo
và giảng viên.

## 8. Quy ước phát triển

### 8.1. Quy ước đặt tên

  Thành phần             Quy ước                         Ví dụ
  ---------------------- ------------------------------- -------------------------
  React component        PascalCase                      `ResearchTopicList.tsx`
  React hook             camelCase, bắt đầu bằng `use`   `useResearchTopics.ts`
  Hàm/biến TypeScript    camelCase                       `getResearchTopics`
  Type/interface         PascalCase                      `ResearchTopicResponse`
  Java class             PascalCase                      `ResearchTopicService`
  Java method/variable   camelCase                       `createResearchTopic`
  Java package           chữ thường                      `researchtopic`
  SQL table/column       snake_case                      `research_topic`

Nên sử dụng tiếng Anh nhất quán cho tên package, class, function, biến
và API endpoint.

### 8.2. Quy ước cấu hình môi trường

-   Không commit mật khẩu database, JWT secret, API key hoặc thông tin
    bí mật lên GitHub.
-   Tạo file mẫu như `.env.example` cho Frontend.
-   Dùng biến môi trường hoặc cơ chế cấu hình phù hợp của Spring Boot
    cho Backend.
-   Có thể cung cấp file cấu hình mẫu với giá trị minh họa, nhưng không
    đưa thông tin đăng nhập thật vào repository.
-   Phân biệt cấu hình phát triển và triển khai bằng profile phù hợp.

### 8.3. Quy ước Git

Một số commit message có thể sử dụng:

``` text
chore: initialize project structure
feat: implement user authentication
feat: add research topic management
feat: add registration management
fix: correct research topic validation
refactor: improve research topic service
docs: update project setup guide
test: add research topic service tests
```

Không commit các thư mục hoặc tệp sinh tự động như `node_modules/`,
`dist/`, `target/`, file `.env` chứa bí mật và các cấu hình IDE cá nhân
không cần thiết.

## 9. Công nghệ và công cụ

  Hạng mục                 Công nghệ/công cụ
  ------------------------ -----------------------------------------
  Frontend                 ReactJS, TypeScript, Vite
  Điều hướng               React Router
  Gọi API                  Axios
  Quản lý dữ liệu server   TanStack Query
  Validate                 Zod
  Backend                  Java, Spring Boot
  Build Backend            Maven
  ORM                      Spring Data JPA / Hibernate
  Bảo mật                  Spring Security, JWT
  Database                 MySQL
  Quản lý database         MySQL Workbench
  IDE Frontend             Visual Studio Code hoặc Antigravity IDE
  IDE Backend              IntelliJ IDEA
  Version control          Git, GitHub

Các thư viện cụ thể có thể được bổ sung hoặc thay đổi theo yêu cầu triển
khai.

## 10. Trình tự triển khai đề xuất

Nên triển khai theo từng giai đoạn để dễ kiểm soát:

1.  Clone repository GitHub về máy.
2.  Tạo cấu trúc thư mục cấp cao: `frontend/`, `backend/`, `database/`,
    `docs/`.
3.  Khởi tạo ReactJS + TypeScript + Vite trong `frontend/`.
4.  Khởi tạo Spring Boot + Maven trong `backend/`.
5.  Tạo database MySQL và thiết kế ERD.
6.  Viết schema và cấu hình kết nối Spring Boot với MySQL.
7.  Xây dựng cấu trúc Backend: Entity, Repository, DTO, Service,
    Controller.
8.  Xây dựng đăng nhập, JWT và phân quyền.
9.  Xây dựng từng module nghiệp vụ.
10. Tích hợp Frontend với Backend thông qua REST API.
11. Viết kiểm thử, kiểm tra luồng nghiệp vụ và xử lý lỗi.
12. Cập nhật README, tài liệu và đẩy mã nguồn lên GitHub.

## 11. Kết luận

Cấu trúc đề xuất kế thừa cách tổ chức Frontend trong hình tham khảo,
đồng thời điều chỉnh Backend cho đúng với công nghệ Java Spring Boot và
MySQL.

Cấu trúc này phù hợp để bắt đầu phát triển một ứng dụng quản lý đề tài
nghiên cứu khoa học theo mô hình Frontend -- Backend tách biệt. Nó giúp
phân chia trách nhiệm rõ ràng, thuận tiện cho việc kiểm thử, bảo trì và
mở rộng.

**Lưu ý:** Đây là cấu trúc định hướng ban đầu. Trong quá trình triển
khai, chỉ nên bổ sung package, thư mục và tệp khi có nhu cầu thực tế,
tránh tạo quá nhiều thành phần rỗng hoặc phức tạp hóa kiến trúc quá sớm.
