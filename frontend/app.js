async function submitOrder() {
    const orderId = document.getElementById('orderId').value;
    const amount = document.getElementById('amount').value;
    const resultDiv = document.getElementById('result');
    
    if (!orderId || !amount) {
        alert('Please fill out both fields.');
        return;
    }

    try {
        const response = await fetch('http://localhost:8080/api/orders', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ orderId, amount })
        });
        const data = await response.json();
        
        resultDiv.classList.remove('hidden', 'success', 'error');
        if (data.status === 'APPROVED') {
            resultDiv.classList.add('success');
            resultDiv.innerText = `Success: ${data.message}`;
        } else {
            resultDiv.classList.add('error');
            resultDiv.innerText = `Compensation Triggered: ${data.message}`;
        }
    } catch (error) {
        resultDiv.classList.remove('hidden', 'success', 'error');
        resultDiv.classList.add('error');
        resultDiv.innerText = 'Network error or server down.';
    }
}
