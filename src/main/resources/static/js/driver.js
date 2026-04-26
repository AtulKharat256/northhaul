// Helper to show/hide modals cleanly using only style.display
function showModal(el) { el.style.display = 'flex'; }
function hideModal(el) { el.style.display = 'none'; }

document.addEventListener('DOMContentLoaded', () => {

    if (!ApiService.isAuthenticated()) {
        window.location.href = '/login.html';
        return;
    }

    const user = ApiService.getUser();
    
    // Only Drivers
    if (user.role !== 'ROLE_DRIVER') {
        window.location.href = '/dashboard.html';
        return;
    }

    document.getElementById('btnLogout').addEventListener('click', () => ApiService.logout());

    const statusModal = document.getElementById('statusModal');
    const podModal    = document.getElementById('podModal');

    // GUARANTEE both modals are hidden on load — no reliance on HTML or CSS
    hideModal(statusModal);
    hideModal(podModal);

    // ── Fetch assignments ─────────────────────────────────────────────
    const loadAssignments = async () => {
        try {
            const res = await fetch(`${API_URL}/shipments`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Unauth');
            const allShipments = await res.json();
            const myShipments  = allShipments.filter(s => s.assignedDriverUserId === user.id);
            const container    = document.getElementById('shipmentsContainer');

            if (myShipments.length === 0) {
                container.innerHTML = `
                    <div class="text-center" style="padding: 4rem 2rem; color: var(--text-muted);">
                        <p style="font-size:3rem; margin-bottom:1rem">☕</p>
                        <h3>No Active Runs</h3>
                        <p>Enjoy your break! Dispatch will assign you soon.</p>
                    </div>`;
                return;
            }

            container.innerHTML = '';
            myShipments.forEach(s => {
                const card = document.createElement('div');
                card.className = 'glass-panel shipment-card';
                card.innerHTML = `
                    <div class="status-header">
                        <span class="ref-no">${s.referenceNo}</span>
                        <span style="font-weight:bold; color:var(${s.status === 'DELIVERED' ? '--secondary' : '--primary'})">${s.status.replace('_', ' ')}</span>
                    </div>
                    <div class="location-block">
                        <div class="location-dot"></div>
                        <div>
                            <small style="color:var(--text-muted)">PICKUP</small><br>
                            <strong>${s.pickupLocation}</strong>
                        </div>
                    </div>
                    <div class="location-block">
                        <div class="location-dot dest"></div>
                        <div>
                            <small style="color:var(--text-muted)">DELIVERY</small><br>
                            <strong>${s.deliveryLocations || 'Not set'}</strong>
                        </div>
                    </div>
                    <div class="location-block">
                        <div class="location-dot" style="background:var(--warning)"></div>
                        <div>
                            <small style="color:var(--text-muted)">GOODS</small><br>
                            <strong>${s.goodsType}</strong>
                        </div>
                    </div>
                    <div class="action-grid">
                        <button class="btn w-full" style="background:var(--bg-dark); border:1px solid var(--primary)" onclick="openStatusModal(${s.id})">Update Status</button>
                        <button class="btn w-full" ${s.status === 'CREATED' || s.status === 'ASSIGNED' ? 'disabled style="opacity:0.5"' : ''} onclick="openPodModal(${s.id})">Upload POD</button>
                    </div>
                `;
                container.appendChild(card);
            });
        } catch (e) {
            console.error(e);
            if (e.message === 'Unauth') ApiService.logout();
        }
    };

    loadAssignments();

    // ── STATUS MODAL ──────────────────────────────────────────────────
    window.openStatusModal = (id) => {
        document.getElementById('selectedShipmentId').value = id;
        document.getElementById('statusLocation').value = '';
        document.getElementById('statusNotes').value = '';
        showModal(statusModal);
    };

    document.getElementById('closeStatusModal').addEventListener('click', () => hideModal(statusModal));

    window.submitStatus = async (newStatus) => {
        const id       = document.getElementById('selectedShipmentId').value;
        const location = document.getElementById('statusLocation').value;
        const notes    = document.getElementById('statusNotes').value;
        try {
            const res = await fetch(`${API_URL}/tracking/shipments/${id}/status`, {
                method: 'POST',
                headers: ApiService.getHeaders(),
                body: JSON.stringify({ status: newStatus, location, notes })
            });
            if (res.ok) { hideModal(statusModal); loadAssignments(); }
            else        { alert('Could not update status.'); }
        } catch (e) { console.error(e); }
    };

    // ── POD MODAL ─────────────────────────────────────────────────────
    const fileInput  = document.getElementById('fileInput');
    let selectedFile = null;

    window.openPodModal = (id) => {
        document.getElementById('podShipmentId').value = id;
        document.getElementById('podNotes').value = '';
        document.getElementById('fileNameDisplay').textContent = '';
        selectedFile = null;
        showModal(podModal);
    };

    document.getElementById('closePodModal').addEventListener('click', () => hideModal(podModal));

    document.getElementById('triggerFile').addEventListener('click', () => fileInput.click());

    fileInput.addEventListener('change', (e) => {
        if (e.target.files.length > 0) {
            selectedFile = e.target.files[0];
            document.getElementById('fileNameDisplay').textContent = 'Selected: ' + selectedFile.name;
        }
    });

    document.getElementById('btnUploadPod').addEventListener('click', async () => {
        if (!selectedFile) { alert('Please select a photo or document first.'); return; }

        const id      = document.getElementById('podShipmentId').value;
        const notes   = document.getElementById('podNotes').value;
        const formData = new FormData();
        formData.append('file', selectedFile);
        if (notes) formData.append('notes', notes);

        const uploadBtn = document.getElementById('btnUploadPod');
        uploadBtn.disabled  = true;
        uploadBtn.textContent = 'Uploading...';

        try {
            const headers = ApiService.getHeaders();
            delete headers['Content-Type'];
            const res = await fetch(`${API_URL}/pod/shipments/${id}`, { method: 'POST', headers, body: formData });
            if (res.ok) { alert('Proof of Delivery uploaded successfully!'); hideModal(podModal); }
            else        { alert('Upload failed.'); }
        } catch (e) { console.error(e); alert('Error during upload.'); }
        finally { uploadBtn.disabled = false; uploadBtn.textContent = 'Upload Document'; }
    });

});
