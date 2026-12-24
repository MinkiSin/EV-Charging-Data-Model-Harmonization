// 서비스 목록을 가져올 서버들.
// 호스트는 현재 페이지 주소를 따라가므로, localhost로 열든 IP로 열든 같은 머신의 서버로 요청한다.
const HOST = `${location.protocol}//${location.hostname}`;
const SOURCES = [
    { name: 'EV (SetVariables)', url: `${location.origin}/api/services`, options: { credentials: 'same-origin' } },
    { name: 'Transaction (TransactionEvent)', url: `${HOST}:8081/api/services` },
];

const COLSPAN = 6; // 테이블 열 개수 (체크박스, Service Name, PortName, WSDL, Endpoint, Namespace)

function cell(text) {
    const td = document.createElement('td');
    td.textContent = text || '-';
    return td;
}

function linkCell(href) {
    const td = document.createElement('td');
    if (!href) { td.textContent = '-'; return td; }
    const a = document.createElement('a');
    a.href = href;
    a.target = '_blank';
    a.textContent = href;
    td.appendChild(a);
    return td;
}

function serviceRow(svc) {
    const tr = document.createElement('tr');
    const check = document.createElement('td');
    check.innerHTML = '<input type="checkbox" aria-label="Select">';
    tr.append(
        check,
        cell(svc.serviceName),
        cell(svc.portName),
        linkCell(svc.wsdlAddress),
        linkCell(svc.endpointAddress),
        cell(svc.targetNamespace),
    );
    return tr;
}

function messageRow(text, color) {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = COLSPAN;
    td.textContent = text;
    if (color) td.style.color = color; else td.className = 'muted';
    tr.appendChild(td);
    return tr;
}

async function load(source) {
    const r = await fetch(source.url, source.options);
    if (!r.ok) throw new Error(`HTTP ${r.status}`);
    const list = await r.json();
    return Array.isArray(list) ? list : [];
}

// 모든 요청이 끝난 뒤 한 번에 그린다: 응답 순서와 관계없이 결과가 같고,
// 한 서버가 실패해도 다른 서버의 서비스는 그대로 표시된다.
(async () => {
    const tbody = document.getElementById('applicants-body');
    const results = await Promise.allSettled(SOURCES.map(load));

    tbody.innerHTML = '';
    results.forEach((res, i) => {
        const src = SOURCES[i];
        if (res.status === 'fulfilled') {
            res.value.forEach(svc => tbody.appendChild(serviceRow(svc)));
        } else {
            console.error(`[${src.name}] ${src.url}`, res.reason);
            tbody.appendChild(messageRow(`${src.name} 서비스 목록 로드 실패 (${src.url})`, '#c00'));
        }
    });

    if (!tbody.children.length) {
        tbody.appendChild(messageRow('표시할 서비스가 없습니다.'));
    }
})();
