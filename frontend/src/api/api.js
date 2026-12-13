const API = import.meta.env.VITE_API_URL;

export async function request(path, { token, ...options } = {}) {
    const response = await fetch(`${API}${path}`, {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
            ...options?.headers,
        },
    });

    if (!response.ok) {
        let message = 'Something went wrong. Please try again.';
        try {
            const data = await response.json();
            const eventDateError = Array.isArray(data.details)
                ? data.details.find(detail => /^eventDate:/i.test(detail))
                : null;
            message = eventDateError?.replace(/^eventDate:\s*/i, '')
                || data.message || data.error || (typeof data === 'string' ? data : message);
        } catch { /* The response may be empty. */ }
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    if (response.status === 204) return null;
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}
