document.addEventListener('DOMContentLoaded', () => {
    
    if (!ApiService.isAuthenticated()) {
        window.location.href = '/login.html';
        return;
    }

    const user = ApiService.getUser();
    
    // Safety check - Drivers shouldn't be here
    if (user.role === 'ROLE_DRIVER') {
        window.location.href = '/driver.html';
        return;
    }

    // Set UI User Info
    document.getElementById('userNameDisplay').textContent = user.name;
    document.getElementById('userRoleDisplay').textContent = user.role.replace('ROLE_', '');
    document.getElementById('dateDisplay').textContent = new Date().toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' });

    // Show fleet management for manager and operations
    if (user.role === 'ROLE_MANAGER' || user.role === 'ROLE_OPERATIONS') {
        document.getElementById('navAddTruck').style.display = 'block';
        document.getElementById('navAddDriver').style.display = 'block';
    }

    // Show manager reports and staff management if applicable
    if (user.role === 'ROLE_MANAGER') {
        document.getElementById('navReports').style.display = 'block';
        document.getElementById('navManageStaff').style.display = 'block';
    }

    // Modal logic
    const createModal = document.getElementById('createModal');
    document.getElementById('navNewShipment').addEventListener('click', () => createModal.style.display = 'flex');
    document.getElementById('closeCreateModal').addEventListener('click', () => createModal.style.display = 'none');

    const addTruckModal = document.getElementById('addTruckModal');
    document.getElementById('navAddTruck').addEventListener('click', () => addTruckModal.style.display = 'flex');
    document.getElementById('closeAddTruckModal').addEventListener('click', () => addTruckModal.style.display = 'none');

    const addDriverModal = document.getElementById('addDriverModal');
    document.getElementById('navAddDriver').addEventListener('click', () => addDriverModal.style.display = 'flex');
    document.getElementById('closeAddDriverModal').addEventListener('click', () => addDriverModal.style.display = 'none');

    const editModal = document.getElementById('editModal');
    document.getElementById('closeEditModal').addEventListener('click', () => editModal.style.display = 'none');

    const auditModal = document.getElementById('auditModal');
    document.getElementById('closeAuditModal').addEventListener('click', () => auditModal.style.display = 'none');

    const podModal = document.getElementById('podModal');
    document.getElementById('closePodModal').addEventListener('click', () => podModal.style.display = 'none');

    const staffModal = document.getElementById('staffModal');
    document.getElementById('navManageStaff').addEventListener('click', () => {
        staffModal.style.display = 'flex';
        loadStaff();
    });
    document.getElementById('closeStaffModal').addEventListener('click', () => staffModal.style.display = 'none');

    const reportsModal = document.getElementById('reportsModal');
    document.getElementById('navReports').addEventListener('click', () => {
        reportsModal.style.display = 'flex';
        loadReports();
    });
    document.getElementById('closeReportsModal').addEventListener('click', () => reportsModal.style.display = 'none');
    
    document.getElementById('navLogout').addEventListener('click', () => ApiService.logout());

    // Load Data
    const loadShipments = async () => {
        try {
            const tableBody = document.getElementById('shipmentsBody');
            const res = await fetch(`${API_URL}/shipments`, { headers: ApiService.getHeaders() });
            
            if (res.status === 401 || res.status === 403) {
                ApiService.logout();
                return;
            }
            
            const shipments = await res.json();
            
            // Calculate basic stats manually for demo
            let inTransit = 0, delivered = 0, exceptions = 0;
            
            tableBody.innerHTML = '';
            for (const s of shipments) {
                if (s.status === 'IN_TRANSIT') inTransit++;
                if (s.status === 'DELIVERED') delivered++;
                if (s.status === 'EXCEPTION') exceptions++;

                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td><strong>${s.referenceNo}</strong><br><small style="color: var(--text-muted)">${new Date(s.createdAt).toLocaleDateString()}</small></td>
                    <td>Client ID: ${s.clientId || '1'}<br><small>${s.goodsType}</small></td>
                    <td>${s.pickupLocation} → ${s.deliveryLocations || 'Pending'}</td>
                    <td><span class="status-badge status-${s.status}">${s.status.replace('_', ' ')}</span></td>
                    <td>${s.assignedDriverName || 'Unassigned'}<br><small>${s.assignedTruckReg || '---'}</small></td>
                    <td><button class="btn" style="padding: 0.4rem 0.8rem; font-size: 0.8rem;" onclick="viewShipment(${s.id})">Manage</button></td>
                `;
                tableBody.appendChild(tr);
            }

            if(shipments.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="6" class="text-center">No shipments found.</td></tr>';
            }

            document.getElementById('statActive').textContent = shipments.length;
            document.getElementById('statTransit').textContent = inTransit;
            document.getElementById('statDelivered').textContent = delivered;
            document.getElementById('statExceptions').textContent = exceptions;

        } catch (e) {
            console.error('Failed to load shipments:', e);
        }
    };

    document.getElementById('btnRefresh').addEventListener('click', loadShipments);

    // Initial load
    loadShipments();

    // Create Form Submit
    document.getElementById('createForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const payload = {
            clientId: 1, // hardcoded for demo without a client dropdown yet
            pickupLocation: document.getElementById('pickup').value,
            deliveryLocation: document.getElementById('delivery').value,
            goodsType: document.getElementById('goods').value,
            priority: document.getElementById('priority').value
        };

        try {
            await fetch(`${API_URL}/shipments`, {
                method: 'POST',
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });
            createModal.style.display = 'none';
            document.getElementById('createForm').reset();
            loadShipments();
        } catch(e) {
            alert('Failed to create shipment');
        }
    });

    // Manage Modal Logic
    const manageModal = document.getElementById('manageModal');
    const closeManageModal = document.getElementById('closeManageModal');
    
    closeManageModal.addEventListener('click', () => {
        manageModal.style.display = 'none';
        document.getElementById('manageForm').reset();
    });

    window.viewShipment = async (id) => {
        try {
            // Fetch shipment details
            const res = await fetch(`${API_URL}/shipments/${id}`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Failed to fetch shipment');
            const shipment = await res.json();
            
            // Populate basic info
            document.getElementById('manageShipmentId').value = shipment.id;
            document.getElementById('manageShipmentRef').textContent = shipment.referenceNo;
            
            const statusSpan = document.getElementById('manageStatus');
            statusSpan.textContent = shipment.status.replace('_', ' ');
            statusSpan.className = `status-badge status-${shipment.status}`;
            
            document.getElementById('manageRoute').textContent = `${shipment.pickupLocation} → ${shipment.deliveryLocations || 'Pending delivery'}`;
            document.getElementById('manageGoods').textContent = shipment.goodsType;

            // Fetch available drivers and trucks
            const [driversRes, trucksRes] = await Promise.all([
                fetch(`${API_URL}/dispatch/drivers/available`, { headers: ApiService.getHeaders() }),
                fetch(`${API_URL}/dispatch/trucks/available`, { headers: ApiService.getHeaders() })
            ]);

            const driverSelect = document.getElementById('assignDriver');
            const truckSelect = document.getElementById('assignTruck');
            
            driverSelect.innerHTML = '<option value="">Select a driver...</option>';
            truckSelect.innerHTML = '<option value="">Select a truck...</option>';

            if (driversRes.ok) {
                const drivers = await driversRes.json();
                drivers.forEach(d => {
                    const option = document.createElement('option');
                    option.value = d.id;
                    option.textContent = `${d.name} (${d.experienceLevel || 'Unknown'})`;
                    driverSelect.appendChild(option);
                });
            }

            if (trucksRes.ok) {
                const trucks = await trucksRes.json();
                trucks.forEach(t => {
                    const option = document.createElement('option');
                    option.value = t.id;
                    option.textContent = `${t.registrationNo} - ${t.type} (${t.capacityTons ? t.capacityTons + 'T' : 'N/A'})`;
                    truckSelect.appendChild(option);
                });
            }

            // If already assigned, pre-select and show reassignment reason
            const reassignReasonGroup = document.getElementById('reassignReasonGroup');
            const reassignReasonInput = document.getElementById('reassignReason');
            
            if (shipment.assignedDriverId) {
                // If the assigned driver is not in the available list, we should add them as an option
                if (!Array.from(driverSelect.options).some(opt => opt.value == shipment.assignedDriverId)) {
                    const option = document.createElement('option');
                    option.value = shipment.assignedDriverId;
                    option.textContent = `${shipment.assignedDriverName} (Currently Assigned)`;
                    driverSelect.appendChild(option);
                }
                driverSelect.value = shipment.assignedDriverId;
                
                if (shipment.assignedTruckId && !Array.from(truckSelect.options).some(opt => opt.value == shipment.assignedTruckId)) {
                    const option = document.createElement('option');
                    option.value = shipment.assignedTruckId;
                    option.textContent = `${shipment.assignedTruckReg} (Currently Assigned)`;
                    truckSelect.appendChild(option);
                }
                if (shipment.assignedTruckId) {
                    truckSelect.value = shipment.assignedTruckId;
                }

                reassignReasonGroup.style.display = 'block';
                reassignReasonInput.required = true;
                document.getElementById('btnManageSubmit').textContent = 'Reassign / Update';
                manageModal.dataset.mode = 'reassign';
            } else {
                reassignReasonGroup.style.display = 'none';
                reassignReasonInput.required = false;
                document.getElementById('btnManageSubmit').textContent = 'Dispatch Shipment';
                manageModal.dataset.mode = 'assign';
            }

            // Bind action buttons
            document.getElementById('btnEditDetails').onclick = () => {
                document.getElementById('editShipmentId').value = shipment.id;
                document.getElementById('editPickup').value = shipment.pickupLocation || '';
                document.getElementById('editDelivery').value = shipment.deliveryLocations || '';
                document.getElementById('editGoods').value = shipment.goodsType || '';
                document.getElementById('editPriority').value = shipment.priority || 'NORMAL';
                document.getElementById('editStatus').value = shipment.status || 'CREATED';
                
                manageModal.style.display = 'none';
                document.getElementById('editModal').style.display = 'flex';
            };

            document.getElementById('btnViewHistory').onclick = () => {
                window.loadAuditHistory(shipment.id);
            };

            document.getElementById('btnViewPods').onclick = () => {
                window.loadShipmentPods(shipment.id);
            };

            manageModal.style.display = 'flex';
        } catch (e) {
            console.error(e);
            alert('Failed to load shipment details or dispatch resources. Ensure you have DISPATCHER/MANAGER role.');
        }
    };

    // Handle form submission
    document.getElementById('manageForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const shipmentId = document.getElementById('manageShipmentId').value;
        const driverId = document.getElementById('assignDriver').value;
        const truckId = document.getElementById('assignTruck').value;
        const mode = manageModal.dataset.mode;
        
        const payload = {
            driverId: parseInt(driverId),
            truckId: parseInt(truckId)
        };
        
        let url = `${API_URL}/dispatch/shipments/${shipmentId}/assign`;
        let method = 'POST';

        if (mode === 'reassign') {
            url = `${API_URL}/dispatch/shipments/${shipmentId}/reassign`;
            method = 'PUT';
            payload.reassignmentReason = document.getElementById('reassignReason').value;
        }

        try {
            const res = await fetch(url, {
                method: method,
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                throw new Error(errData.message || 'Failed to dispatch shipment');
            }

            // Success
            manageModal.style.display = 'none';
            document.getElementById('manageForm').reset();
            loadShipments();
            alert('Dispatch successful!');
        } catch (e) {
            console.error(e);
            alert(e.message);
        }
    });

    // Fleet Forms Submit Handlers
    document.getElementById('addTruckForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            registrationNo: document.getElementById('truckReg').value,
            type: document.getElementById('truckType').value,
            capacityTons: parseFloat(document.getElementById('truckCapacity').value),
            refrigeration: document.getElementById('truckRefrig').checked
        };
        try {
            const res = await fetch(`${API_URL}/fleet/trucks`, {
                method: 'POST',
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to add truck');
            }
            document.getElementById('addTruckModal').style.display = 'none';
            document.getElementById('addTruckForm').reset();
            alert('Truck added successfully!');
        } catch (e) {
            alert(e.message);
        }
    });

    document.getElementById('addDriverForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('driverName').value,
            phone: document.getElementById('driverPhone').value,
            experienceLevel: document.getElementById('driverExp').value,
            email: document.getElementById('driverEmail').value,
            password: document.getElementById('driverPassword').value
        };
        try {
            const res = await fetch(`${API_URL}/fleet/drivers`, {
                method: 'POST',
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to add driver');
            }
            document.getElementById('addDriverModal').style.display = 'none';
            document.getElementById('addDriverForm').reset();
            alert('Driver added successfully!');
        } catch (e) {
            alert(e.message);
        }
    });

    // Edit Shipment Submit Handler
    document.getElementById('editForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('editShipmentId').value;
        const payload = {
            pickupLocation: document.getElementById('editPickup').value,
            deliveryLocation: document.getElementById('editDelivery').value,
            goodsType: document.getElementById('editGoods').value,
            priority: document.getElementById('editPriority').value,
            status: document.getElementById('editStatus').value,
            specialInstructions: document.getElementById('editInstructions').value
        };

        try {
            const res = await fetch(`${API_URL}/shipments/${id}`, {
                method: 'PUT',
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to update shipment');
            }

            document.getElementById('editModal').style.display = 'none';
            document.getElementById('editForm').reset();
            loadShipments();
            alert('Shipment updated successfully!');
        } catch (e) {
            alert(e.message);
        }
    });

    // Load Audit History
    window.loadAuditHistory = async (id) => {
        try {
            const res = await fetch(`${API_URL}/audit/shipments/${id}`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Failed to fetch audit history');
            const history = await res.json();
            
            const timeline = document.getElementById('auditTimeline');
            timeline.innerHTML = '';
            
            if (history.length === 0) {
                timeline.innerHTML = '<p style="color:var(--text-muted); text-align:center;">No changes recorded yet.</p>';
            } else {
                history.forEach(entry => {
                    const div = document.createElement('div');
                    div.style.marginBottom = '1rem';
                    div.style.paddingLeft = '1rem';
                    div.style.borderLeft = '2px solid var(--primary)';
                    
                    const dateStr = new Date(entry.changedAt).toLocaleString();
                    div.innerHTML = `
                        <small style="color:var(--text-muted)">${dateStr}</small><br>
                        <strong>${entry.changedBy}</strong> changed <strong>${entry.changedField}</strong><br>
                        <span style="color:var(--danger)">- ${entry.oldValue || 'None'}</span><br>
                        <span style="color:var(--secondary)">+ ${entry.newValue || 'None'}</span>
                    `;
                    timeline.appendChild(div);
                });
            }
            
            document.getElementById('manageModal').style.display = 'none';
            document.getElementById('auditModal').style.display = 'flex';
        } catch (e) {
            alert(e.message);
        }
    };

    // Load PODs
    window.loadShipmentPods = async (id) => {
        try {
            const res = await fetch(`${API_URL}/pod/shipments/${id}`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Failed to fetch PODs');
            const pods = await res.json();
            
            const container = document.getElementById('podContainer');
            container.innerHTML = '';
            
            if (pods.length === 0) {
                container.innerHTML = '<p style="color:var(--text-muted); text-align:center;">No Proof of Delivery uploaded yet.</p>';
            } else {
                pods.forEach(pod => {
                    const div = document.createElement('div');
                    div.style.marginBottom = '1.5rem';
                    div.style.padding = '1rem';
                    div.style.background = 'rgba(255,255,255,0.05)';
                    div.style.borderRadius = '8px';
                    
                    const dateStr = new Date(pod.uploadTimestamp).toLocaleString();
                    const isImage = pod.fileType && pod.fileType.startsWith('image/');
                    
                    div.innerHTML = `
                        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom: 0.5rem;">
                            <small style="color:var(--text-muted)">Uploaded: ${dateStr}</small>
                            <button class="btn btn-sm btn-download-pod" data-id="${pod.id}" data-filename="${pod.originalFileName}">Download</button>
                        </div>
                        <p style="margin-bottom: 0.5rem;"><strong>File:</strong> ${pod.originalFileName}</p>
                        ${pod.notes ? `<p style="margin-bottom: 0.5rem;"><strong>Notes:</strong> ${pod.notes}</p>` : ''}
                        ${isImage ? `<div class="img-preview-container" id="preview-${pod.id}" style="margin-top:0.5rem; text-align:center;">Loading preview...</div>` : ''}
                    `;
                    container.appendChild(div);
                    
                    // Fetch file for download/preview
                    const fetchFile = async () => {
                        const fileRes = await fetch(`${API_URL}/pod/download/${pod.id}`, { headers: ApiService.getHeaders() });
                        if (fileRes.ok) {
                            const blob = await fileRes.blob();
                            const url = window.URL.createObjectURL(blob);
                            
                            // Setup download button
                            const btn = div.querySelector('.btn-download-pod');
                            btn.onclick = () => {
                                const a = document.createElement('a');
                                a.href = url;
                                a.download = pod.originalFileName;
                                a.click();
                            };
                            
                            // Setup preview if image
                            if (isImage) {
                                const previewContainer = div.querySelector(`#preview-${pod.id}`);
                                previewContainer.innerHTML = `<img src="${url}" style="max-width:100%; max-height:300px; border-radius:4px; border:1px solid var(--border-color);" alt="POD Preview">`;
                            }
                        }
                    };
                    fetchFile();
                });
            }
            
            document.getElementById('manageModal').style.display = 'none';
            document.getElementById('podModal').style.display = 'flex';
        } catch (e) {
            alert(e.message);
        }
    };

    // Load Staff
    const loadStaff = async () => {
        try {
            const res = await fetch(`${API_URL}/admin/staff`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Failed to load staff');
            const staff = await res.json();
            const tbody = document.getElementById('staffTableBody');
            tbody.innerHTML = '';
            if (staff.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" class="text-center">No staff found.</td></tr>';
            } else {
                staff.forEach(s => {
                    const tr = document.createElement('tr');
                    const isActive = s.active ? '<span class="status-badge status-DELIVERED">Active</span>' : '<span class="status-badge status-EXCEPTION">Inactive</span>';
                    tr.innerHTML = `
                        <td>${s.name}</td>
                        <td>${s.email}</td>
                        <td>${s.role}</td>
                        <td>${isActive}</td>
                        <td>
                            ${s.active && s.email !== user.email ? `<button class="btn" style="background:var(--danger); padding:0.2rem 0.5rem;" onclick="deactivateStaff(${s.id})">Deactivate</button>` : ''}
                        </td>
                    `;
                    tbody.appendChild(tr);
                });
            }
        } catch (e) {
            console.error(e);
        }
    };

    // Add Staff Submit
    document.getElementById('addStaffForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('staffName').value,
            email: document.getElementById('staffEmail').value,
            password: document.getElementById('staffPassword').value,
            role: document.getElementById('staffRole').value
        };
        try {
            const res = await fetch(`${API_URL}/admin/staff`, {
                method: 'POST',
                headers: ApiService.getHeaders(),
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const err = await res.json().catch(()=>({}));
                throw new Error(err.message || 'Failed to add staff');
            }
            document.getElementById('addStaffForm').reset();
            loadStaff();
        } catch (e) {
            alert(e.message);
        }
    });

    // Deactivate Staff
    window.deactivateStaff = async (id) => {
        if (!confirm('Are you sure you want to deactivate this user?')) return;
        try {
            const res = await fetch(`${API_URL}/admin/staff/${id}`, {
                method: 'DELETE',
                headers: ApiService.getHeaders()
            });
            if (!res.ok) throw new Error('Failed to deactivate staff');
            loadStaff();
        } catch (e) {
            alert(e.message);
        }
    };

    // Load Reports
    const loadReports = async () => {
        try {
            const res = await fetch(`${API_URL}/reports/summary`, { headers: ApiService.getHeaders() });
            if (!res.ok) throw new Error('Failed to load reports');
            const report = await res.json();
            
            const content = document.getElementById('reportsContent');
            let statusHtml = '';
            for (const [status, count] of Object.entries(report.shipmentsByStatus)) {
                statusHtml += `<div style="display:flex; justify-content:space-between; padding:0.5rem; border-bottom:1px solid rgba(255,255,255,0.1);">
                    <span>${status.replace('_', ' ')}</span>
                    <strong>${count}</strong>
                </div>`;
            }

            content.innerHTML = `
                <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin-bottom: 1.5rem;">
                    <div style="background: rgba(255,255,255,0.05); padding: 1rem; border-radius: 8px; text-align: center;">
                        <h4 style="color:var(--text-muted); margin-bottom:0.5rem;">Total Shipments</h4>
                        <div style="font-size:2rem; font-weight:bold;">${report.totalShipments}</div>
                    </div>
                    <div style="background: rgba(255,255,255,0.05); padding: 1rem; border-radius: 8px; text-align: center;">
                        <h4 style="color:var(--text-muted); margin-bottom:0.5rem;">Successful Deliveries</h4>
                        <div style="font-size:2rem; font-weight:bold; color:var(--secondary);">${report.totalDelivered}</div>
                    </div>
                    <div style="background: rgba(255,255,255,0.05); padding: 1rem; border-radius: 8px; text-align: center;">
                        <h4 style="color:var(--text-muted); margin-bottom:0.5rem;">Active Drivers</h4>
                        <div style="font-size:2rem; font-weight:bold;">${report.activeDrivers}</div>
                    </div>
                    <div style="background: rgba(255,255,255,0.05); padding: 1rem; border-radius: 8px; text-align: center;">
                        <h4 style="color:var(--text-muted); margin-bottom:0.5rem;">Available Trucks</h4>
                        <div style="font-size:2rem; font-weight:bold;">${report.availableTrucks}</div>
                    </div>
                </div>
                
                <h4 style="margin-bottom: 0.5rem;">Shipments by Status</h4>
                <div style="background: rgba(255,255,255,0.05); border-radius: 8px; padding: 0.5rem;">
                    ${statusHtml || '<p class="text-center" style="color:var(--text-muted);">No shipment data.</p>'}
                </div>
            `;
        } catch (e) {
            document.getElementById('reportsContent').innerHTML = `<p class="text-center" style="color:var(--danger);">${e.message}</p>`;
        }
    };

});
