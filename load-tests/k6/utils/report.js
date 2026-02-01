/**
 * k6 부하 테스트 리포트 유틸리티
 * HTML 및 텍스트 리포트 생성
 */

/**
 * 텍스트 요약 생성
 */
export function textSummary(data, title = 'Load Test') {
  const { metrics } = data;
  let output = `\n=== ${title} Summary ===\n\n`;

  // 기본 메트릭
  output += `Total Requests: ${metrics.http_reqs?.values?.count || 0}\n`;
  output += `Failed Requests: ${((metrics.http_req_failed?.values?.rate || 0) * 100).toFixed(2)}%\n`;
  output += `\n--- Response Time ---\n`;
  output += `  Avg: ${metrics.http_req_duration?.values?.avg?.toFixed(2) || 0}ms\n`;
  output += `  Min: ${metrics.http_req_duration?.values?.min?.toFixed(2) || 0}ms\n`;
  output += `  Max: ${metrics.http_req_duration?.values?.max?.toFixed(2) || 0}ms\n`;
  output += `  P50: ${metrics.http_req_duration?.values?.['p(50)']?.toFixed(2) || 0}ms\n`;
  output += `  P90: ${metrics.http_req_duration?.values?.['p(90)']?.toFixed(2) || 0}ms\n`;
  output += `  P95: ${metrics.http_req_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `  P99: ${metrics.http_req_duration?.values?.['p(99)']?.toFixed(2) || 0}ms\n`;

  // VU 정보
  output += `\n--- Virtual Users ---\n`;
  output += `  Max VUs: ${metrics.vus_max?.values?.value || 0}\n`;
  output += `  Iterations: ${metrics.iterations?.values?.count || 0}\n`;

  // 데이터 전송량
  output += `\n--- Data Transfer ---\n`;
  output += `  Received: ${formatBytes(metrics.data_received?.values?.count || 0)}\n`;
  output += `  Sent: ${formatBytes(metrics.data_sent?.values?.count || 0)}\n`;

  // 임계값 결과
  if (data.thresholds) {
    output += `\n--- Thresholds ---\n`;
    for (const [name, result] of Object.entries(data.thresholds)) {
      const status = result.ok ? '✓' : '✗';
      output += `  ${status} ${name}\n`;
    }
  }

  return output;
}

/**
 * HTML 리포트 생성
 */
export function htmlReport(data, title = 'Load Test', testName = 'test') {
  const { metrics, thresholds } = data;
  const timestamp = new Date().toISOString();

  const passedThresholds = thresholds
    ? Object.values(thresholds).filter((t) => t.ok).length
    : 0;
  const totalThresholds = thresholds ? Object.keys(thresholds).length : 0;
  const allPassed = passedThresholds === totalThresholds;

  return `<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${title} - k6 Load Test Report</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f5f5f5; color: #333; line-height: 1.6; }
    .container { max-width: 1200px; margin: 0 auto; padding: 20px; }
    .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 40px 20px; border-radius: 12px; margin-bottom: 20px; }
    .header h1 { font-size: 2rem; margin-bottom: 10px; }
    .header .meta { opacity: 0.9; font-size: 0.9rem; }
    .status { display: inline-block; padding: 6px 16px; border-radius: 20px; font-weight: 600; margin-top: 10px; }
    .status.pass { background: #10b981; }
    .status.fail { background: #ef4444; }
    .card { background: white; border-radius: 12px; padding: 24px; margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
    .card h2 { font-size: 1.25rem; margin-bottom: 16px; color: #374151; border-bottom: 2px solid #e5e7eb; padding-bottom: 8px; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; }
    .metric { background: #f9fafb; padding: 16px; border-radius: 8px; }
    .metric .label { font-size: 0.85rem; color: #6b7280; margin-bottom: 4px; }
    .metric .value { font-size: 1.5rem; font-weight: 700; color: #111827; }
    .metric .unit { font-size: 0.85rem; color: #6b7280; }
    .metric.highlight { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
    .metric.highlight .label, .metric.highlight .unit { color: rgba(255,255,255,0.8); }
    .metric.highlight .value { color: white; }
    .metric.warn { border-left: 4px solid #f59e0b; }
    .metric.error { border-left: 4px solid #ef4444; }
    .metric.success { border-left: 4px solid #10b981; }
    table { width: 100%; border-collapse: collapse; margin-top: 12px; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #e5e7eb; }
    th { background: #f9fafb; font-weight: 600; color: #374151; }
    .threshold-pass { color: #10b981; }
    .threshold-fail { color: #ef4444; font-weight: 600; }
    .footer { text-align: center; padding: 20px; color: #6b7280; font-size: 0.85rem; }
    @media (max-width: 768px) {
      .header h1 { font-size: 1.5rem; }
      .grid { grid-template-columns: 1fr 1fr; }
    }
  </style>
</head>
<body>
  <div class="container">
    <div class="header">
      <h1>${title}</h1>
      <div class="meta">Generated: ${timestamp}</div>
      <div class="meta">Test: ${testName}</div>
      <span class="status ${allPassed ? 'pass' : 'fail'}">${allPassed ? 'All Thresholds Passed' : 'Some Thresholds Failed'}</span>
    </div>

    <div class="card">
      <h2>Overview</h2>
      <div class="grid">
        <div class="metric highlight">
          <div class="label">Total Requests</div>
          <div class="value">${formatNumber(metrics.http_reqs?.values?.count || 0)}</div>
        </div>
        <div class="metric ${(metrics.http_req_failed?.values?.rate || 0) > 0.01 ? 'error' : 'success'}">
          <div class="label">Error Rate</div>
          <div class="value">${((metrics.http_req_failed?.values?.rate || 0) * 100).toFixed(2)}<span class="unit">%</span></div>
        </div>
        <div class="metric ${(metrics.http_req_duration?.values?.['p(95)'] || 0) > 200 ? 'warn' : 'success'}">
          <div class="label">P95 Response Time</div>
          <div class="value">${(metrics.http_req_duration?.values?.['p(95)'] || 0).toFixed(0)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">Peak VUs</div>
          <div class="value">${metrics.vus_max?.values?.value || 0}</div>
        </div>
      </div>
    </div>

    <div class="card">
      <h2>Response Time Distribution</h2>
      <div class="grid">
        <div class="metric">
          <div class="label">Average</div>
          <div class="value">${(metrics.http_req_duration?.values?.avg || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">Minimum</div>
          <div class="value">${(metrics.http_req_duration?.values?.min || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">Maximum</div>
          <div class="value">${(metrics.http_req_duration?.values?.max || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">Median (P50)</div>
          <div class="value">${(metrics.http_req_duration?.values?.['p(50)'] || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric ${(metrics.http_req_duration?.values?.['p(90)'] || 0) > 150 ? 'warn' : 'success'}">
          <div class="label">P90</div>
          <div class="value">${(metrics.http_req_duration?.values?.['p(90)'] || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric ${(metrics.http_req_duration?.values?.['p(95)'] || 0) > 200 ? 'warn' : 'success'}">
          <div class="label">P95</div>
          <div class="value">${(metrics.http_req_duration?.values?.['p(95)'] || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric ${(metrics.http_req_duration?.values?.['p(99)'] || 0) > 500 ? 'error' : 'success'}">
          <div class="label">P99</div>
          <div class="value">${(metrics.http_req_duration?.values?.['p(99)'] || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
      </div>
    </div>

    <div class="card">
      <h2>Request Details</h2>
      <div class="grid">
        <div class="metric">
          <div class="label">Iterations</div>
          <div class="value">${formatNumber(metrics.iterations?.values?.count || 0)}</div>
        </div>
        <div class="metric">
          <div class="label">Data Received</div>
          <div class="value">${formatBytes(metrics.data_received?.values?.count || 0)}</div>
        </div>
        <div class="metric">
          <div class="label">Data Sent</div>
          <div class="value">${formatBytes(metrics.data_sent?.values?.count || 0)}</div>
        </div>
        <div class="metric">
          <div class="label">Blocked Time (avg)</div>
          <div class="value">${(metrics.http_req_blocked?.values?.avg || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">Connecting Time (avg)</div>
          <div class="value">${(metrics.http_req_connecting?.values?.avg || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
        <div class="metric">
          <div class="label">TLS Handshake (avg)</div>
          <div class="value">${(metrics.http_req_tls_handshaking?.values?.avg || 0).toFixed(2)}<span class="unit">ms</span></div>
        </div>
      </div>
    </div>

    ${thresholds ? generateThresholdsTable(thresholds) : ''}

    <div class="footer">
      <p>Generated by k6 Load Test Suite</p>
      <p>PRD 8.1 Performance Goals: p95 &lt; 200ms, Error Rate &lt; 1%</p>
    </div>
  </div>
</body>
</html>`;
}

function generateThresholdsTable(thresholds) {
  let rows = '';
  for (const [name, result] of Object.entries(thresholds)) {
    const statusClass = result.ok ? 'threshold-pass' : 'threshold-fail';
    const statusIcon = result.ok ? '✓' : '✗';
    rows += `<tr>
      <td>${name}</td>
      <td class="${statusClass}">${statusIcon} ${result.ok ? 'Passed' : 'Failed'}</td>
    </tr>`;
  }

  return `
    <div class="card">
      <h2>Thresholds</h2>
      <table>
        <thead>
          <tr><th>Threshold</th><th>Status</th></tr>
        </thead>
        <tbody>${rows}</tbody>
      </table>
    </div>
  `;
}

function formatNumber(num) {
  return num.toLocaleString();
}

function formatBytes(bytes) {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

/**
 * handleSummary를 위한 출력 객체 생성
 */
export function generateSummaryOutputs(data, testName, title) {
  const timestamp = new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19);
  // 환경 변수 또는 기본 경로 사용
  const resultsDir = __ENV.RESULTS_DIR || '../results';

  return {
    stdout: textSummary(data, title),
    [`${resultsDir}/${testName}-summary.json`]: JSON.stringify(data, null, 2),
    [`${resultsDir}/${testName}-report-${timestamp}.html`]: htmlReport(
      data,
      title,
      testName
    ),
  };
}
