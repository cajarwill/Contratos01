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
    // In a real application, this would fetch data from the server
    // For demo purposes, we'll just show a loading indicator and update the last update time
    
    const refreshBtn = document.querySelector('button[onclick="refreshData()"]');
    const originalText = refreshBtn.innerHTML;
    
    // Show loading state
    refreshBtn.innerHTML = '<i class="bi bi-arrow-repeat"></i> Actualizando...';
    refreshBtn.disabled = true;
    
    // Simulate loading delay
    setTimeout(() => {
        // Update last update time
        updateLastUpdateTime();
        
        // Restore button state
        refreshBtn.innerHTML = originalText;
        refreshBtn.disabled = false;
        
        // Show success message
        showToast('Datos actualizados correctamente', 'success');
    }, 1000);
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