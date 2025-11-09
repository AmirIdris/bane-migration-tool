<template>
  <div>
    <!-- Search field -->
    <v-text-field
      v-model="search"
      prepend-inner-icon="mdi-magnify"
      label="Search by name, email, or company"
      single-line
      hide-details
      clearable
      variant="outlined"
      density="comfortable"
      class="mb-4"
    ></v-text-field>

    <!-- Data table -->
      <v-data-table
        :headers="headers"
        :items="clients"
        :loading="loading"
        :search="search"
        class="elevation-1"
        loading-text="Loading migrated clients..."
        no-data-text="No clients have been migrated yet"
      >
        <!-- Email column with icon -->
        <template v-slot:item.email="{ item }">
          <div class="d-flex align-center">
            <v-icon icon="mdi-email" size="small" class="mr-2"></v-icon>
            {{ item.email }}
          </div>
        </template>

        <!-- Company column with icon -->
        <template v-slot:item.company="{ item }">
          <div class="d-flex align-center">
            <v-icon icon="mdi-office-building" size="small" class="mr-2"></v-icon>
            {{ item.company }}
          </div>
        </template>

        <!-- Migration timestamp with formatting -->
        <template v-slot:item.migratedAt="{ item }">
          <v-chip
            color="success"
            variant="outlined"
            size="small"
            prepend-icon="mdi-clock-check-outline"
          >
            {{ formatDateTime(item.migratedAt) }}
          </v-chip>
        </template>

        <!-- Status badge -->
        <template v-slot:item.status="{ item }">
          <v-chip color="success" size="small" prepend-icon="mdi-check-circle">
            Migrated
          </v-chip>
        </template>
      </v-data-table>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import migrationApi from '../services/api'

// Reactive state
const clients = ref([])
const loading = ref(false)
const search = ref('')

// Table headers
const headers = [
  { title: 'NAME', key: 'name', sortable: true },
  { title: 'EMAIL', key: 'email', sortable: true },
  { title: 'COMPANY', key: 'company', sortable: true },
  { title: 'MIGRATED AT', key: 'migratedAt', sortable: true },
  { title: 'STATUS', key: 'status', sortable: false, align: 'center' },
]

/**
 * Format datetime for display
 */
const formatDateTime = (dateString) => {
  if (!dateString) return 'N/A'
  
  const date = new Date(dateString)
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)

  // Show relative time for recent migrations
  if (diffMins < 1) return 'Just now'
  if (diffMins < 60) return `${diffMins} min${diffMins > 1 ? 's' : ''} ago`
  if (diffHours < 24) return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`
  if (diffDays < 7) return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`

  // Otherwise show formatted date
  return date.toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * Load migrated clients from API
 */
const loadClients = async () => {
  loading.value = true
  try {
    const response = await migrationApi.getMigratedClients(search.value)
    clients.value = response.data
  } catch (error) {
    console.error('Error loading migrated clients:', error)
  } finally {
    loading.value = false
  }
}

// Watch search to reload clients (with debouncing)
let searchTimeout
watch(search, () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    loadClients()
  }, 300)
})

// Load clients on mount
onMounted(() => {
  loadClients()
})

// Expose refresh method for parent component
defineExpose({ loadClients })
</script>

<style scoped>
/* Component-specific styles */
</style>

