import axios from 'axios';

// API Base URL - Spring Boot backend
// Use environment variable for production compatibility
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // 401 hatası durumunda sadece token'ı temizle
    // Login sayfalarında yönlendirme yapma, hata mesajı gösterilsin
    if (error.response?.status === 401) {
      const currentPath = window.location.pathname;
      // Eğer login sayfasında değilse, ana sayfaya yönlendir
      if (!currentPath.includes('/login')) {
        localStorage.removeItem('token');
        localStorage.removeItem('userType');
        localStorage.removeItem('user');
        localStorage.removeItem('userBusinessCode');
        window.location.href = '/';
      }
    }
    return Promise.reject(error);
  }
);

// ============================================================================
// BUSINESS API
// ============================================================================
export const businessApi = {
  // Register new business
  register: (data) => api.post('/businesses/register', data),

  // Login business
  login: (data) => api.post('/businesses/login', data),

  // Get business profile
  getProfile: () => api.get('/businesses/me'),

  // Update business profile
  updateProfile: (data) => api.put('/businesses/me', data),

  // Delete business
  deleteProfile: () => api.delete('/businesses/me'),

  // Create time slot
  createTimeSlot: (data) => api.post('/businesses/me/slots', data),

  // Get all time slots for business
  getTimeSlots: () => api.get('/businesses/me/slots'),

  // Update time slot
  updateTimeSlot: (slotId, data) => api.put(`/businesses/me/slots/${slotId}`, data),

  // Delete time slot
  deleteTimeSlot: (slotId) => api.delete(`/businesses/me/slots/${slotId}`),

  // Get all appointments for business
  getAppointments: (params = {}) => api.get('/appointments/business', { params }),

  // Update appointment status
  updateAppointmentStatus: (appointmentId, status) => api.put(`/appointments/${appointmentId}/status`, status),
};

// ============================================================================
// USER API
// ============================================================================
export const userApi = {
  // Login user (by phone and business code)
  login: (data) => api.post('/users/login', data),

  // Get current user profile
  getProfile: () => api.get('/users/profile'),

  // Update user profile
  updateProfile: (data) => api.put('/users/profile', data),

  // Get available time slots for current business
  getAvailableSlots: (businessCode) => api.get(`/businesses/${businessCode}/slots`),

  // Get available slots by date
  getAvailableSlotsByDate: (businessCode, date) => api.get(`/businesses/${businessCode}/slots/date`, { params: { date } }),

  // Book appointment
  bookAppointment: (data) => api.post('/appointments', data),

  // Get user's appointments
  getAppointments: (params = {}) => api.get('/appointments', { params }),

  // Cancel appointment
  cancelAppointment: (id) => api.delete(`/appointments/${id}`),
};

// ============================================================================
// PUBLIC API
// ============================================================================
export const publicApi = {
  // Get business info by code
  getBusinessByCode: (code) => api.get(`/businesses/${code}`),

  // Get available time slots for business
  getAvailableSlots: (code) => api.get(`/businesses/${code}/slots`),

  // Get available slots by date
  getAvailableSlotsByDate: (code, date) => api.get(`/businesses/${code}/slots/date`, { params: { date } }),

  // Get public services
  getServices: (code) => api.get(`/businesses/${code}/services`),

  // Get public categories
  getCategories: (code) => api.get(`/businesses/${code}/categories`),

  // Get public employees
  getEmployees: (code) => api.get(`/businesses/${code}/employees`),

  // Get public branches
  getBranches: (code) => api.get(`/businesses/me/branches-public/${code}`),

  // Get public availability
  getAvailability: (code, date, serviceId) => api.get(`/businesses/${code}/availability`, { params: { date, serviceId } }),
};

// ============================================================================
// SERVICE API
// ============================================================================
export const serviceApi = {
  // Categories
  getCategories: () => api.get('/businesses/me/categories'),
  getCategory: (id) => api.get(`/businesses/me/categories/${id}`),
  createCategory: (data) => api.post('/businesses/me/categories', data),
  updateCategory: (id, data) => api.put(`/businesses/me/categories/${id}`, data),
  deleteCategory: (id) => api.delete(`/businesses/me/categories/${id}`),
  getCategoryServices: (categoryId) => api.get(`/businesses/me/categories/${categoryId}/services`),

  // Services
  getServices: () => api.get('/businesses/me/services'),
  getService: (id) => api.get(`/businesses/me/services/${id}`),
  createService: (data) => api.post('/businesses/me/services', data),
  updateService: (id, data) => api.put(`/businesses/me/services/${id}`, data),
  deleteService: (id) => api.delete(`/businesses/me/services/${id}`),
};

// ============================================================================
// EMPLOYEE API
// ============================================================================
export const employeeApi = {
  getEmployees: () => api.get('/businesses/me/employees'),
  getEmployee: (id) => api.get(`/businesses/me/employees/${id}`),
  createEmployee: (data) => api.post('/businesses/me/employees', data),
  updateEmployee: (id, data) => api.put(`/businesses/me/employees/${id}`, data),
  deleteEmployee: (id) => api.delete(`/businesses/me/employees/${id}`),
  assignServices: (id, serviceIds) => api.post(`/businesses/me/employees/${id}/services`, { serviceIds }),
  getEmployeesByService: (serviceId) => api.get(`/businesses/me/services/${serviceId}/employees`),
  getEmployeeWorkingHours: (employeeId) => api.get(`/businesses/me/employees/${employeeId}/working-hours`),
};

// ============================================================================
// BRANCH API
// ============================================================================
export const branchApi = {
  getBranches: () => api.get('/businesses/me/branches'),
  getBranch: (id) => api.get(`/businesses/me/branches/${id}`),
  createBranch: (data) => api.post('/businesses/me/branches', data),
  updateBranch: (id, data) => api.put(`/businesses/me/branches/${id}`, data),
  deleteBranch: (id) => api.delete(`/businesses/me/branches/${id}`),
  setMainBranch: (id) => api.post(`/businesses/me/branches/${id}/set-main`),
};

// ============================================================================
// CALENDAR API
// ============================================================================
export const calendarApi = {
  // Working Hours
  getWorkingHours: () => api.get('/businesses/me/working-hours'),
  updateWorkingHours: (data) => api.put('/businesses/me/working-hours', data),
  updateAllWorkingHours: (data) => api.put('/businesses/me/working-hours/bulk', data),

  // Holidays
  getHolidays: () => api.get('/businesses/me/holidays'),
  createHoliday: (data) => api.post('/businesses/me/holidays', data),
  updateHoliday: (id, data) => api.put(`/businesses/me/holidays/${id}`, data),
  deleteHoliday: (id) => api.delete(`/businesses/me/holidays/${id}`),

  // Time Slot Overrides
  getOverrides: (params) => api.get('/businesses/me/overrides', { params }),
  createOverride: (data) => api.post('/businesses/me/overrides', data),
  deleteOverride: (id) => api.delete(`/businesses/me/overrides/${id}`),

  // Calendar View
  getCalendar: (params) => api.get('/businesses/me/calendar', { params }),
};

// ============================================================================
// CUSTOMER API (CRM)
// ============================================================================
export const customerApi = {
  // Customers
  getCustomers: (params = {}) => api.get('/businesses/me/customers', { params }),
  getCustomer: (userId) => api.get(`/businesses/me/customers/${userId}`),
  updateCustomer: (userId, data) => api.put(`/businesses/me/customers/${userId}`, data),
  getCustomerAppointments: (userId, params = {}) => api.get(`/businesses/me/customers/${userId}/appointments`, { params }),
  getBirthdayCustomers: (month) => api.get('/businesses/me/customers/birthdays', { params: { month } }),

  // Customer Notes
  getCustomerNotes: (userId) => api.get(`/businesses/me/customers/${userId}/notes`),
  createCustomerNote: (userId, data) => api.post(`/businesses/me/customers/${userId}/notes`, data),
  updateCustomerNote: (userId, noteId, data) => api.put(`/businesses/me/customers/${userId}/notes/${noteId}`, data),
  deleteCustomerNote: (userId, noteId) => api.delete(`/businesses/me/customers/${userId}/notes/${noteId}`),

  // Customer Tags
  getTags: () => api.get('/businesses/me/tags'),
  createTag: (data) => api.post('/businesses/me/tags', data),
  updateTag: (id, data) => api.put(`/businesses/me/tags/${id}`, data),
  deleteTag: (id) => api.delete(`/businesses/me/tags/${id}`),
  getCustomerTags: (userId) => api.get(`/businesses/me/customers/${userId}/tags`),
  assignTag: (userId, tagId) => api.post(`/businesses/me/customers/${userId}/tags/${tagId}`),
  removeTag: (userId, tagId) => api.delete(`/businesses/me/customers/${userId}/tags/${tagId}`),
};

// ============================================================================
// REPORT API
// ============================================================================
export const reportApi = {
  getDashboardSummary: (period = 'month') => api.get('/businesses/me/dashboard/summary', { params: { period } }),
  getAppointmentsReport: (params) => api.get('/businesses/me/reports/appointments', { params }),
  getRevenueReport: (params) => api.get('/businesses/me/revenue', { params }),
  getServicePopularity: (params) => api.get('/businesses/me/reports/services', { params }),
  getEmployeePerformance: (params) => api.get('/businesses/me/reports/employees', { params }),
};

export default api;
