# Mock Server

Mock API server sử dụng json-server để phát triển và test ứng dụng.

## Cài đặt

```bash
cd mock-server
npm install
```

## Chạy server

### Chế độ cơ bản
```bash
npm start
```
Server sẽ chạy tại `http://localhost:3000`

### Chế độ với custom routes
```bash
npm run start:routes
```

### Chế độ với middlewares và custom endpoints
```bash
npm run start:middlewares
```

## API Endpoints

### Users
- `GET /users` - Lấy danh sách users
- `GET /users/:id` - Lấy thông tin user theo ID
- `POST /users` - Tạo user mới
- `PUT /users/:id` - Cập nhật user
- `DELETE /users/:id` - Xóa user

### Posts
- `GET /posts` - Lấy danh sách bài viết
- `GET /posts/:id` - Lấy bài viết theo ID
- `GET /posts?userId=:id` - Lấy bài viết của user
- `POST /posts` - Tạo bài viết mới
- `PUT /posts/:id` - Cập nhật bài viết
- `DELETE /posts/:id` - Xóa bài viết

### Comments
- `GET /comments` - Lấy danh sách comments
- `GET /comments/:id` - Lấy comment theo ID
- `GET /comments?postId=:id` - Lấy comments của bài viết
- `POST /comments` - Tạo comment mới
- `PUT /comments/:id` - Cập nhật comment
- `DELETE /comments/:id` - Xóa comment

### Products
- `GET /products` - Lấy danh sách sản phẩm
- `GET /products/:id` - Lấy sản phẩm theo ID
- `GET /products?category=:category` - Lọc theo category
- `POST /products` - Tạo sản phẩm mới
- `PUT /products/:id` - Cập nhật sản phẩm
- `DELETE /products/:id` - Xóa sản phẩm

### Custom Endpoints
- `POST /api/login` - Mock login endpoint
  ```json
  {
    "email": "user@example.com",
    "password": "password"
  }
  ```

- `GET /api/health` - Health check endpoint

## Query Parameters

Json-server hỗ trợ nhiều query parameters:

### Filter
```
GET /posts?userId=1
GET /products?category=electronics
```

### Pagination
```
GET /posts?_page=1&_limit=10
```

### Sort
```
GET /posts?_sort=views&_order=desc
GET /users?_sort=name&_order=asc
```

### Search (Full-text)
```
GET /posts?q=json-server
```

### Operators
```
GET /posts?views_gte=100  (greater than or equal)
GET /posts?views_lte=200  (less than or equal)
GET /products?price_gte=1000000&price_lte=5000000
```

### Relationships
```
GET /posts?_embed=comments  (include comments)
GET /comments?_expand=post  (include post)
GET /users?_embed=posts     (include posts)
```

## Custom Routes

File `routes.json` định nghĩa các route tùy chỉnh:

```json
{
  "/api/*": "/$1",
  "/api/users/:id/posts": "/posts?userId=:id",
  "/api/posts/:id/comments": "/comments?postId=:id"
}
```

Ví dụ sử dụng:
- `GET /api/users` → `/users`
- `GET /api/users/1/posts` → `/posts?userId=1`
- `GET /api/posts/1/comments` → `/comments?postId=1`

## Features

- ✅ RESTful API đầy đủ
- ✅ Hỗ trợ CORS
- ✅ Pagination, sorting, filtering
- ✅ Full-text search
- ✅ Custom routes
- ✅ Custom middlewares
- ✅ Simulated network delay (500ms)
- ✅ Mock authentication
- ✅ Auto-save data to db.json

## Lưu ý

- Dữ liệu sẽ được lưu tự động vào file `db.json`
- Server có delay 500ms để mô phỏng network latency
- POST/PUT/DELETE yêu cầu Authorization header (khi chạy với middlewares)
- Có thể tùy chỉnh port bằng biến môi trường: `PORT=4000 npm start`
