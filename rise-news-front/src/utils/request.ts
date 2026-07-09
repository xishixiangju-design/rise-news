import axios from 'axios';

const request = axios.create({
    baseURL: '/api', // Assuming proxy or same domain
    timeout: 10000
});

// Request interceptor
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// Response interceptor
request.interceptors.response.use(
    response => {
        const res = response.data;
        // Our backend wraps responses in Result object with code 200 for success
        if (res.code === 200) {
            return res.data;
        } else {
            // Handle logical errors
            return Promise.reject(new Error(res.message || 'Error'));
        }
    },
    error => {
        if (error.response) {
            const status = error.response.status;
            if (status === 401) {
                // handle unauthorized
                console.error('Unauthorized, please login.');
                localStorage.removeItem('token');
                window.location.href = '/auth/login';
            } else if (status === 403) {
                console.error('Forbidden');
            } else if (status === 400) {
                console.error('Validation Error: ', error.response.data.message);
            } else if (status === 500) {
                console.error('Server Error');
            }
        }
        return Promise.reject(error);
    }
);

export default request;
