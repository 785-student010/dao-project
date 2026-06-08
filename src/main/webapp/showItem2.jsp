<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Show All Items</title>
</head>
<body>

	<jsp:include page="/itemForm.jsp" /><!-- item formを読み込む -->
	<hr>

	<table border="1">
	<tr><td>NO</td><td>商品名</td><td>値段</td></tr>

	<c:forEach items="${items}" var="item"><!-- 拡張for文 -->
		<tr><td>${item.code}</td><td>${item.name}</td><td>${item.price}</td></tr>
	</c:forEach>
	</table>
</body>
</html>