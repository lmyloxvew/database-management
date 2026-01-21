/*
  Library Management System - app.js
  包含登录检查、图书列表加载、借阅管理等功能
*/

const API_BASE = '/api';

document.addEventListener('DOMContentLoaded', () => {
    // --- UI 元素变量 ---
    const tabBooks = document.getElementById('tabBooks');
    const tabLoans = document.getElementById('tabLoans');
    const viewBooks = document.getElementById('viewBooks');
    const viewLoans = document.getElementById('viewLoans');
    const notice = document.getElementById('notice');
    const bookSearch = document.getElementById('bookSearch');
    const booksTableBody = document.querySelector('#booksTable tbody');
    const loansTableBody = document.querySelector('#loansTable tbody');
    const booksCount = document.getElementById('booksCount');
    const loansCount = document.getElementById('loansCount');
    const apiBaseLabel = document.getElementById('apiBaseLabel');

    let allBooks = [];
    let currentUser = null;

    // --- 基础 API 请求函数 ---
    async function apiGet(path) {
        const resp = await fetch(`${API_BASE}${path}`, { headers: { 'Accept': 'application/json' } });
        return await resp.json();
    }

    async function apiPost(path) {
        const resp = await fetch(`${API_BASE}${path}`, { method: 'POST', headers: { 'Accept': 'application/json' } });
        return await resp.json();
    }

    // --- 核心：登录状态检查 ---
    async function checkLogin() {
        try {
            const res = await apiGet('/me');
            if (res.code !== 200) {
                // 未登录，直接跳转
                window.location.href = 'login.html';
                return false;
            }
            // 登录成功
            currentUser = res.data;
            // 显示当前用户名 (优先尝试 nickname, 其次 username)
            const nameToShow = currentUser.nickname || currentUser.username || '已登录';
            apiBaseLabel.textContent = `当前用户: ${nameToShow}`;
            const currentUserNameEl = document.getElementById('currentUserName');
            if (currentUserNameEl) {
                currentUserNameEl.textContent = nameToShow;
            }
            return true;
        } catch (e) {
            console.error('检查登录失败', e);
            window.location.href = 'login.html';
            return false;
        }
    }

    // --- UI 交互与渲染函数 ---
    function setActiveTab(which) {
        if (which === 'books') {
            tabBooks.classList.add('tab--active');
            tabBooks.setAttribute('aria-selected', 'true');
            tabLoans.classList.remove('tab--active');
            tabLoans.setAttribute('aria-selected', 'false');
            viewBooks.hidden = false;
            viewLoans.hidden = true;
        } else {
            tabLoans.classList.add('tab--active');
            tabLoans.setAttribute('aria-selected', 'true');
            tabBooks.classList.remove('tab--active');
            tabBooks.setAttribute('aria-selected', 'false');
            viewLoans.hidden = false;
            viewBooks.hidden = true;
        }
        hideNotice();
    }

    function showNotice(type, message) {
        notice.hidden = false;
        notice.className = `notice notice--${type}`;
        notice.textContent = message;
    }

    function hideNotice() {
        notice.hidden = true;
        notice.textContent = '';
    }

    function escapeHtml(str) {
        return String(str ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#39;');
    }

    function formatDateTime(v) {
        if (!v) return '-';
        const d = new Date(v);
        if (Number.isNaN(d.getTime())) return String(v);
        const pad = (n) => String(n).padStart(2, '0');
        return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
    }

    // --- 数据加载函数 ---
    async function loadBooks() {
        try {
            const res = await apiGet('/books');
            if (res.code !== 200) {
                showNotice('error', res.msg || '加载图书列表失败');
                return;
            }
            allBooks = res.data || [];
            renderBooks(allBooks);
        } catch (e) {
            showNotice('error', `加载图书列表失败：${e.message}`);
        }
    }

    function renderBooks(books) {
        booksTableBody.innerHTML = '';
        booksCount.textContent = `${books.length} 本书`;
        if (!books.length) {
            booksTableBody.innerHTML = `<tr><td class="muted" colspan="7">暂无数据</td></tr>`;
            return;
        }
        books.forEach(b => {
            const available = Number(b.availableStock ?? 0);
            const disabled = available <= 0;
            const tr = document.createElement('tr');
            tr.innerHTML = `
        <td>${b.bookId}</td>
        <td>
          <div class="cellTitle">${escapeHtml(b.title)}</div>
          <div class="cellSub muted">${escapeHtml(b.publisher ?? '')}</div>
        </td>
        <td>${escapeHtml(b.author)}</td>
        <td class="mono">${escapeHtml(b.isbn)}</td>
        <td>${escapeHtml(b.categoryName ?? '-')}</td>
        <td><span class="badge ${disabled ? 'badge--gray' : 'badge--green'}">${available}</span></td>
        <td><button class="btn btn--primary" ${disabled ? 'disabled' : ''} onclick="handleBorrow('${b.bookId}')">借阅</button></td>
      `;
            booksTableBody.appendChild(tr);
        });
    }

    async function loadLoans() {
        try {
            const res = await apiGet('/my-loans');
            if (res.code !== 200) {
                showNotice('error', res.msg || '加载借阅列表失败');
                return;
            }
            renderLoans(res.data || []);
        } catch (e) {
            showNotice('error', `加载借阅列表失败：${e.message}`);
        }
    }

    function renderLoans(loans) {
        loansTableBody.innerHTML = '';
        loansCount.textContent = `${loans.length} 条记录`;
        if (!loans.length) {
            loansTableBody.innerHTML = `<tr><td class="muted" colspan="6">当前无未归还借阅</td></tr>`;
            return;
        }
        loans.forEach(l => {
            const isOverdue = l.dueDate && new Date() > new Date(l.dueDate);
            const tr = document.createElement('tr');
            tr.innerHTML = `
        <td>${l.loanId}</td>
        <td><div class="cellTitle">${escapeHtml(l.bookTitle || '图书')}</div></td>
        <td>${formatDateTime(l.loanDate)}</td>
        <td><span class="badge ${isOverdue ? 'badge--red' : 'badge--gray'}">${formatDateTime(l.dueDate)}</span></td>
        <td>${isOverdue ? '已逾期' : '借阅中'}</td>
        <td><button class="btn btn--danger" onclick="handleReturn('${l.loanId}')">归还</button></td>
      `;
            loansTableBody.appendChild(tr);
        });
    }

    // --- 操作处理 ---
    window.handleBorrow = async (bookId) => {
        try {
            const res = await apiPost(`/borrow?bookId=${bookId}`);
            if (res.code === 200) {
                showNotice('success', '借阅成功！');
                await refreshAll();
                setActiveTab('loans');
            } else {
                showNotice('error', res.msg);
            }
        } catch (e) { showNotice('error', '操作失败'); }
    };

    window.handleReturn = async (loanId) => {
        try {
            const res = await apiPost(`/return?loanId=${loanId}`);
            if (res.code === 200) {
                showNotice('success', '归还成功！');
                await refreshAll();
            } else {
                showNotice('error', res.msg);
            }
        } catch (e) { showNotice('error', '操作失败'); }
    };

    async function refreshAll() {
        await Promise.all([loadBooks(), loadLoans()]);
    }

    // --- 初始化事件监听 ---
    document.getElementById('btnRefresh').addEventListener('click', refreshAll);
    tabBooks.addEventListener('click', () => setActiveTab('books'));
    tabLoans.addEventListener('click', () => setActiveTab('loans'));
    bookSearch.addEventListener('input', () => {
        const q = bookSearch.value.toLowerCase();
        const filtered = allBooks.filter(b =>
            (b.title + b.author + b.isbn).toLowerCase().includes(q)
        );
        renderBooks(filtered);
    });

    // --- 页面启动入口 ---
    async function startApp() {
        const loggedIn = await checkLogin();
        if (loggedIn) {
            setActiveTab('books');
            await refreshAll();
        }
    }

    startApp();
});