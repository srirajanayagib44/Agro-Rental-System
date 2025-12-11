// Basic JavaScript for the Agro Equipment Rental System

// Function to validate booking dates
function validateBookingDates() {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;
    const today = new Date().toISOString().split('T')[0];

    if (startDate < today) {
        alert('Start date cannot be in the past.');
        return false;
    }

    if (endDate <= startDate) {
        alert('End date must be after start date.');
        return false;
    }

    return true;
}

// Function to confirm payment
function confirmPayment() {
    return confirm('Are you sure you want to proceed with the payment?');
}

// Add event listeners when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    const bookingForm = document.querySelector('form[action*="bookings/create"]');
    if (bookingForm) {
        bookingForm.addEventListener('submit', function(e) {
            if (!validateBookingDates()) {
                e.preventDefault();
            }
        });
    }

    const paymentForm = document.querySelector('form[action*="payments/process"]');
    if (paymentForm) {
        paymentForm.addEventListener('submit', function(e) {
            if (!confirmPayment()) {
                e.preventDefault();
            }
        });
    }
});
