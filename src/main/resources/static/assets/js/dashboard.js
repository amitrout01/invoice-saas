document.addEventListener("DOMContentLoaded", function () {
    fetchDashboardMetrics();
});

function fetchDashboardMetrics() {
    fetch('/api/v1/dashboard', {
        headers: {
            'Accept': 'application/json'
        }
    })
        .then(response => response.json())
        .then(data => {
            if (data && (data.success === "true" || data.status === "200")) {
                const metrics = data.data;
                if (metrics) {
                    const revElem = document.querySelector(".dashboard-value:nth-child(2)");
                    if (revElem) revElem.textContent = "₹" + (metrics.totalRevenue || 0);
                    const values = document.querySelectorAll(".dashboard-value");
                    if (values.length > 1) values[1].textContent = metrics.totalInvoices || 0;
                    if (values.length > 2) values[2].textContent = metrics.totalCustomers || 0;
                    if (values.length > 3) values[3].textContent = metrics.totalProducts || 0;
                }
            }
        })
        .catch(error => console.error('Error fetching dashboard metrics:', error));
}
