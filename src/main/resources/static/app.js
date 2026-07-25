const formatCurrency = (value) => {
    if (value === null || value === undefined) {
        return '-';
    }
    try {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD',
            minimumFractionDigits: 2,
        }).format(Number(value));
    } catch (err) {
        return value;
    }
};

const renderTable = (rows, columns) => {
    if (!rows || rows.length === 0) {
        return '<p class="alert">No data available.</p>';
    }
    const header = columns
        .map((col) => `<th>${col.label}</th>`)
        .join('');

    const body = rows
        .map((row) => {
            const cells = columns
                .map((col) => `<td>${col.format ? col.format(row[col.key], row) : (row[col.key] ?? '')}</td>`)
                .join('');
            return `<tr>${cells}</tr>`;
        })
        .join('');

    return `<table class="table"><thead><tr>${header}</tr></thead><tbody>${body}</tbody></table>`;
};

const renderJson = (data) => {
    return `<pre>${JSON.stringify(data, null, 2)}</pre>`;
};

const setResult = (id, content, type = null) => {
    const el = document.getElementById(id);
    if (!el) return;
    if (typeof content === 'string') {
        el.innerHTML = type ? `<p class="alert ${type}">${content}</p>` : content;
    } else {
        el.innerHTML = '';
        el.appendChild(content);
    }
};

const withErrorHandling = async (fn, resultId) => {
    try {
        await fn();
    } catch (error) {
        console.error(error);
        const message = error?.message || 'Unexpected error occurred';
        setResult(resultId, message, 'error');
    }
};

const fetchJson = async (url, options = {}) => {
    const response = await fetch(url, options);
    if (!response.ok) {
        const text = await response.text();
        throw new Error(text || response.statusText);
    }
    if (response.status === 204) {
        return null;
    }
    return response.json();
};

const initMarketOverview = () => {
    document.getElementById('btn-load-stocks').addEventListener('click', () =>
        withErrorHandling(async () => {
            const data = await fetchJson('/api/stocks');
            const markup = renderTable(data, [
                { label: 'Symbol', key: 'symbol' },
                { label: 'Name', key: 'name' },
                { label: 'Exchange', key: 'exchange' },
                { label: 'Sector', key: 'sector' },
                {
                    label: 'Last Price',
                    key: 'lastPrice',
                    format: (value) => formatCurrency(value),
                },
            ]);
            setResult('stocks-list', markup);
        }, 'stocks-list'),
    );

    document.getElementById('btn-stock-detail').addEventListener('click', () =>
        withErrorHandling(async () => {
            const symbol = document.getElementById('stock-symbol').value.trim();
            if (!symbol) {
                setResult('stock-detail', 'Please enter a symbol.', 'error');
                return;
            }
            const data = await fetchJson(`/api/stocks/${encodeURIComponent(symbol)}`);
            setResult('stock-detail', renderJson(data));
        }, 'stock-detail'),
    );

    document.getElementById('btn-market-data').addEventListener('click', () =>
        withErrorHandling(async () => {
            const symbolsInput = document.getElementById('market-symbols').value.trim();
            if (!symbolsInput) {
                setResult('market-data', 'Please provide at least one symbol.', 'error');
                return;
            }
            const params = new URLSearchParams({ symbols: symbolsInput });
            const data = await fetchJson(`/api/market-data?${params.toString()}`);
            const markup = renderTable(data, [
                { label: 'Symbol', key: 'symbol' },
                { label: 'Last Price', key: 'lastPrice', format: (v) => formatCurrency(v) },
                { label: 'Change', key: 'dayChange', format: (v) => formatCurrency(v) },
                {
                    label: 'Change %',
                    key: 'dayChangePercent',
                    format: (v) => (v == null ? '-' : `${Number(v).toFixed(2)}%`),
                },
                {
                    label: 'Updated',
                    key: 'lastUpdated',
                    format: (v) => (v ? new Date(v).toLocaleString() : '-'),
                },
            ]);
            setResult('market-data', markup);
        }, 'market-data'),
    );

    document.getElementById('btn-price-history').addEventListener('click', () =>
        withErrorHandling(async () => {
            const symbol = document.getElementById('history-symbol').value.trim();
            if (!symbol) {
                setResult('price-history', 'Please enter a symbol.', 'error');
                return;
            }
            const days = document.getElementById('history-days').value || '90';
            const params = new URLSearchParams({ days });
            const data = await fetchJson(`/api/market-data/${encodeURIComponent(symbol)}/history?${params.toString()}`);
            const markup = renderTable(data, [
                { label: 'Date', key: 'priceDate' },
                { label: 'Open', key: 'open', format: (v) => formatCurrency(v) },
                { label: 'High', key: 'high', format: (v) => formatCurrency(v) },
                { label: 'Low', key: 'low', format: (v) => formatCurrency(v) },
                { label: 'Close', key: 'close', format: (v) => formatCurrency(v) },
                {
                    label: 'Volume',
                    key: 'volume',
                    format: (v) => (v == null ? '-' : Number(v).toLocaleString('en-US')),
                },
            ]);
            setResult('price-history', markup);
        }, 'price-history'),
    );
};

const renderResearchReport = (data) => {
    const ratingClass = `badge-${(data.rating || '').toLowerCase()}`;
    const container = document.createElement('div');
    container.innerHTML = `
        <div class="research-header">
            <div>
                <strong>${data.symbol}</strong> &mdash; ${data.companyName ?? ''}
                <div class="panel-copy">Analyst: ${data.analystFirm ?? '-'} &middot; Report Date: ${data.reportDate ?? '-'}</div>
            </div>
            <div class="research-rating">
                <span class="badge ${ratingClass}">${data.rating ?? '-'}</span>
                <div class="panel-copy">Target Price: ${formatCurrency(data.targetPrice)}</div>
            </div>
        </div>
        <p>${data.summary ?? ''}</p>
        <table class="table">
            <thead>
                <tr>
                    <th>Market Cap</th>
                    <th>P/E Ratio</th>
                    <th>EPS (TTM)</th>
                    <th>Dividend Yield</th>
                    <th>52W High</th>
                    <th>52W Low</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>${formatCurrency(data.marketCap)}</td>
                    <td>${data.peRatio ?? '-'}</td>
                    <td>${data.epsTtm ?? '-'}</td>
                    <td>${data.dividendYieldPercent != null ? `${data.dividendYieldPercent}%` : '-'}</td>
                    <td>${formatCurrency(data.weekHigh52)}</td>
                    <td>${formatCurrency(data.weekLow52)}</td>
                </tr>
            </tbody>
        </table>
    `;
    return container;
};

const initResearch = () => {
    document.getElementById('btn-research-report').addEventListener('click', () =>
        withErrorHandling(async () => {
            const symbol = document.getElementById('research-symbol').value.trim();
            if (!symbol) {
                setResult('research-report', 'Please enter a symbol.', 'error');
                return;
            }
            const data = await fetchJson(`/api/research/${encodeURIComponent(symbol)}`);
            setResult('research-report', renderResearchReport(data));
        }, 'research-report'),
    );
};

const initTradingDesk = () => {
    document.getElementById('btn-place-order').addEventListener('click', () =>
        withErrorHandling(async () => {
            const body = {
                customerNumber: document.getElementById('place-customer').value.trim(),
                symbol: document.getElementById('place-symbol').value.trim(),
                side: document.getElementById('place-side').value,
                type: document.getElementById('place-type').value,
                quantity: parseFloat(document.getElementById('place-qty').value),
            };
            const limitPrice = document.getElementById('place-limit').value;
            if (body.type === 'LIMIT') {
                body.limitPrice = limitPrice ? parseFloat(limitPrice) : null;
            }
            const data = await fetchJson('/api/orders', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body),
            });
            setResult('place-order-result', renderJson(data));
        }, 'place-order-result'),
    );

    document.getElementById('btn-update-order').addEventListener('click', () =>
        withErrorHandling(async () => {
            const orderId = document.getElementById('update-order-id').value;
            if (!orderId) {
                setResult('update-order-result', 'Order ID is required.', 'error');
                return;
            }
            const payload = {
                customerNumber: document.getElementById('update-customer').value.trim(),
            };
            const qty = document.getElementById('update-qty').value;
            if (qty) payload.quantity = parseFloat(qty);
            const limit = document.getElementById('update-limit').value;
            if (limit) payload.limitPrice = parseFloat(limit);
            const status = document.getElementById('update-status').value;
            if (status) payload.status = status;

            const data = await fetchJson(`/api/orders/${orderId}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload),
            });
            setResult('update-order-result', renderJson(data));
        }, 'update-order-result'),
    );

    document.getElementById('btn-cancel-order').addEventListener('click', () =>
        withErrorHandling(async () => {
            const orderId = document.getElementById('cancel-order-id').value;
            if (!orderId) {
                setResult('cancel-order-result', 'Order ID is required.', 'error');
                return;
            }
            const data = await fetchJson(`/api/orders/${orderId}/cancel`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    customerNumber: document.getElementById('cancel-customer').value.trim(),
                    reason: document.getElementById('cancel-reason').value.trim() || null,
                }),
            });
            setResult('cancel-order-result', renderJson(data));
        }, 'cancel-order-result'),
    );

    document.getElementById('btn-load-orders').addEventListener('click', () =>
        withErrorHandling(async () => {
            const customer = document.getElementById('orders-customer').value.trim();
            const data = await fetchJson(`/api/orders/customer/${encodeURIComponent(customer)}`);
            const markup = renderTable(data, [
                { label: 'ID', key: 'id' },
                { label: 'Symbol', key: 'symbol' },
                { label: 'Side', key: 'side' },
                { label: 'Type', key: 'type' },
                { label: 'Status', key: 'status' },
                { label: 'Quantity', key: 'quantity' },
                { label: 'Filled', key: 'filledQuantity' },
                { label: 'Limit Price', key: 'limitPrice', format: (v) => formatCurrency(v) },
                {
                    label: 'Created',
                    key: 'createdAt',
                    format: (v) => (v ? new Date(v).toLocaleString() : '-'),
                },
            ]);
            setResult('orders-list', markup);
        }, 'orders-list'),
    );

    document.getElementById('btn-buying-power').addEventListener('click', () =>
        withErrorHandling(async () => {
            const customer = document.getElementById('buying-customer').value.trim();
            const data = await fetchJson(`/api/customers/${encodeURIComponent(customer)}/buying-power`);
            setResult('buying-power', `<p class="alert success">Buying Power: ${formatCurrency(data.buyingPower)}</p>`);
        }, 'buying-power'),
    );
};

const initPortfolio = () => {
    document.getElementById('btn-load-holdings').addEventListener('click', () =>
        withErrorHandling(async () => {
            const customer = document.getElementById('holdings-customer').value.trim();
            const data = await fetchJson(`/api/portfolio/${encodeURIComponent(customer)}/holdings`);
            const markup = renderTable(data, [
                { label: 'Symbol', key: 'symbol' },
                { label: 'Name', key: 'name' },
                { label: 'Quantity', key: 'quantity' },
                { label: 'Avg. Price', key: 'averagePrice', format: (v) => formatCurrency(v) },
                { label: 'Market Price', key: 'marketPrice', format: (v) => formatCurrency(v) },
                { label: 'Market Value', key: 'marketValue', format: (v) => formatCurrency(v) },
                { label: 'Unrealized Gain', key: 'unrealizedGain', format: (v) => formatCurrency(v) },
            ]);
            setResult('holdings', markup);
        }, 'holdings'),
    );
};

const initFinancialPlanning = () => {
    document.getElementById('btn-template').addEventListener('click', () =>
        withErrorHandling(async () => {
            const data = await fetchJson('/api/financial-planning/template');
            setResult('template', renderJson(data));
        }, 'template'),
    );

    document.getElementById('btn-history').addEventListener('click', () =>
        withErrorHandling(async () => {
            const customer = document.getElementById('history-customer').value.trim();
            const data = await fetchJson(`/api/financial-planning/customers/${encodeURIComponent(customer)}/questionnaires`);
            const markup = renderTable(data, [
                { label: 'Questionnaire ID', key: 'questionnaireId' },
                { label: 'Title', key: 'title' },
                { label: 'Risk Profile', key: 'riskProfile' },
                {
                    label: 'Updated',
                    key: 'updatedAt',
                    format: (v) => (v ? new Date(v).toLocaleString() : '-'),
                },
            ]);
            setResult('history', markup);
        }, 'history'),
    );

    document.getElementById('btn-create-questionnaire').addEventListener('click', () =>
        withErrorHandling(async () => {
            const body = {
                customerNumber: document.getElementById('create-customer').value.trim(),
                title: document.getElementById('create-title').value.trim(),
                riskProfile: document.getElementById('create-risk').value.trim(),
                questionnaireData: document.getElementById('create-json').value.trim(),
            };
            const data = await fetchJson('/api/financial-planning/questionnaires', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body),
            });
            setResult('create-result', renderJson(data));
        }, 'create-result'),
    );

    document.getElementById('btn-update-questionnaire').addEventListener('click', () =>
        withErrorHandling(async () => {
            const id = document.getElementById('updateq-id').value.trim();
            if (!id) {
                setResult('updateq-result', 'Questionnaire ID is required.', 'error');
                return;
            }
            const payload = {
                customerNumber: document.getElementById('updateq-customer').value.trim(),
            };
            const title = document.getElementById('updateq-title').value.trim();
            if (title) payload.title = title;
            const risk = document.getElementById('updateq-risk').value.trim();
            if (risk) payload.riskProfile = risk;
            const jsonData = document.getElementById('updateq-json').value.trim();
            if (jsonData) payload.questionnaireData = jsonData;

            const data = await fetchJson(`/api/financial-planning/questionnaires/${encodeURIComponent(id)}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload),
            });
            setResult('updateq-result', renderJson(data));
        }, 'updateq-result'),
    );

    document.getElementById('btn-get-questionnaire').addEventListener('click', () =>
        withErrorHandling(async () => {
            const customer = document.getElementById('getq-customer').value.trim();
            const qid = document.getElementById('getq-id').value.trim();
            if (!customer || !qid) {
                setResult('getq-result', 'Customer and questionnaire ID required.', 'error');
                return;
            }
            const data = await fetchJson(`/api/financial-planning/customers/${encodeURIComponent(customer)}/questionnaires/${encodeURIComponent(qid)}`);
            setResult('getq-result', renderJson(data));
        }, 'getq-result'),
    );
};

const initFooterYear = () => {
    const yearEl = document.getElementById('year');
    if (yearEl) {
        yearEl.textContent = new Date().getFullYear();
    }
};

const init = () => {
    initMarketOverview();
    initResearch();
    initTradingDesk();
    initPortfolio();
    initFinancialPlanning();
    initFooterYear();
};

document.addEventListener('DOMContentLoaded', init);
