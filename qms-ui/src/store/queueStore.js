import { create } from 'zustand'
import { persist } from 'zustand/middleware'

export const useQueueStore = create(
  persist(
    (set) => ({
      selectedCenterId: null,
      selectedServiceId: null,
      activeToken: null,
      setSelection: ({ centerId, serviceId }) =>
        set({
          selectedCenterId: centerId ?? null,
          selectedServiceId: serviceId ?? null,
        }),
      setActiveToken: (activeToken) => set({ activeToken }),
      clearActiveToken: () => set({ activeToken: null }),
    }),
    {
      name: 'qms_queue_state',
      partialize: (state) => ({
        selectedCenterId: state.selectedCenterId,
        selectedServiceId: state.selectedServiceId,
        activeToken: state.activeToken,
      }),
    },
  ),
)
