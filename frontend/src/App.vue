<template>
  <div class="min-h-screen bg-gray-100">
    <header class="bg-blue-700 text-white py-4 shadow-md">
      <div class="max-w-5xl mx-auto px-4">
        <h1 class="text-2xl font-bold" data-testid="app-title">Locadora de Filmes</h1>
      </div>
    </header>

    <main class="max-w-5xl mx-auto px-4 py-6">
      <AlertMessage
        :message="alert.message"
        :type="alert.type"
        :visible="alert.visible"
        @close="alert.visible = false"
      />

      <FilmeForm
        :filme="selectedFilme"
        @submit="handleSubmit"
        @cancel="cancelEdit"
      />

      <FilmeTable
        :filmes="filmes"
        @edit="startEdit"
        @delete="confirmDelete"
      />

      <ConfirmDialog
        :visible="confirmDialog.visible"
        :message="confirmDialog.message"
        @confirm="handleDelete"
        @cancel="confirmDialog.visible = false"
      />
    </main>
  </div>
</template>

<script>
import filmeService from './services/filmeService.js'
import AlertMessage from './components/AlertMessage.vue'
import ConfirmDialog from './components/ConfirmDialog.vue'
import FilmeForm from './components/FilmeForm.vue'
import FilmeTable from './components/FilmeTable.vue'

export default {
  name: 'App',
  components: { AlertMessage, ConfirmDialog, FilmeForm, FilmeTable },
  data() {
    return {
      filmes: [],
      selectedFilme: null,
      alert: { message: '', type: 'info', visible: false },
      confirmDialog: { visible: false, message: '', filmeId: null },
    }
  },
  async mounted() {
    await this.loadFilmes()
  },
  methods: {
    async loadFilmes() {
      try {
        this.filmes = await filmeService.findAll()
      } catch (error) {
        this.showAlert(error.message, 'error')
      }
    },
    async handleSubmit(form) {
      try {
        if (this.selectedFilme?.id) {
          await filmeService.update(this.selectedFilme.id, form)
          this.showAlert('Filme atualizado com sucesso!', 'success')
        } else {
          await filmeService.create(form)
          this.showAlert('Filme cadastrado com sucesso!', 'success')
        }
        this.selectedFilme = null
        await this.loadFilmes()
      } catch (error) {
        this.showAlert(error.message, 'error')
      }
    },
    startEdit(filme) {
      this.selectedFilme = { ...filme }
    },
    cancelEdit() {
      this.selectedFilme = null
    },
    confirmDelete(filme) {
      this.confirmDialog = {
        visible: true,
        message: `Deseja excluir o filme "${filme.titulo}"?`,
        filmeId: filme.id,
      }
    },
    async handleDelete() {
      try {
        await filmeService.remove(this.confirmDialog.filmeId)
        this.confirmDialog.visible = false
        this.showAlert('Filme excluído com sucesso!', 'success')
        await this.loadFilmes()
      } catch (error) {
        this.confirmDialog.visible = false
        this.showAlert(error.message, 'error')
      }
    },
    showAlert(message, type) {
      this.alert = { message, type, visible: true }
    },
  },
}
</script>
