<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.urldownloader.model.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String username = currentUser != null ? currentUser.getUsername() : "User";
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Trang chủ - URL Downloader</title>
    <style>
        body {
            font-family: "Segoe UI", Arial, sans-serif;
            margin: 0;
            background: linear-gradient(135deg, #141e30, #243b55);
            color: #f0f4ff;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .card {
            background: rgba(255, 255, 255, 0.08);
            padding: 32px;
            border-radius: 16px;
            box-shadow: 0 15px 40px rgba(0, 0, 0, 0.4);
            width: 360px;
            text-align: center;
            backdrop-filter: blur(6px);
        }

        h1 {
            margin-top: 0;
            font-size: 24px;
            letter-spacing: 0.5px;
        }

        .actions {
            list-style: none;
            padding: 0;
            margin: 24px 0 0;
        }

        .actions li {
            margin: 12px 0;
        }

        .btn {
            display: inline-block;
            width: 100%;
            padding: 12px 0;
            border-radius: 8px;
            border: none;
            text-decoration: none;
            color: #fff;
            font-weight: 600;
            background: linear-gradient(135deg, #42a5f5, #4776e6);
            transition: transform 0.2s, box-shadow 0.2s;
        }

        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(71, 118, 230, 0.4);
        }
    </style>
</head>
<body>
<div class="card">
    <h1>Xin chào, <%= username %> 👋</h1>
    <p style="margin-bottom: 0;">Chọn thao tác để bắt đầu làm việc</p>
    <ul class="actions">
        <li><a class="btn" href="<%= contextPath %>/analysis/create">Tạo job phân tích URL</a></li>
        <li><a class="btn" href="<%= contextPath %>/my-jobs">Quản lý job</a></li>
        <li><a class="btn" href="<%= contextPath %>/logout">Đăng xuất</a></li>
    </ul>
</div>
</body>
</html>
