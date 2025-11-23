<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>System Worker Monitor</title>
    <style>
        body {
            margin: 0;
            font-family: "Inter", sans-serif;
            background: #0f172a;
            color: #e2e8f0;
            min-height: 100vh;
        }

        .container {
            max-width: 1000px;
            margin: 0 auto;
            padding: 32px;
        }

        h1 {
            margin-bottom: 24px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: rgba(15, 23, 42, 0.9);
            border-radius: 16px;
            overflow: hidden;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.4);
        }

        th, td {
            padding: 14px 16px;
            text-align: left;
            font-size: 14px;
        }

        th {
            background: rgba(148, 163, 184, 0.1);
            letter-spacing: 0.08em;
            text-transform: uppercase;
            font-size: 12px;
        }

        tbody tr:nth-child(even) {
            background: rgba(30, 41, 59, 0.8);
        }

        tbody tr:hover {
            background: rgba(59, 130, 246, 0.2);
        }

        .state {
            font-weight: 600;
        }

        .state-PROCESSING {
            color: #60a5fa;
        }

        .state-IDLE {
            color: #cbd5f5;
        }

        .progress-wrapper {
            width: 150px;
            height: 10px;
            border-radius: 999px;
            background: rgba(148, 163, 184, 0.25);
            overflow: hidden;
            display: inline-block;
            margin-right: 6px;
        }

        .progress-bar {
            height: 100%;
            background: linear-gradient(90deg, #22d3ee, #3b82f6);
            width: 0;
            transition: width 0.3s ease;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>System Worker Monitor</h1>
    <table>
        <thead>
        <tr>
            <th>Worker</th>
            <th>State</th>
            <th>Current Job</th>
            <th>Progress</th>
            <th>Started At</th>
            <th>Last Update</th>
        </tr>
        </thead>
        <tbody id="worker-body">
        </tbody>
    </table>
</div>
<script>
    const bodyEl = document.getElementById("worker-body");

    function formatTime(timestamp) {
        if (!timestamp || timestamp <= 0) {
            return "-";
        }
        return new Date(timestamp).toLocaleTimeString();
    }

    function renderRow(worker) {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${worker.worker}</td>
            <td><span class="state state-${worker.state}">${worker.state}</span></td>
            <td>${worker.job === null ? "-" : worker.job}</td>
            <td>
                <div class="progress-wrapper">
                    <div class="progress-bar" style="width:${worker.progress}%"></div>
                </div>
                ${worker.progress}%
            </td>
            <td>${formatTime(worker.startedAt)}</td>
            <td>${formatTime(worker.lastUpdated)}</td>
        `;
        return tr;
    }

    function refreshWorkers() {
        fetch("${pageContext.request.contextPath}/system-workers-status")
            .then(res => res.json())
            .then(list => {
                bodyEl.innerHTML = "";
                list.forEach(worker => {
                    bodyEl.appendChild(renderRow(worker));
                });
                setTimeout(refreshWorkers, 1500);
            })
            .catch(() => setTimeout(refreshWorkers, 3000));
    }

    window.addEventListener("load", () => {
        refreshWorkers();
    });
</script>
</body>
</html>
