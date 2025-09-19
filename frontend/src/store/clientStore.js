import { create } from 'zustand';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const useClientStore = create((set, get) => ({
  // State
  clients: [],
  isLoading: false,
  isSubmitting: false,
  error: null,

  // Actions
  registerClient: async (clientData) => {
    set({ isSubmitting: true, error: null });
    
    try {
      const response = await axios.post(`${API_BASE_URL}/clientes`, clientData);
      
      if (response.status === 201 || response.status === 202) {
        set({ isSubmitting: false });
        return { success: true };
      } else {
        // Handle other successful but unexpected statuses
        set({ isSubmitting: false, error: `Unexpected status: ${response.status}` });
        return { success: false, error: `Unexpected status: ${response.status}` };
      }
    } catch (error) {
      set({ 
        isSubmitting: false, 
        error: error.response?.data?.message || 'Error al registrar cliente'
      });
      // Ensure a return in case of error
      return { success: false, error: error.response?.data?.message || 'Error al registrar cliente' };
    }
  },

  fetchClients: async () => {
    set({ isLoading: true, error: null });
    
    try {
      const response = await axios.get(`${API_BASE_URL}/reportes/clientes`);
      set({ 
        clients: response.data,
        isLoading: false 
      });
    } catch (error) {
      set({ 
        isLoading: false, 
        error: error.response?.data?.message || 'Error al obtener clientes'
      });
    }
  },

  clearError: () => set({ error: null }),

  // Polling function for dashboard updates
  startPolling: () => {
    const { fetchClients } = get();
    fetchClients(); // Initial fetch
    
    const interval = setInterval(() => {
      fetchClients();
    }, 5000); // Poll every 5 seconds
    
    return interval;
  },

  stopPolling: (intervalId) => {
    if (intervalId) {
      clearInterval(intervalId);
    }
  }
}));

export default useClientStore; 