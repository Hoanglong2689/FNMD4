// Global variables
let deletePromotionId = null;
let deletePromotionTitle = null;

/**
 * Show delete confirmation modal
 * @param {number} id - Promotion ID
 * @param {string} title - Promotion title
 */
function confirmDelete(id, title) {
    deletePromotionId = id;
    deletePromotionTitle = title;

    const modal = document.getElementById('deleteModal');
    const message = document.getElementById('deleteMessage');

    message.innerHTML = `Bạn có muốn xóa chương trình khuyến mãi <strong>"${title}"</strong>?`;
    modal.style.display = 'block';

    // Prevent body scroll
    document.body.style.overflow = 'hidden';
}

/**
 * Close modal
 */
function closeModal() {
    const modal = document.getElementById('deleteModal');
    modal.style.display = 'none';

    // Reset variables
    deletePromotionId = null;
    deletePromotionTitle = null;

    // Restore body scroll
    document.body.style.overflow = 'auto';
}

/**
 * Proceed with deletion
 */
function proceedDelete() {
    if (deletePromotionId) {
        window.location.href = `/promotions/delete/${deletePromotionId}`;
    }
}

/**
 * Close modal when clicking outside
 */
window.onclick = function(event) {
    const modal = document.getElementById('deleteModal');
    if (event.target === modal) {
        closeModal();
    }
}

/**
 * Close modal on ESC key
 */
document.addEventListener('keydown', function(event) {
    if (event.key === 'Escape') {
        closeModal();
    }
});

/**
 * Auto-hide alerts after 5 seconds
 */
document.addEventListener('DOMContentLoaded', function() {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function(alert) {
        setTimeout(function() {
            alert.style.opacity = '0';
            setTimeout(function() {
                alert.style.display = 'none';
            }, 300);
        }, 5000);
    });
});

/**
 * Form validation enhancement
 */
document.addEventListener('DOMContentLoaded', function() {
    const form = document.querySelector('.promotion-form');

    if (form) {
        const startDateInput = document.getElementById('startDate');
        const endDateInput = document.getElementById('endDate');
        const discountInput = document.getElementById('discount');

        // Validate dates on change
        if (startDateInput && endDateInput) {
            const validateDates = function() {
                const startDate = new Date(startDateInput.value);
                const endDate = new Date(endDateInput.value);

                if (startDate && endDate) {
                    const diffTime = endDate - startDate;
                    const diffDays = diffTime / (1000 * 60 * 60 * 24);

                    if (diffDays < 1) {
                        endDateInput.setCustomValidity('Thời gian kết thúc phải lớn hơn thời gian bắt đầu ít nhất 1 ngày');
                    } else {
                        endDateInput.setCustomValidity('');
                    }
                }
            };

            startDateInput.addEventListener('change', validateDates);
            endDateInput.addEventListener('change', validateDates);
        }

        // Validate discount amount
        if (discountInput) {
            discountInput.addEventListener('input', function() {
                const value = parseFloat(this.value);
                if (value < 10000) {
                    this.setCustomValidity('Mức giảm giá phải lớn hơn 10.000 VNĐ');
                } else {
                    this.setCustomValidity('');
                }
            });
        }
    }
});

/**
 * Format currency input
 */
document.addEventListener('DOMContentLoaded', function() {
    const discountInput = document.getElementById('discount');

    if (discountInput) {
        discountInput.addEventListener('blur', function() {
            const value = parseFloat(this.value);
            if (!isNaN(value)) {
                // Round to nearest 1000
                const rounded = Math.round(value / 1000) * 1000;
                this.value = rounded;
            }
        });
    }
});

/**
 * Clear search form
 */
function clearSearch() {
    document.getElementById('searchDiscount').value = '';
    document.getElementById('searchStartDate').value = '';
    document.getElementById('searchEndDate').value = '';
}

/**
 * Add loading state to buttons
 */
document.addEventListener('DOMContentLoaded', function() {
    const forms = document.querySelectorAll('form');

    forms.forEach(function(form) {
        form.addEventListener('submit', function() {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Đang xử lý...';
            }
        });
    });
});

/**
 * Smooth scroll to top
 */
function scrollToTop() {
    window.scrollTo({
        top: 0,
        behavior: 'smooth'
    });
}

/**
 * Print table
 */
function printTable() {
    window.print();
}

/**
 * Export table to CSV (basic implementation)
 */
function exportToCSV() {
    const table = document.querySelector('.table');
    if (!table) return;

    let csv = [];
    const rows = table.querySelectorAll('tr');

    rows.forEach(function(row) {
        const cols = row.querySelectorAll('td, th');
        const csvRow = [];
        cols.forEach(function(col) {
            csvRow.push('"' + col.innerText.replace(/"/g, '""') + '"');
        });
        csv.push(csvRow.join(','));
    });

    const csvContent = csv.join('\n');
    const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);

    link.setAttribute('href', url);
    link.setAttribute('download', 'promotions.csv');
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

console.log('Cinema Promotion Management System - JavaScript Loaded Successfully');
