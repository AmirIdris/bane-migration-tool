<template>
  <v-app>
    <!-- App Bar -->
    <v-app-bar color="primary" elevation="4">
      <template v-slot:prepend>
        <v-icon icon="mdi-swap-horizontal-bold" size="large" class="ml-4"></v-icon>
      </template>
      <v-app-bar-title class="text-h5 font-weight-bold">
        Acme - Client Migration Tool
      </v-app-bar-title>
      <template v-slot:append>
        <v-btn
          icon="mdi-refresh"
          @click="refreshAll"
          :loading="refreshing"
          class="mr-2"
        ></v-btn>
        <v-chip class="mr-4" color="white" variant="outlined">
          <v-icon icon="mdi-api" start></v-icon>
          API: Connected
        </v-chip>
      </template>
    </v-app-bar>

    <!-- Main Content -->
    <v-main class="bg-grey-lighten-4">
      <v-container fluid class="pa-6">
        <!-- Header Section -->
        <v-row class="mb-4">
          <v-col cols="12">
            <v-card elevation="0" color="transparent">
              <v-card-text>
                <h1 class="text-h4 font-weight-bold mb-2">
                  Client Migration Dashboard
                </h1>
                <p class="text-subtitle-1 text-grey-darken-1">
                  Migrate clients from LegacyCRM to NewConnect system
                </p>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>

        <!-- Stats Cards -->
        <v-row class="mb-4">
          <v-col cols="12" md="6">
            <v-card color="purple-lighten-5" elevation="2">
              <v-card-text class="d-flex align-center">
                <v-avatar color="purple" size="56" class="mr-4">
                  <v-icon icon="mdi-database" size="large"></v-icon>
                </v-avatar>
                <div>
                  <div class="text-h4 font-weight-bold">{{ legacyCount }}</div>
                  <div class="text-subtitle-1 text-grey-darken-1">
                    Legacy Clients Remaining
                  </div>
                </div>
              </v-card-text>
            </v-card>
          </v-col>
          <v-col cols="12" md="6">
            <v-card color="green-lighten-5" elevation="2">
              <v-card-text class="d-flex align-center">
                <v-avatar color="success" size="56" class="mr-4">
                  <v-icon icon="mdi-check-circle" size="large"></v-icon>
                </v-avatar>
                <div>
                  <div class="text-h4 font-weight-bold">{{ migratedCount }}</div>
                  <div class="text-subtitle-1 text-grey-darken-1">
                    Clients Migrated
                  </div>
                </div>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>

        <!-- Tabbed Tables Section -->
        <v-row>
          <v-col cols="12">
            <v-card elevation="2">
              <v-tabs v-model="activeTab" bg-color="white">
                <v-tab value="legacy">
                  <v-icon icon="mdi-database" start></v-icon>
                  Legacy Clients
                  <v-chip 
                    color="primary" 
                    variant="flat" 
                    size="small" 
                    class="ml-2"
                  >
                    {{ legacyCount }}
                  </v-chip>
                </v-tab>
                <v-tab value="migrated">
                  <v-icon icon="mdi-cloud" start></v-icon>
                  Migrated Clients
                  <v-chip 
                    color="success" 
                    variant="flat" 
                    size="small" 
                    class="ml-2"
                  >
                    {{ migratedCount }}
                  </v-chip>
                </v-tab>
              </v-tabs>

              <v-card-text>
                <v-window v-model="activeTab">
                  <v-window-item value="legacy">
                    <LegacyClientsTable
                      ref="legacyTable"
                      @migration-success="handleMigrationSuccess"
                      @migration-error="handleMigrationError"
                    />
                  </v-window-item>
                  <v-window-item value="migrated">
                    <MigratedClientsTable ref="migratedTable" />
                  </v-window-item>
                </v-window>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>

        <!-- Footer Info -->
        <v-row class="mt-6">
          <v-col cols="12">
            <v-card elevation="0" color="transparent">
              <v-card-text class="text-center text-grey">
                <v-icon icon="mdi-information" size="small" class="mr-1"></v-icon>
                Inpart Internal Tool • Version 1.0.0
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </v-container>
    </v-main>

    <!-- Snackbar for notifications -->
    <v-snackbar
      v-model="snackbar.show"
      :color="snackbar.color"
      :timeout="snackbar.timeout"
      location="top right"
      elevation="24"
    >
      <div class="d-flex align-center">
        <v-icon
          :icon="snackbar.icon"
          class="mr-3"
          size="large"
        ></v-icon>
        <div>
          <div class="text-subtitle-1 font-weight-bold">
            {{ snackbar.title }}
          </div>
          <div class="text-body-2">{{ snackbar.message }}</div>
        </div>
      </div>
      <template v-slot:actions>
        <v-btn
          variant="text"
          icon="mdi-close"
          @click="snackbar.show = false"
        ></v-btn>
      </template>
    </v-snackbar>
  </v-app>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import LegacyClientsTable from './components/LegacyClientsTable.vue'
import MigratedClientsTable from './components/MigratedClientsTable.vue'

// Refs to child components
const legacyTable = ref(null)
const migratedTable = ref(null)

// State for refresh
const refreshing = ref(false)

// State for active tab
const activeTab = ref('legacy')

// State for statistics
const legacyCount = ref(0)
const migratedCount = ref(0)

// Snackbar state
const snackbar = ref({
  show: false,
  title: '',
  message: '',
  color: 'success',
  icon: 'mdi-check-circle',
  timeout: 4000,
})

/**
 * Show success notification
 */
const showSuccess = (message) => {
  snackbar.value = {
    show: true,
    title: 'Success',
    message,
    color: 'success',
    icon: 'mdi-check-circle',
    timeout: 4000,
  }
}

/**
 * Show error notification
 */
const showError = (message) => {
  snackbar.value = {
    show: true,
    title: 'Error',
    message,
    color: 'error',
    icon: 'mdi-alert-circle',
    timeout: 6000,
  }
}

/**
 * Handle successful migration
 */
const handleMigrationSuccess = (message) => {
  showSuccess(message)
  // Refresh both tables after successful migration
  setTimeout(() => {
    refreshAll()
  }, 500)
}

/**
 * Handle migration error
 */
const handleMigrationError = (message) => {
  showError(message)
}

/**
 * Refresh all data
 */
const refreshAll = async () => {
  refreshing.value = true
  try {
    // Refresh both tables
    if (legacyTable.value) {
      await legacyTable.value.loadClients()
    }
    if (migratedTable.value) {
      await migratedTable.value.loadClients()
    }
    // Update counts
    updateCounts()
  } catch (error) {
    console.error('Error refreshing data:', error)
  } finally {
    refreshing.value = false
  }
}

/**
 * Update statistics counts
 */
const updateCounts = () => {
  // Get counts from the API responses
  // This is a simplified version; in production you might want to fetch stats separately
  import('./services/api').then(({ migrationApi }) => {
    migrationApi.getLegacyClients().then((response) => {
      legacyCount.value = response.data.length
    })
    migrationApi.getMigratedClients().then((response) => {
      migratedCount.value = response.data.length
    })
  })
}

// Initialize on mount
onMounted(() => {
  updateCounts()
})
</script>

<style>
/* Global styles */
* {
  font-family: 'Roboto', sans-serif;
}

/* Smooth transitions */
.v-card,
.v-btn,
.v-chip {
  transition: all 0.3s ease;
}

.v-card:hover {
  transform: translateY(-2px);
}
</style>

