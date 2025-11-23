<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.urldownloader.model.bean.AnalysisJob" %>
<%
    AnalysisJob job = (AnalysisJob) request.getAttribute("job");
    String summary = job != null ? job.getResultSummary() : "";
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Kết quả phân tích</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", "Roboto", sans-serif;
            background: #f7f7f7;
            color: #1f2933;
        }

        .container {
            max-width: 900px;
            margin: 0 auto;
            padding: 24px;
        }

        .card {
            background: #ffffff;
            padding: 16px;
            border-radius: 8px;
            box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
            margin-bottom: 12px;
        }

        .section-title {
            font-size: 20px;
            font-weight: bold;
            margin-top: 24px;
            border-left: 4px solid #4285f4;
            padding-left: 8px;
        }

        .group-title {
            background: #ffeccc;
            padding: 8px;
            margin-top: 20px;
            font-weight: bold;
            border-radius: 6px;
        }

        .mono {
            font-family: "Consolas", "Courier New", monospace;
            white-space: pre-wrap;
            font-size: 14px;
        }

        .total-card {
            background: #eaf2ff;
            border: 1px solid #c6dbff;
        }

        .column-card {
            padding: 12px;
            border-left: 4px solid #d0e6ff;
            margin-bottom: 10px;
        }

        .column-header {
            background: #e6f0ff;
            padding: 8px;
            border-radius: 6px;
            font-weight: 600;
            margin-bottom: 8px;
        }

        ul {
            margin: 0;
            padding-left: 20px;
        }

        .indent-line {
            margin-left: 16px;
            color: #4b5563;
        }

        table.group-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 8px;
        }

        table.group-table th,
        table.group-table td {
            border: 1px solid #e5e7eb;
            padding: 8px;
            text-align: left;
            font-size: 14px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>Kết quả phân tích</h1>
    <div id="summary-root"></div>
</div>
<script>
    (function () {
        var raw = `<%= summary == null ? "" : summary.replace("\\", "\\\\").replace("`", "\\`") %>`;
        var lines = raw.split(/\r?\n/);
        var root = document.getElementById("summary-root");
        var currentColumnContainer = null;
        var currentGroupTable = null;

        function createCard(className) {
            var div = document.createElement("div");
            div.className = "card " + (className || "");
            root.appendChild(div);
            return div;
        }

        function startColumnSection(title) {
            currentColumnContainer = createCard("column-card");
            var header = document.createElement("div");
            header.className = "column-header";
            header.textContent = title;
            currentColumnContainer.appendChild(header);
        }

        function appendColumnLine(text) {
            if (!currentColumnContainer) {
                currentColumnContainer = createCard("column-card");
            }
            var p = document.createElement("div");
            p.className = "mono indent-line";
            p.textContent = text.trim();
            currentColumnContainer.appendChild(p);
        }

        function startGroupSection(title) {
            currentGroupTable = null;
            var card = createCard();
            var header = document.createElement("div");
            header.className = "group-title";
            header.textContent = title;
            card.appendChild(header);
            currentGroupTable = document.createElement("table");
            currentGroupTable.className = "group-table";
            var thead = document.createElement("thead");
            var tr = document.createElement("tr");
            ["Giá trị", "Thống kê"].forEach(function (h) {
                var th = document.createElement("th");
                th.textContent = h;
                tr.appendChild(th);
            });
            thead.appendChild(tr);
            currentGroupTable.appendChild(thead);
            currentGroupTable.appendChild(document.createElement("tbody"));
            card.appendChild(currentGroupTable);
        }

        function appendGroupLine(line) {
            if (!currentGroupTable) {
                return;
            }
            var parts = line.split(":");
            var key = parts.shift();
            var stats = parts.join(":").trim();
            var statItems = stats.split(",").map(function (item) {
                return item.trim();
            }).filter(function (item) {
                return item.length > 0;
            });
            var tr = document.createElement("tr");
            var tdKey = document.createElement("td");
            tdKey.textContent = key.trim();
            var tdStats = document.createElement("td");
            var list = document.createElement("ul");
            list.style.margin = "0";
            list.style.paddingLeft = "18px";
            statItems.forEach(function (item) {
                var li = document.createElement("li");
                li.textContent = item;
                list.appendChild(li);
            });
            if (statItems.length === 0) {
                tdStats.textContent = stats;
            } else {
                tdStats.appendChild(list);
            }
            tr.appendChild(tdKey);
            tr.appendChild(tdStats);
            currentGroupTable.querySelector("tbody").appendChild(tr);
        }

        lines.forEach(function (line) {
            var trimmed = line.trim();
            if (!trimmed) {
                currentColumnContainer = null;
                currentGroupTable = null;
                return;
            }

            if (trimmed.startsWith("Total rows:")) {
                var card = createCard("total-card");
                card.textContent = trimmed;
                return;
            }

            if (trimmed === "Column profiles:") {
                var title = document.createElement("div");
                title.className = "section-title";
                title.textContent = "Column profiles";
                root.appendChild(title);
                return;
            }

            if (trimmed.startsWith("- ")) {
                startColumnSection(trimmed.substring(2).trim());
                return;
            }

            if (line.startsWith("    ")) {
                appendColumnLine(trimmed);
                return;
            }

            if (trimmed.startsWith("==== GROUP BY")) {
                var title = document.createElement("div");
                title.className = "section-title";
                title.textContent = "Group-by summary";
                if (!root.querySelector(".section-title.group")) {
                    title.classList.add("group");
                    root.appendChild(title);
                }
                startGroupSection(trimmed.replace(/====/g, "").trim());
                return;
            }

            if (currentGroupTable) {
                appendGroupLine(trimmed);
                return;
            }

            var fallback = createCard();
            fallback.classList.add("mono");
            fallback.textContent = trimmed;
        });
    })();
</script>
</body>
</html>
