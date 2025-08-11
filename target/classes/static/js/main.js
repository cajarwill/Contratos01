/**
 * Main JavaScript file for the Contract Management System
 */

// Global variables
let currentSection = 'dashboard';

// Initialize the application when the DOM is fully loaded
document.addEventListener('DOMContentLoaded', function() {
    // Set the current date in the last update field
    updateLastUpdateTime();
    
    // Initialize charts
    initializeCharts();
    
    // Show the default section (dashboard)
    showSection('dashboard');
    
    // Set up event listeners for modal buttons
    setupModalListeners();
    
    // Load initial dashboard data from Google Sheets
    loadInitialDashboardData();
});

/**
 * Sets up event listeners for all modal buttons
 */
function setupModalListeners() {
    // New Contract button
    document.querySelectorAll('.btn-new-contract').forEach(button => {
        button.addEventListener('click', function() {
            const modal = new bootstrap.Modal(document.getElementById('newContractModal'));
            modal.show();
        });
    });
    
    // Filter Contracts button
    document.querySelectorAll('.btn-filter-contracts').forEach(button => {
        button.addEventListener('click', function() {
            const modal = new bootstrap.Modal(document.getElementById('filterModal'));
            modal.show();
        });
    });
    
    // New Order button
    document.querySelectorAll('.btn-new-order').forEach(button => {
        button.addEventListener('click', function() {
            const modal = new bootstrap.Modal(document.getElementById('newOrderModal'));
            modal.show();
        });
    });
    
    // Filter Orders button
    document.querySelectorAll('.btn-filter-orders').forEach(button => {
        button.addEventListener('click', function() {
            const modal = new bootstrap.Modal(document.getElementById('filterOrdersModal'));
            modal.show();
        });
    });
    
    // Form submissions
    setupFormSubmissions();
}

/**
 * Sets up form submission handlers
 */
function setupFormSubmissions() {
    // New Contract form
    const newContractForm = document.querySelector('#newContractModal form');
    if (newContractForm) {
        const saveButton = newContractForm.closest('.modal-content').querySelector('.btn-primary');
        saveButton.addEventListener('click', function() {
            // In a real application, this would submit the form data to the server
            console.log('Saving new contract...');
            
            // Close the modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('newContractModal'));
            modal.hide();
            
            // Show success message
            showToast('Contrato guardado correctamente', 'success');
            
            // Refresh data
            setTimeout(refreshData, 500);
        });
    }
    
    // New Order form
    const newOrderForm = document.querySelector('#newOrderModal form');
    if (newOrderForm) {
        const saveButton = newOrderForm.closest('.modal-content').querySelector('.btn-primary');
        saveButton.addEventListener('click', function() {
            // In a real application, this would submit the form data to the server
            console.log('Saving new order...');
            
            // Close the modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('newOrderModal'));
            modal.hide();
            
            // Show success message
            showToast('Pedido guardado correctamente', 'success');
            
            // Refresh data
            setTimeout(refreshData, 500);
        });
    }
    
    // Filter forms
    setupFilterForms();
}

/**
 * Sets up filter form handlers
 */
function setupFilterForms() {
    // Contracts filter form
    const filterContractsForm = document.querySelector('#filterModal form');
    if (filterContractsForm) {
        const applyButton = filterContractsForm.closest('.modal-content').querySelector('.btn-primary');
        applyButton.addEventListener('click', function() {
            // In a real application, this would apply the filters
            console.log('Applying contract filters...');
            
            // Close the modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('filterModal'));
            modal.hide();
            
            // Show message
            showToast('Filtros aplicados', 'info');
        });
        
        // Clear filters button
        const clearButton = filterContractsForm.closest('.modal-content').querySelector('.btn-outline-secondary');
        clearButton.addEventListener('click', function() {
            // Reset form
            filterContractsForm.reset();
        });
    }
    
    // Orders filter form
    const filterOrdersForm = document.querySelector('#filterOrdersModal form');
    if (filterOrdersForm) {
        const applyButton = filterOrdersForm.closest('.modal-content').querySelector('.btn-primary');
        applyButton.addEventListener('click', function() {
            // In a real application, this would apply the filters
            console.log('Applying order filters...');
            
            // Close the modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('filterOrdersModal'));
            modal.hide();
            
            // Show message
            showToast('Filtros aplicados', 'info');
        });
        
        // Clear filters button
        const clearButton = filterOrdersForm.closest('.modal-content').querySelector('.btn-outline-secondary');
        clearButton.addEventListener('click', function() {
            // Reset form
            filterOrdersForm.reset();
        });
    }
}

/**
 * Shows a toast notification
 * @param {string} message - The message to display
 * @param {string} type - The type of toast (success, info, warning, error)
 */
function showToast(message, type = 'info') {
    const toast = document.getElementById('liveToast');
    const toastBody = toast.querySelector('.toast-body');
    const toastIcon = toast.querySelector('.toast-header i');
    
    // Set message
    toastBody.textContent = message;
    
    // Set icon based on type
    toastIcon.className = 'bi me-2';
    switch (type) {
        case 'success':
            toastIcon.classList.add('bi-check-circle', 'text-success');
            break;
        case 'warning':
            toastIcon.classList.add('bi-exclamation-triangle', 'text-warning');
            break;
        case 'error':
            toastIcon.classList.add('bi-x-circle', 'text-danger');
            break;
        default: // info
            toastIcon.classList.add('bi-info-circle', 'text-info');
    }
    
    // Show toast
    const bsToast = new bootstrap.Toast(toast);
    bsToast.show();
}

/**
 * Updates the last update time display
 */
function updateLastUpdateTime() {
    const now = new Date();
    const lastUpdateElement = document.getElementById('lastUpdate');
    if (lastUpdateElement) {
        lastUpdateElement.textContent = 'Hoy ' + 
            now.getHours().toString().padStart(2, '0') + ':' + 
            now.getMinutes().toString().padStart(2, '0');
    }
}

/**
 * Shows the selected section and hides others
 * @param {string} sectionId - The ID of the section to show
 */
function showSection(sectionId) {
    // Update current section
    currentSection = sectionId;
    
    // Hide all sections first
    document.querySelectorAll('.content-section').forEach(section => {
        section.style.display = 'none';
    });
    
    // Show the selected section
    const sectionElement = document.getElementById(sectionId + '-section');
    if (sectionElement) {
        sectionElement.style.display = 'block';
    }
    
    // Update active state in the sidebar
    document.querySelectorAll('.sidebar .nav-link').forEach(link => {
        link.classList.remove('active');
    });
    
    // Find the link for this section and make it active
    const activeLink = document.querySelector(`.sidebar .nav-link[href="#${sectionId}"]`);
    if (activeLink) {
        activeLink.classList.add('active');
    }
    
    // Load section-specific data
    if (sectionId === 'contratos') {
        loadContractsSection();
    } else if (sectionId === 'dashboard') {
        // Refresh dashboard data when showing dashboard
        setTimeout(refreshData, 100);
    }
}

/**
 * Initializes all charts in the dashboard
 */
function initializeCharts() {
    // Category distribution chart
    const categoryCtx = document.getElementById('categoryChart');
    if (categoryCtx) {
        new Chart(categoryCtx, {
            type: 'doughnut',
            data: {
                labels: ['Medicamentos', 'Equipos', 'Servicios', 'Insumos', 'Otros'],
                datasets: [{
                    data: [35, 25, 20, 15, 5],
                    backgroundColor: [
                        '#4e73df',
                        '#1cc88a',
                        '#36b9cc',
                        '#f6c23e',
                        '#e74a3b'
                    ],
                    hoverBackgroundColor: [
                        '#2e59d9',
                        '#17a673',
                        '#2c9faf',
                        '#dda20a',
                        '#be2617'
                    ],
                    hoverBorderColor: "rgba(234, 236, 244, 1)",
                }]
            },
            options: {
                maintainAspectRatio: false,
                responsive: true,
                layout: {
                    padding: {
                        top: 0,
                        bottom: 0
                    }
                },
                plugins: {
                    legend: {
                        position: 'right',
                        align: 'center'
                    },
                    tooltip: {
                        callbacks: {
                            label: function(context) {
                                return context.label + ': ' + context.raw + '%';
                            }
                        }
                    }
                },
                cutout: '70%'
            }
        });
    }
}

/**
 * Refreshes the dashboard data
 */
function refreshData() {
    const refreshBtn = document.querySelector('button[onclick="refreshData()"]');
    const originalText = refreshBtn.innerHTML;
    
    // Show loading state
    refreshBtn.innerHTML = '<i class="bi bi-arrow-repeat"></i> Actualizando...';
    refreshBtn.disabled = true;
    
    // Fetch dashboard stats and recent contracts from API
    Promise.all([
        fetch('/api/dashboard/stats'),
        fetch('/api/dashboard/indice'),
        fetch('/api/dashboard/recent-contracts')
    ]).then(responses => {
        return Promise.all([
            responses[0].json(),
            responses[1].json(),
            responses[2].json()
        ]);
    }).then(([dashboardStats, indiceData, recentContracts]) => {
        // Update dashboard with real data
        updateDashboardStats(dashboardStats);
        updateIndiceData(indiceData);
        updateRecentContractsTable(recentContracts.recentContracts);
        
        // Update last update time
        updateLastUpdateTime();
        
        // Restore button state
        refreshBtn.innerHTML = originalText;
        refreshBtn.disabled = false;
        
        // Show success message
        showToast('Datos actualizados desde Google Sheets', 'success');
    }).catch(error => {
        console.error('Error fetching dashboard data:', error);
        
        // Update last update time anyway
        updateLastUpdateTime();
        
        // Restore button state
        refreshBtn.innerHTML = originalText;
        refreshBtn.disabled = false;
        
        // Show error message
        showToast('Error al actualizar datos: ' + error.message, 'error');
    });
}

/**
 * Updates dashboard statistics with real data
 * @param {Object} stats - Dashboard statistics from the API
 */
function updateDashboardStats(stats) {
    // Update stat cards
    const proximosVencerElement = document.getElementById('proximosVencer');
    if (proximosVencerElement && stats.contratosProximosAVencer !== undefined) {
        proximosVencerElement.textContent = stats.contratosProximosAVencer;
    }
    
    const contratosVigentesElement = document.getElementById('contratosVigentes');
    if (contratosVigentesElement && stats.contratosActivos !== undefined) {
        contratosVigentesElement.textContent = stats.contratosActivos;
    }
    
    const contratosVencidosElement = document.getElementById('contratosVencidos');
    if (contratosVencidosElement) {
        const vencidos = stats.contratosFinalizados || 0 + stats.contratosCancelados || 0;
        contratosVencidosElement.textContent = vencidos;
    }
    
    const totalContratosElement = document.getElementById('totalContratos');
    if (totalContratosElement && stats.totalContratos !== undefined) {
        totalContratosElement.textContent = stats.totalContratos;
    }
    
    // Update financial stats
    const presupuestoTotalElement = document.getElementById('presupuestoTotal');
    if (presupuestoTotalElement && stats.presupuestoTotalAsignado !== undefined) {
        presupuestoTotalElement.textContent = formatCurrency(stats.presupuestoTotalAsignado);
    }
    
    const presupuestoEjecutadoElement = document.getElementById('presupuestoEjecutado');
    if (presupuestoEjecutadoElement && stats.presupuestoTotalEjecutado !== undefined) {
        presupuestoEjecutadoElement.textContent = formatCurrency(stats.presupuestoTotalEjecutado);
    }
    
    // Update progress bar
    const porcentajeEjecucionBarra = document.getElementById('porcentajeEjecucionBarra');
    const porcentajeEjecucionTexto = document.getElementById('porcentajeEjecucionTexto');
    if (porcentajeEjecucionBarra && stats.porcentajePresupuestoEjecutado !== undefined) {
        const percentage = Math.round(stats.porcentajePresupuestoEjecutado);
        porcentajeEjecucionBarra.style.width = percentage + '%';
        porcentajeEjecucionBarra.setAttribute('aria-valuenow', percentage);
        porcentajeEjecucionBarra.textContent = percentage + '%';
        
        if (porcentajeEjecucionTexto) {
            porcentajeEjecucionTexto.textContent = `Actual: ${percentage}%`;
        }
    }
}

/**
 * Updates dashboard with data from INDICE sheet
 * @param {Array} indiceData - Raw data from INDICE sheet
 */
function updateIndiceData(indiceData) {
    console.log('Datos de hoja INDICE:', indiceData);
    
    // Check if we have valid data
    if (!indiceData || !Array.isArray(indiceData) || indiceData.length === 0) {
        console.warn('No hay datos válidos de la hoja INDICE');
        return;
    }
    
    // Log the data structure for debugging
    console.log('Estructura de datos INDICE:', {
        totalRows: indiceData.length,
        firstRow: indiceData[0],
        sampleData: indiceData.slice(0, 3)
    });
    
    // You can process and display specific data from INDICE here
    // For example, if INDICE contains summary statistics or KPIs
    // Parse the data according to your sheet structure
    
    // Show info toast about INDICE data
    showToast(`Datos de INDICE cargados: ${indiceData.length} filas`, 'info');
}

/**
 * Formats currency values
 * @param {number} value - The value to format
 * @returns {string} Formatted currency string
 */
function formatCurrency(value) {
    if (typeof value !== 'number') return '$0';
    
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        minimumFractionDigits: 0,
        maximumFractionDigits: 0
    }).format(value);
}

/**
 * Loads dashboard data on page load
 */
function loadInitialDashboardData() {
    // Load data when page loads
    refreshData();
}

/**
 * Handles adding and removing items from order
 */
document.addEventListener('click', function(e) {
    // Add new row to order items table
    if (e.target.closest('.btn-outline-primary') && e.target.closest('.card-footer')) {
        const tbody = e.target.closest('.card').querySelector('tbody');
        const newRow = document.createElement('tr');
        newRow.innerHTML = `
            <td><input type="text" class="form-control form-control-sm"></td>
            <td><input type="number" class="form-control form-control-sm"></td>
            <td><input type="number" class="form-control form-control-sm"></td>
            <td>$0</td>
            <td>
                <button type="button" class="btn btn-sm btn-outline-danger">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(newRow);
    }
    
    // Handle delete item button
    if (e.target.closest('.btn-outline-danger') && e.target.closest('tr')) {
        const row = e.target.closest('tr');
        const tbody = row.parentNode;
        
        // Don't remove if it's the only row
        if (tbody.children.length > 1) {
            tbody.removeChild(row);
        } else {
            // Clear inputs instead
            row.querySelectorAll('input').forEach(input => {
                input.value = '';
            });
            row.querySelector('td:nth-child(4)').textContent = '$0';
        }
        
        // Update total order value
        updateOrderTotal();
    }
});

/**
 * Calculates subtotals for order items
 */
document.addEventListener('input', function(e) {
    if (e.target.matches('input[type="number"]') && e.target.closest('tr')) {
        const row = e.target.closest('tr');
        const quantity = parseFloat(row.querySelector('td:nth-child(2) input').value) || 0;
        const unitPrice = parseFloat(row.querySelector('td:nth-child(3) input').value) || 0;
        const subtotal = quantity * unitPrice;
        
        // Update subtotal cell
        row.querySelector('td:nth-child(4)').textContent = '$' + subtotal.toFixed(2);
        
        // Update total order value
        updateOrderTotal();
    }
});

/**
 * Updates the total order value
 */
function updateOrderTotal() {
    const orderValueInput = document.getElementById('orderValue');
    if (!orderValueInput) return;
    
    let total = 0;
    const subtotals = document.querySelectorAll('#orderItems td:nth-child(4)');
    subtotals.forEach(cell => {
        const value = parseFloat(cell.textContent.replace('$', '')) || 0;
        total += value;
    });
    
    orderValueInput.value = total.toFixed(2);
}

/**
 * Filters contracts by status
 * @param {string} status - The status to filter by
 */
function filterByStatus(status) {
    // In a real application, this would navigate to the contracts section with a filter
    showSection('contratos');
    
    // Show a message indicating the filter
    showToast(`Filtrando por estado: ${status}`);
}

/**
 * Filters contracts by status
 * @param {string} status - The status to filter by
 */
function filterByStatus(status) {
    // In a real application, this would navigate to the contracts section with a filter
    showSection('contratos');
    
    // Show a message indicating the filter
    showToast(`Filtrando por estado: ${status}`, 'info');
}

// === CONTRACT EXECUTION FUNCTIONALITY ===

let currentContractSuffix = null;
let realContractsData = [];

/**
 * Shows daily execution data for a specific contract
 * @param {string} contractSuffix - The 3-digit suffix of the contract (e.g., "042")
 */
function viewDailyExecution(contractSuffix) {
    currentContractSuffix = contractSuffix;
    
    // Update display
    document.getElementById('current-contract-display').textContent = `CT-2023-${contractSuffix}`;
    
    // Show the section
    document.getElementById('daily-execution-section').style.display = 'block';
    
    // Show loading state
    showExecutionLoading();
    
    // Fetch execution data
    loadContractExecutionData(contractSuffix);
    
    // Scroll to the section
    document.getElementById('daily-execution-section').scrollIntoView({ 
        behavior: 'smooth' 
    });
    
    // Show info toast
    showToast(`Cargando ejecución diaria del contrato ${contractSuffix}`, 'info');
}

/**
 * Hides the daily execution section
 */
function hideDailyExecution() {
    document.getElementById('daily-execution-section').style.display = 'none';
    currentContractSuffix = null;
}

/**
 * Refreshes the current contract execution data
 */
function refreshDailyExecution() {
    if (currentContractSuffix) {
        showExecutionLoading();
        loadContractExecutionData(currentContractSuffix);
    }
}

/**
 * Shows loading state for execution data
 */
function showExecutionLoading() {
    document.getElementById('daily-execution-loading').style.display = 'block';
    document.getElementById('daily-execution-content').style.display = 'none';
    document.getElementById('daily-execution-error').style.display = 'none';
}

/**
 * Shows execution content
 */
function showExecutionContent() {
    document.getElementById('daily-execution-loading').style.display = 'none';
    document.getElementById('daily-execution-content').style.display = 'block';
    document.getElementById('daily-execution-error').style.display = 'none';
}

/**
 * Shows execution error
 * @param {string} errorMessage - The error message to display
 */
function showExecutionError(errorMessage) {
    document.getElementById('daily-execution-loading').style.display = 'none';
    document.getElementById('daily-execution-content').style.display = 'none';
    document.getElementById('daily-execution-error').style.display = 'block';
    document.getElementById('daily-execution-error-message').textContent = errorMessage;
}

/**
 * Loads contract execution data from the API
 * @param {string} contractSuffix - The 3-digit suffix of the contract
 */
function loadContractExecutionData(contractSuffix) {
    fetch(`/api/contracts/execution/${contractSuffix}`)
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }
            return response.json();
        })
        .then(data => {
            displayExecutionData(data);
            showExecutionContent();
            
            // Update metadata
            updateExecutionMetadata(data);
            
            showToast(`Datos de ejecución cargados correctamente para contrato ${contractSuffix}`, 'success');
        })
        .catch(error => {
            console.error('Error loading contract execution data:', error);
            showExecutionError(`Error al cargar datos: ${error.message}`);
            showToast(`Error al cargar ejecución del contrato ${contractSuffix}`, 'error');
        });
}

/**
 * Displays execution data in the table
 * @param {Object} data - The execution data from the API
 */
function displayExecutionData(data) {
    const headersRow = document.getElementById('daily-execution-headers');
    const dataBody = document.getElementById('daily-execution-data');
    
    // Clear existing content
    headersRow.innerHTML = '';
    dataBody.innerHTML = '';
    
    if (!data.executionData || data.executionData.length === 0) {
        // No data available
        headersRow.innerHTML = '<th colspan="100%" class="text-center">No hay datos disponibles</th>';
        dataBody.innerHTML = '<tr><td colspan="100%" class="text-center text-muted py-4">No se encontraron datos de ejecución para este contrato</td></tr>';
        return;
    }
    
    const executionData = data.executionData;
    
    // Create headers from first row (assuming first row contains headers)
    if (executionData.length > 0) {
        const headers = executionData[0];
        headers.forEach(header => {
            const th = document.createElement('th');
            th.textContent = header || 'Sin título';
            headersRow.appendChild(th);
        });
    }
    
    // Create data rows (skip first row if it contains headers)
    const dataRows = executionData.slice(1);
    dataRows.forEach((row, index) => {
        const tr = document.createElement('tr');
        
        // Add row data
        row.forEach(cell => {
            const td = document.createElement('td');
            td.textContent = cell || '';
            tr.appendChild(td);
        });
        
        // Add alternating row colors
        if (index % 2 === 0) {
            tr.classList.add('table-light');
        }
        
        dataBody.appendChild(tr);
    });
}

/**
 * Updates execution metadata display
 * @param {Object} data - The execution data from the API
 */
function updateExecutionMetadata(data) {
    // Update total rows
    const totalRows = data.executionData ? data.executionData.length - 1 : 0; // -1 for header row
    document.getElementById('execution-total-rows').textContent = totalRows;
    
    // Update last update time
    const now = new Date();
    document.getElementById('execution-last-update').textContent = 
        now.getHours().toString().padStart(2, '0') + ':' + 
        now.getMinutes().toString().padStart(2, '0');
    
    // Update status
    const statusElement = document.getElementById('execution-data-status');
    if (totalRows > 0) {
        statusElement.textContent = 'Actualizado';
        statusElement.className = 'badge bg-success';
    } else {
        statusElement.textContent = 'Sin datos';
        statusElement.className = 'badge bg-warning';
    }
}

/**
 * Loads execution summary for all contracts
 */
function loadAllContractsExecutionSummary() {
    return fetch('/api/contracts/execution/summary')
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            console.log('Resumen de ejecución de contratos:', data);
            return data;
        })
        .catch(error => {
            console.error('Error loading contracts execution summary:', error);
            throw error;
        });
}

/**
 * Loads real contracts from INDICE sheet
 */
function loadRealContracts() {
    return fetch('/api/contracts/execution/real-contracts')
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }
            return response.json();
        })
        .then(data => {
            console.log('Contratos reales cargados desde INDICE:', data);
            realContractsData = data.contracts || [];
            updateContractsTable(realContractsData);
            return data;
        })
        .catch(error => {
            console.error('Error loading real contracts:', error);
            showToast('Error al cargar contratos reales desde INDICE', 'error');
            throw error;
        });
}

/**
 * Updates the contracts table with real data
 * @param {Array} contracts - Array of contract objects
 */
function updateContractsTable(contracts) {
    const tbody = document.querySelector('#contratos-section tbody');
    if (!tbody) {
        console.warn('Contracts table body not found');
        return;
    }

    // Clear existing rows
    tbody.innerHTML = '';

    if (!contracts || contracts.length === 0) {
        // Show empty state
        tbody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-muted py-4">
                    <i class="bi bi-inbox" style="font-size: 2rem;"></i>
                    <br>No se encontraron contratos en la hoja INDICE
                </td>
            </tr>
        `;
        return;
    }

    // Add real contracts data
    contracts.forEach(contract => {
        const row = createContractRow(contract);
        tbody.appendChild(row);
    });

    showToast(`${contracts.length} contratos reales cargados desde INDICE`, 'success');
}

/**
 * Creates a table row for a contract
 * @param {Object} contract - Contract data object
 * @returns {HTMLElement} Table row element
 */
function createContractRow(contract) {
    const tr = document.createElement('tr');
    
    // Extract contract suffix from number (last 3 digits)
    const contractSuffix = extractContractSuffix(contract.numero);
    const executionPercentage = contract.porcentajeEjecucion || 0;
    const statusBadge = getStatusBadge(contract.estado);
    
    tr.innerHTML = `
        <td>${contract.numero || 'N/A'}</td>
        <td>${contract.nombre || 'Sin nombre'}</td>
        <td>${contract.cliente || 'N/A'}</td>
        <td>${formatDate(contract.fechaInicio) || 'N/A'}</td>
        <td>${formatDate(contract.fechaFin) || 'N/A'}</td>
        <td>${formatCurrency(contract.presupuestoTotal) || 'N/A'}</td>
        <td>
            <div class="progress" style="height: 6px;">
                <div class="progress-bar ${getProgressBarClass(executionPercentage)}" 
                     role="progressbar" 
                     style="width: ${executionPercentage}%" 
                     aria-valuenow="${executionPercentage}" 
                     aria-valuemin="0" 
                     aria-valuemax="100">
                </div>
            </div>
            <small class="text-muted">${executionPercentage}%</small>
        </td>
        <td>${statusBadge}</td>
        <td>
            <div class="btn-group btn-group-sm">
                <button type="button" class="btn btn-outline-primary" title="Ver detalles">
                    <i class="bi bi-eye"></i>
                </button>
                <button type="button" class="btn btn-outline-secondary" title="Editar">
                    <i class="bi bi-pencil"></i>
                </button>
                <button type="button" class="btn btn-outline-success" title="Nuevo pedido">
                    <i class="bi bi-cart-plus"></i>
                </button>
                <button type="button" class="btn btn-outline-info" title="Ver ejecución diaria" 
                        onclick="viewDailyExecution('${contractSuffix}')">
                    <i class="bi bi-calendar-week"></i>
                </button>
            </div>
        </td>
    `;
    
    return tr;
}

/**
 * Extracts contract suffix from contract number
 * @param {string} contractNumber - Full contract number
 * @returns {string} Last 3 digits or generated suffix
 */
function extractContractSuffix(contractNumber) {
    if (!contractNumber) return '000';
    
    // Try to extract last 3 digits
    const match = contractNumber.match(/(\d{3})$/);
    if (match) {
        return match[1];
    }
    
    // If no 3 digits found, try to extract any numbers
    const numbers = contractNumber.replace(/\D/g, '');
    if (numbers.length >= 3) {
        return numbers.slice(-3);
    }
    
    // Generate from hash if no numbers found
    let hash = 0;
    for (let i = 0; i < contractNumber.length; i++) {
        const char = contractNumber.charCodeAt(i);
        hash = ((hash << 5) - hash) + char;
        hash = hash & hash; // Convert to 32bit integer
    }
    return String(Math.abs(hash) % 1000).padStart(3, '0');
}

/**
 * Gets status badge HTML
 * @param {string} status - Contract status
 * @returns {string} HTML for status badge
 */
function getStatusBadge(status) {
    const statusLower = (status || 'activo').toLowerCase();
    
    switch (statusLower) {
        case 'activo':
        case 'vigente':
            return '<span class="badge bg-success">Vigente</span>';
        case 'finalizado':
        case 'terminado':
            return '<span class="badge bg-secondary">Finalizado</span>';
        case 'cancelado':
            return '<span class="badge bg-danger">Cancelado</span>';
        case 'proximo':
        case 'próximo':
            return '<span class="badge bg-warning text-dark">Próximo</span>';
        default:
            return '<span class="badge bg-info">Activo</span>';
    }
}

/**
 * Gets progress bar CSS class based on percentage
 * @param {number} percentage - Execution percentage
 * @returns {string} CSS class for progress bar
 */
function getProgressBarClass(percentage) {
    if (percentage >= 80) return 'bg-success';
    if (percentage >= 60) return 'bg-info';
    if (percentage >= 40) return 'bg-warning';
    return 'bg-danger';
}

/**
 * Formats date for display
 * @param {string} dateString - Date string
 * @returns {string} Formatted date or null
 */
function formatDate(dateString) {
    if (!dateString) return null;
    
    try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return dateString; // Return original if can't parse
        
        return date.toLocaleDateString('es-CO', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit'
        });
    } catch (error) {
        return dateString;
    }
}

/**
 * Updates recent contracts table in dashboard
 * @param {Array} contracts - Array of recent contract objects
 */
function updateRecentContractsTable(contracts) {
    const tbody = document.getElementById('recentContractsTable');
    if (!tbody) {
        console.warn('Recent contracts table not found');
        return;
    }

    // Clear existing rows
    tbody.innerHTML = '';

    if (!contracts || contracts.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center text-muted py-3">
                    No hay contratos recientes disponibles
                </td>
            </tr>
        `;
        return;
    }

    // Add recent contracts data
    contracts.forEach(contract => {
        const row = createRecentContractRow(contract);
        tbody.appendChild(row);
    });

    console.log(`${contracts.length} contratos recientes cargados en el dashboard`);
}

/**
 * Creates a table row for recent contract in dashboard
 * @param {Object} contract - Contract data object
 * @returns {HTMLElement} Table row element
 */
function createRecentContractRow(contract) {
    const tr = document.createElement('tr');
    
    const contractSuffix = extractContractSuffix(contract.numero);
    const executionPercentage = contract.porcentajeEjecucion || 0;
    const statusBadge = getStatusBadge(contract.estado);
    
    tr.innerHTML = `
        <td>${contract.numero || 'N/A'}</td>
        <td>${contract.nombre || 'Sin nombre'}</td>
        <td>${contract.cliente || 'N/A'}</td>
        <td>${formatDate(contract.fechaFin) || 'N/A'}</td>
        <td>${statusBadge}</td>
        <td>
            <div class="progress" style="height: 6px;">
                <div class="progress-bar ${getProgressBarClass(executionPercentage)}" 
                     role="progressbar" 
                     style="width: ${executionPercentage}%" 
                     aria-valuenow="${executionPercentage}" 
                     aria-valuemin="0" 
                     aria-valuemax="100">
                </div>
            </div>
            <small class="text-muted">${executionPercentage}%</small>
        </td>
    `;
    
    // Make row clickable to view daily execution
    tr.style.cursor = 'pointer';
    tr.onclick = () => {
        showSection('contratos');
        setTimeout(() => viewDailyExecution(contractSuffix), 500);
    };
    
    return tr;
}

/**
 * Loads real contracts when contracts section is shown
 */
function loadContractsSection() {
    console.log('Loading contracts section with real data...');
    loadRealContracts();
}