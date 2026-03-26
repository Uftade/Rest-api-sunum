<script setup>
import { ref, onMounted } from 'vue';
import { getAllStudents, createStudent, deleteStudent } from '@/services/api/StudentService';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import Card from 'primevue/card';

const students = ref([]);
const loading = ref(true);
const newStudent = ref({ name: '', email: '' });

// GET İsteği: Sunumdaki "Kaynakları Getir" kısmını temsil eder [cite: 31]
const loadStudents = async () => {
  loading.value = true;
  try {
    const response = await getAllStudents();
    students.value = response.data; // Sunucudan gelen JSON yanıtı [cite: 62]
  } catch (err) {
    console.error("Veri çekilemedi:", err);
  } finally {
    loading.value = false;
  }
};

// POST İsteği: "Yeni Kaynak Oluşturma" [cite: 31]
const saveStudent = async () => {
  if (newStudent.value.name && newStudent.value.email) {
    await createStudent(newStudent.value);
    newStudent.value = { name: '', email: '' }; // Formu temizle
    loadStudents(); // Listeyi güncelle
  }
};

// DELETE İsteği: "Kaynağı Silme" [cite: 31]
const removeStudent = async (id) => {
  await deleteStudent(id);
  loadStudents();
};

onMounted(loadStudents);
</script>

<template>
  <div class="p-6">
    <Card class="mb-6">
      <template #title>Yeni Öğrenci Kaydı (POST)</template>
      <template #content>
        <div class="flex gap-3">
          <InputText v-model="newStudent.name" placeholder="Öğrenci Adı" class="w-full" />
          <InputText v-model="newStudent.email" placeholder="E-posta" class="w-full" />
          <Button label="Kaydet" icon="pi pi-check" @click="saveStudent" severity="success" />
        </div>
      </template>
    </Card>

    <DataTable :value="students" :loading="loading" stripedRows showGridlines paginator :rows="5">
      <template #header>
        <div class="flex justify-between items-center">
          <span class="text-xl font-bold">Öğrenci Listesi (GET)</span>
          <Button icon="pi pi-refresh" @click="loadStudents" rounded text />
        </div>
      </template>
      <Column field="id" header="ID" sortable></Column>
      <Column field="name" header="Ad Soyad" sortable></Column>
      <Column field="email" header="E-posta" sortable></Column>
      <Column header="İşlemler">
        <template #body="slotProps">
          <Button icon="pi pi-trash" severity="danger" text @click="removeStudent(slotProps.data.id)" />
        </template>
      </Column>
    </DataTable>
  </div>
</template>