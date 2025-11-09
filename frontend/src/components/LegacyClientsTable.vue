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
        loading-text="Loading clients..."
        no-data-text="No legacy clients found"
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

        <!-- Actions column with migrate button -->
        <template v-slot:item.actions="{ item }">
          <v-btn
            color="success"
            variant="elevated"
            size="small"
            @click="confirmMigration(item)"
            :loading="migratingId === item.id"
            prepend-icon="mdi-chevron-double-right"
          >
            MIGRATE
          </v-btn>
        </template>
      </v-data-table>

    <!-- Confirmation Dialog -->
    <v-dialog v-model="confirmDialog" max-width="500">
      <v-card>
        <v-card-title class="text-h5">
          <v-icon icon="mdi-alert-circle" color="warning" class="mr-2"></v-icon>
          Confirm Migration
        </v-card-title>
        <v-card-text>
          <p class="text-body-1 mb-2">
            Are you sure you want to migrate this client to the new system?
          </p>
          <v-card v-if="selectedClient" variant="outlined" class="mt-3">
            <v-card-text>
              <div><strong>Name:</strong> {{ selectedClient.name }}</div>
              <div><strong>Email:</strong> {{ selectedClient.email }}</div>
              <div><strong>Company:</strong> {{ selectedClient.company }}</div>
            </v-card-text>
          </v-card>
        </v-card-text>
        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn color="grey" variant="text" @click="confirmDialog = false">
            Cancel
          </v-btn>
          <v-btn
            color="success"
            variant="elevated"
            @click="migrate"
            :loading="migratingId === selectedClient?.id"
          >
            Confirm Migration
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import migrationApi from '../services/api'

// Define emits
const emit = defineEmits(['migrationSuccess', 'migrationError'])

// Reactive state
const clients = ref([])
const loading = ref(false)
const search = ref('')
const migratingId = ref(null)
const confirmDialog = ref(false)
const selectedClient = ref(null)

// Table headers
const headers = [
  { title: 'NAME', key: 'name', sortable: true },
  { title: 'EMAIL', key: 'email', sortable: true },
  { title: 'COMPANY', key: 'company', sortable: true },
  { title: 'ACTIONS', key: 'actions', sortable: false, align: 'center' },
]

/**
 * Load legacy clients from API
 */
const loadClients = async () => {
  loading.value = true
  try {
    const response = await migrationApi.getLegacyClients(search.value)
    clients.value = response.data
  } catch (error) {
    console.error('Error loading legacy clients:', error)
    emit('migrationError', 'Failed to load legacy clients')
  } finally {
    loading.value = false
  }
}

/**
 * Show confirmation dialog
 */
const confirmMigration = (client) => {
  selectedClient.value = client
  confirmDialog.value = true
}

/**
 * Migrate a client
 */
const migrate = async () => {
  if (!selectedClient.value) return

  const clientId = selectedClient.value.id
  const clientName = selectedClient.value.name

  migratingId.value = clientId
  confirmDialog.value = false

  try {
    await migrationApi.migrateClient(clientId)
    emit('migrationSuccess', `Client "${clientName}" migrated successfully!`)
    await loadClients() // Refresh the list
  } catch (error) {
    const errorMessage =
      error.response?.data?.message || `Failed to migrate client "${clientName}"`
    emit('migrationError', errorMessage)
  } finally {
    migratingId.value = null
    selectedClient.value = null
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

