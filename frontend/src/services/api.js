import axios from 'axios'

/**
 * API Service for communicating with the backend.
 * Handles all HTTP requests to the Spring Boot REST API.
 */

// Base URL for API requests
const API_BASE_URL = 'http://localhost:8080/api'

// Create axios instance with default configuration
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000, // 10 seconds
})

// Request interceptor for logging
apiClient.interceptors.request.use(
  (config) => {
    console.log(`[API Request] ${config.method.toUpperCase()} ${config.url}`)
    return config
  },
  (error) => {
    console.error('[API Request Error]', error)
    return Promise.reject(error)
  }
)

// Response interceptor for logging and error handling
apiClient.interceptors.response.use(
  (response) => {
    console.log(`[API Response] ${response.status} ${response.config.url}`)
    return response
  },
  (error) => {
    console.error('[API Response Error]', error.response?.data || error.message)
    return Promise.reject(error)
  }
)

/**
 * API service object with all endpoints
 */
export const migrationApi = {
  /**
   * Get all legacy clients (not yet migrated)
   * @param {string} searchTerm - Optional search term to filter clients
   * @returns {Promise} Promise resolving to array of clients
   */
  getLegacyClients(searchTerm = '') {
    const params = searchTerm ? { search: searchTerm } : {}
    return apiClient.get('/legacy/clients', { params })
  },

  /**
   * Get all migrated clients
   * @param {string} searchTerm - Optional search term to filter clients
   * @returns {Promise} Promise resolving to array of clients
   */
  getMigratedClients(searchTerm = '') {
    const params = searchTerm ? { search: searchTerm } : {}
    return apiClient.get('/new/clients', { params })
  },

  /**
   * Migrate a client from legacy to new system
   * @param {number} clientId - ID of the client to migrate
   * @returns {Promise} Promise resolving to the migrated client
   */
  migrateClient(clientId) {
    return apiClient.post(`/migrate/${clientId}`)
  },
}

export default migrationApi

