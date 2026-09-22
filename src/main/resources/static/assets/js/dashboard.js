document.addEventListener("DOMContentLoaded", function () {
    fetchDashboardMetrics();
});

function fetchDashboardMetrics() {
    fetch('/api/v1/dashboard')
        .then(response => response.json())
        .then(data => {
            if (data.success === "true") {
                const metrics = data.data;
                document.querySelector(".dashboard-value:nth-child(2)").textContent = "₹" + metrics.totalRevenue;
                document.querySelectorAll(".dashboard-value")[1].textContent = metrics.totalInvoices;
                document.querySelectorAll(".dashboard-value")[2].textContent = metrics.totalCustomers;
                document.querySelectorAll(".dashboard-value")[3].textContent = metrics.totalProducts;
            }
        })
        .catch(error => console.error('Error fetching dashboard metrics:', error));
}
