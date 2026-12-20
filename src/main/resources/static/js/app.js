window.StokApp = (() => {
  const escMap = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

  function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value).replace(/[&<>"']/g, ch => escMap[ch]);
  }

  function formatRupiah(amount) {
    const num = Number(amount || 0);
    return new Intl.NumberFormat('id-ID', {
      style: 'currency',
      currency: 'IDR',
      maximumFractionDigits: 0
    }).format(num);
  }

  function formatNumber(num) {
    return new Intl.NumberFormat('id-ID').format(Number(num || 0));
  }

  function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr.length === 10 ? `${dateStr}T00:00:00` : dateStr);
    if (Number.isNaN(d.getTime())) return dateStr;
    return d.toLocaleDateString('id-ID', { day: '2-digit', month: 'short', year: 'numeric' });
  }

  function formatDateTime(dateTimeStr) {
    if (!dateTimeStr) return '-';
    const d = new Date(dateTimeStr);
    if (Number.isNaN(d.getTime())) return dateTimeStr;
    return d.toLocaleDateString('id-ID', { day: '2-digit', month: 'short', year: 'numeric' })
      + ', ' + d.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' });
  }

  function badgePesanan(status) {
    const map = {
      DRAFT: ['sb-badge-neutral', 'Draft'],
      DIAJUKAN: ['sb-badge-warning', 'Diajukan'],
      DISETUJUI: ['sb-badge-info', 'Disetujui'],
      DITOLAK: ['sb-badge-danger', 'Ditolak'],
      DITERIMA: ['sb-badge-success', 'Diterima']
    };
    const [cls, label] = map[status] || ['sb-badge-neutral', status];
    return `<span class="sb-badge ${cls}">${escapeHtml(label)}</span>`;
  }

  function formatMetodeBayar(metodeBayar, tenorHari) {
    if (!metodeBayar) return '-';
    if (metodeBayar === 'KREDIT') {
      return tenorHari ? `KREDIT (${tenorHari} hari)` : 'KREDIT';
    }
    return 'CASH';
  }

  function badgeMetodeBayar(metodeBayar, tenorHari) {
    if (!metodeBayar) return '<span class="text-xs text-slate-400">-</span>';
    return `<span class="text-sm font-medium text-slate-800">${escapeHtml(formatMetodeBayar(metodeBayar, tenorHari))}</span>`;
  }

  function badgeFaktur(statusBayar) {
    if (statusBayar === 'LUNAS') {
      return '<span class="sb-badge sb-badge-success">Lunas</span>';
    }
    return '<span class="sb-badge sb-badge-warning">Belum Lunas</span>';
  }

  function badgeJatuhTempo(statusJatuhTempo, jatuhTempo) {
    if (statusJatuhTempo === 'LUNAS') {
      return '<span class="sb-badge sb-badge-success">Lunas</span>';
    }
    if (statusJatuhTempo === 'LEWAT') {
      return `<span class="sb-badge sb-badge-danger">Lewat (${escapeHtml(formatDate(jatuhTempo))})</span>`;
    }
    if (statusJatuhTempo === 'HAMPIR') {
      return `<span class="sb-badge sb-badge-warning">Hampir (${escapeHtml(formatDate(jatuhTempo))})</span>`;
    }
    return `<span class="sb-badge sb-badge-info">Aman (${escapeHtml(formatDate(jatuhTempo))})</span>`;
  }

  async function apiFetch(url, options = {}) {
    const headers = { ...(options.headers || {}) };
    if (options.body && !(options.body instanceof FormData) && !headers['Content-Type']) {
      headers['Content-Type'] = 'application/json';
    }
    const response = await fetch(url, {
      credentials: 'same-origin',
      ...options,
      headers
    });

    if (response.status === 401 && !url.endsWith('/api/login')) {
      window.location.href = '/login';
      throw new Error('Sesi berakhir. Silakan login kembali.');
    }

    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : null;

    if (!response.ok) {
      const msg = (data && data.message) ? data.message : `Permintaan gagal (${response.status})`;
      const error = new Error(msg);
      error.status = response.status;
      error.data = data;
      throw error;
    }

    return data;
  }

  function showToast(message, type = 'success') {
    const container = document.getElementById('sb-toast-region');
    if (!container) return;

    const palette = {
      success: 'bg-emerald-50 border-emerald-200 text-emerald-900',
      error: 'bg-red-50 border-red-200 text-red-900',
      info: 'bg-blue-50 border-blue-200 text-blue-900'
    }[type] || 'bg-slate-50 border-slate-200 text-slate-900';

    const el = document.createElement('div');
    el.className = `pointer-events-auto flex items-start justify-between gap-3 rounded-lg border px-4 py-3 text-sm font-medium shadow-md ${palette}`;
    el.setAttribute('role', 'status');
    el.innerHTML = `<span>${escapeHtml(message)}</span><button type="button" aria-label="Tutup notifikasi" class="text-current opacity-70 hover:opacity-100">&times;</button>`;
    el.querySelector('button').addEventListener('click', () => el.remove());
    container.appendChild(el);

    setTimeout(() => {
      if (el.isConnected) el.remove();
    }, 4500);
  }

  let activeModalTrigger = null;

  function openModal(modalId, triggerEl = null) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    activeModalTrigger = triggerEl || document.activeElement;
    modal.classList.add('is-open');
    const firstFocusable = modal.querySelector('input:not([disabled]):not([type="hidden"]), select:not([disabled]), textarea:not([disabled]), button:not([disabled])');
    if (firstFocusable) firstFocusable.focus();
  }

  function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    modal.classList.remove('is-open');
    if (activeModalTrigger && typeof activeModalTrigger.focus === 'function') {
      activeModalTrigger.focus();
    }
    activeModalTrigger = null;
  }

  let approveCallback = null;

  function openApproveModal(pesananId, triggerEl, onSuccess) {
    const modal = document.getElementById('modal-approve-pesanan');
    if (!modal) return;
    approveCallback = onSuccess || null;
    document.getElementById('appr-pesanan-id').value = String(pesananId);
    document.getElementById('appr-title').textContent = `Setujui Pesanan PO${pesananId}`;
    document.getElementById('appr-metode').value = 'CASH';
    document.getElementById('appr-tenor').value = '14';
    document.getElementById('appr-wrap-tenor').classList.add('hidden');
    document.getElementById('appr-tenor').required = false;
    document.getElementById('appr-err').classList.add('hidden');
    openModal('modal-approve-pesanan', triggerEl);
  }

  function setupApproveModal() {
    const form = document.getElementById('form-approve-pesanan');
    if (!form) return;

    const metodeSelect = document.getElementById('appr-metode');
    const wrapTenor = document.getElementById('appr-wrap-tenor');
    const tenorInput = document.getElementById('appr-tenor');

    metodeSelect.addEventListener('change', () => {
      const isKredit = metodeSelect.value === 'KREDIT';
      wrapTenor.classList.toggle('hidden', !isKredit);
      tenorInput.required = isKredit;
    });

    document.querySelectorAll('[data-close-modal="modal-approve-pesanan"]').forEach((btn) => {
      btn.addEventListener('click', () => closeModal('modal-approve-pesanan'));
    });

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const id = document.getElementById('appr-pesanan-id').value;
      const metodeBayar = metodeSelect.value;
      const tenorHari = metodeBayar === 'KREDIT' ? Number(tenorInput.value) : null;
      const errEl = document.getElementById('appr-err');
      const submitBtn = document.getElementById('appr-submit-btn');

      if (metodeBayar === 'KREDIT' && (Number.isNaN(tenorHari) || tenorHari < 14 || tenorHari > 30)) {
        errEl.textContent = 'Tenor jatuh tempo kredit harus antara 14 sampai 30 hari.';
        errEl.classList.remove('hidden');
        return;
      }

      errEl.classList.add('hidden');
      submitBtn.disabled = true;
      submitBtn.textContent = 'Menyimpan...';

      try {
        await apiFetch(`/api/pesanan/${id}/status`, {
          method: 'PUT',
          body: JSON.stringify({ status: 'DISETUJUI', metodeBayar, tenorHari })
        });
        closeModal('modal-approve-pesanan');
        showToast(`Pesanan PO${id} disetujui (${metodeBayar}).`, 'success');
        if (typeof approveCallback === 'function') approveCallback();
      } catch (err) {
        errEl.textContent = err.message;
        errEl.classList.remove('hidden');
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = 'Konfirmasi Setujui';
      }
    });
  }

  function setupShell() {
    const dateEl = document.getElementById('sb-current-date');
    if (dateEl) {
      dateEl.textContent = new Date().toLocaleDateString('id-ID', {
        weekday: 'short', day: '2-digit', month: 'short', year: 'numeric'
      });
    }

    const drawer = document.getElementById('sb-sidebar-drawer');
    const openBtn = document.getElementById('sb-mobile-menu-btn');
    const closeBtn = document.getElementById('sb-mobile-close-btn');
    const backdrop = document.getElementById('sb-drawer-backdrop');

    function setDrawerOpen(open) {
      if (!drawer || !openBtn) return;
      if (open) {
        drawer.classList.remove('-translate-x-full');
        if (backdrop) backdrop.classList.remove('hidden');
        openBtn.setAttribute('aria-expanded', 'true');
        if (closeBtn) closeBtn.focus();
      } else {
        drawer.classList.add('-translate-x-full');
        if (backdrop) backdrop.classList.add('hidden');
        openBtn.setAttribute('aria-expanded', 'false');
        openBtn.focus();
      }
    }

    if (openBtn) openBtn.addEventListener('click', () => setDrawerOpen(true));
    if (closeBtn) closeBtn.addEventListener('click', () => setDrawerOpen(false));
    if (backdrop) backdrop.addEventListener('click', () => setDrawerOpen(false));

    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        const openModals = document.querySelectorAll('.sb-modal-backdrop.is-open');
        if (openModals.length > 0) {
          closeModal(openModals[openModals.length - 1].id);
          return;
        }
        if (drawer && !drawer.classList.contains('-translate-x-full') && window.innerWidth < 1024) {
          setDrawerOpen(false);
        }
      }
    });

    document.querySelectorAll('.sb-modal-backdrop').forEach((modal) => {
      modal.addEventListener('click', (e) => {
        if (e.target === modal) closeModal(modal.id);
      });
    });

    setupApproveModal();

    const logoutBtn = document.getElementById('sb-logout-btn');
    if (logoutBtn) {
      logoutBtn.addEventListener('click', async () => {
        try {
          await apiFetch('/api/logout', { method: 'POST' });
        } finally {
          window.location.href = '/login';
        }
      });
    }

    refreshAlertBadge();
  }

  function updateAlertBadge(dash) {
    const badgeEl = document.getElementById('sb-alert-badge');
    if (!badgeEl || !dash) return;
    const role = document.body.dataset.role || '';
    const fakturAlerts = Math.max(
      Number(dash.totalFakturKreditBelumLunas || 0),
      Number(dash.totalFakturJatuhTempo || 0)
    );
    const alerts = Number(dash.totalStokMenipis || 0)
      + fakturAlerts
      + (role === 'OWNER' ? Number(dash.totalPesananMenunggu || 0) : 0)
      + (role === 'STAF' ? Number(dash.totalPesananDisetujui || 0) : 0);
    if (alerts > 0) {
      badgeEl.textContent = alerts > 99 ? '99+' : String(alerts);
      badgeEl.classList.remove('hidden');
    } else {
      badgeEl.textContent = '';
      badgeEl.classList.add('hidden');
    }
  }

  function refreshAlertBadge() {
    const badgeEl = document.getElementById('sb-alert-badge');
    if (!badgeEl) return;
    apiFetch('/api/dashboard')
      .then(updateAlertBadge)
      .catch(() => {});
  }

  document.addEventListener('DOMContentLoaded', setupShell);

  return {
    escapeHtml,
    formatRupiah,
    formatNumber,
    formatDate,
    formatDateTime,
    badgePesanan,
    formatMetodeBayar,
    badgeMetodeBayar,
    badgeFaktur,
    badgeJatuhTempo,
    apiFetch,
    showToast,
    openModal,
    closeModal,
    openApproveModal,
    updateAlertBadge
  };
})();
