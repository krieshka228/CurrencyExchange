<%@page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Привет друган</title>
</head>
<body>
<h1>Здарова друг</h1>
<%@ page import="com.kirieshka.TestClass" %>
<%TestClass testClass = new TestClass();
    %>
<%=testClass.testReturn()%>
<p>
</p>
</body>
</html>