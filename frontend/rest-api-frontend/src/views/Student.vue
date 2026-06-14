<script setup>
import { computed, ref, onMounted } from 'vue';
import { getAllStudents, createStudent, updateStudent, patchStudent as patchStudentRequest, deleteStudent } from '@/services/api/StudentService';
import DataTable from 'primevue/datatable';
import Column from 'primevue/column';
import Button from 'primevue/button';
import InputText from 'primevue/inputtext';
import Card from 'primevue/card';

const students = ref([]);
const loading = ref(true);
const newStudent = ref({ name: '', email: '' });
const editStudent = ref({ id: null, name: '', email: '' });
const patchStudentForm = ref({ id: null, name: '', email: '' });
const saveError = ref('');
const updateError = ref('');
const patchError = ref('');

const totalStudents = computed(() => students.value.length);
const uniqueDomains = computed(() => {
  const domains = students.value
    .map((student) => student.email?.split('@')[1]?.toLowerCase())
    .filter(Boolean);
  return new Set(domains).size;
});
const isFormValid = computed(() => {
  const email = newStudent.value.email?.trim();
  const hasName = Boolean(newStudent.value.name?.trim());
  const hasEmail = Boolean(email);
  return hasName && hasEmail;
});
const isEditFormValid = computed(() => {
  const email = editStudent.value.email?.trim();
  const hasId = editStudent.value.id !== null && editStudent.value.id !== undefined;
  const hasName = Boolean(editStudent.value.name?.trim());
  const hasEmail = Boolean(email);
  return hasId && hasName && hasEmail;
});
const isPatchFormValid = computed(() => {
  const hasId = patchStudentForm.value.id !== null && patchStudentForm.value.id !== undefined;
  const hasName = Boolean(patchStudentForm.value.name?.trim());
  const hasEmail = Boolean(patchStudentForm.value.email?.trim());
  return hasId && (hasName || hasEmail);
});

const loadStudents = async () => {
  loading.value = true;
  try {
    const response = await getAllStudents();
    students.value = response.data;
  } catch (err) {
    console.error('Veri cekilemedi:', err);
  } finally {
    loading.value = false;
  }
};

const saveStudent = async () => {
  saveError.value = '';

  if (!isFormValid.value) {
    saveError.value = 'Lutfen ad ve e-posta alanlarini doldurun.';
    return;
  }

  try {
    await createStudent({
      name: newStudent.value.name.trim(),
      email: newStudent.value.email.trim()
    });

    newStudent.value = { name: '', email: '' };
    await loadStudents();
  } catch (err) {
    console.error('Kaydetme hatasi:', err);
    saveError.value = 'Kayit islemi basarisiz oldu. Sunucu baglantisini kontrol edin.';
  }
};

const removeStudent = async (id) => {
  await deleteStudent(id);
  loadStudents();
};

const startEdit = (student) => {
  updateError.value = '';
  patchError.value = '';
  editStudent.value = {
    id: student.id,
    name: student.name || '',
    email: student.email || ''
  };
  patchStudentForm.value = {
    id: student.id,
    name: '',
    email: ''
  };
};

const clearEdit = () => {
  updateError.value = '';
  editStudent.value = { id: null, name: '', email: '' };
};

const clearPatch = () => {
  patchError.value = '';
  patchStudentForm.value = { id: null, name: '', email: '' };
};

const applyUpdate = async () => {
  updateError.value = '';

  if (!isEditFormValid.value) {
    updateError.value = 'Guncelleme icin once kalem ikonundan bir ogrenci secin ve alanlari doldurun.';
    return;
  }

  try {
    await updateStudent(editStudent.value.id, {
      name: editStudent.value.name.trim(),
      email: editStudent.value.email.trim()
    });

    clearEdit();
    await loadStudents();
  } catch (err) {
    console.error('Guncelleme hatasi:', err);
    updateError.value = 'Guncelleme basarisiz oldu. Sunucu baglantisini kontrol edin.';
  }
};

const applyPatchUpdate = async () => {
  patchError.value = '';

  if (!isPatchFormValid.value) {
    patchError.value = 'PATCH icin once bir ogrenci secin ve en az bir alan girin.';
    return;
  }

  const payload = {};

  if (patchStudentForm.value.name?.trim()) {
    payload.name = patchStudentForm.value.name.trim();
  }

  if (patchStudentForm.value.email?.trim()) {
    payload.email = patchStudentForm.value.email.trim();
  }

  try {
    await patchStudentRequest(patchStudentForm.value.id, payload);

    clearPatch();
    await loadStudents();
  } catch (err) {
    console.error('Patch hatasi:', err);
    patchError.value = 'PATCH islemi basarisiz oldu. Sunucu baglantisini kontrol edin.';
  }
};

onMounted(loadStudents);
</script>

<template>
  <section class="student-page">
    <div class="background-orb orb-left"></div>
    <div class="background-orb orb-right"></div>

    <div class="content-shell">
      <header class="hero-panel reveal-up">
        <div>
          <p class="hero-label">REST API Demo</p>
          <h1>Ogrenci Yonetim Paneli</h1>
          <p class="hero-subtitle">
            Ogrencileri ekleyin, listeleyin ve yonetin. Arayuz modernlestirildi ve daha okunakli hale getirildi.
          </p>
        </div>

        <div class="hero-actions">
          <Button
            icon="pi pi-refresh"
            label="Verileri Yenile"
            @click="loadStudents"
            :loading="loading"
            class="refresh-btn"
          />
        </div>
      </header>

      <div class="stats-grid reveal-up delay-1">
        <article class="stat-card">
          <span class="stat-title">Toplam Ogrenci</span>
          <strong class="stat-value">{{ totalStudents }}</strong>
        </article>
        <article class="stat-card">
          <span class="stat-title">E-posta Domaini</span>
          <strong class="stat-value">{{ uniqueDomains }}</strong>
        </article>
      </div>

      <Card class="form-card reveal-up delay-2">
        <template #title>
          <div class="card-title-row">
            <span>Yeni Ogrenci Kaydi</span>
            <small>POST /students</small>
          </div>
        </template>
        <template #content>
          <div class="form-grid">
            <InputText v-model="newStudent.name" placeholder="Ogrenci adi soyadi" class="modern-input" />
            <InputText v-model="newStudent.email" placeholder="ornek@mail.com" class="modern-input" />
            <Button
              label="Kaydet"
              icon="pi pi-check"
              @click="saveStudent"
              class="save-btn"
            />
          </div>
          <p v-if="saveError" class="form-error">{{ saveError }}</p>
        </template>
      </Card>

      <Card class="form-card reveal-up delay-2">
        <template #title>
          <div class="card-title-row">
            <span>Ogrenci Bilgisi Duzenle</span>
            <small>PUT /students/{id}</small>
          </div>
        </template>
        <template #content>
          <div class="form-grid">
            <InputText
              v-model="editStudent.name"
              placeholder="Duzenlenecek ogrenci adi"
              class="modern-input"
              :disabled="editStudent.id === null"
            />
            <InputText
              v-model="editStudent.email"
              placeholder="Duzenlenecek e-posta"
              class="modern-input"
              :disabled="editStudent.id === null"
            />
            <div class="edit-actions">
              <Button
                label="Guncelle"
                icon="pi pi-pencil"
                @click="applyUpdate"
                class="save-btn"
              />
              <Button
                label="Iptal"
                icon="pi pi-times"
                text
                @click="clearEdit"
                :disabled="editStudent.id === null"
              />
            </div>
          </div>
          <p class="edit-hint">
            Duzenlemek icin tablodan kalem ikonuna tikla.
          </p>
          <p v-if="updateError" class="form-error">{{ updateError }}</p>
        </template>
      </Card>

      <Card class="form-card reveal-up delay-3">
        <template #title>
          <div class="card-title-row">
            <span>Ogrenci Bilgisi Kismi Guncelle</span>
            <small>PATCH /students/{id}</small>
          </div>
        </template>
        <template #content>
          <div class="form-grid">
            <InputText
              v-model="patchStudentForm.name"
              placeholder="Sadece ad guncellemek istersen burayi doldur"
              class="modern-input"
              :disabled="patchStudentForm.id === null"
            />
            <InputText
              v-model="patchStudentForm.email"
              placeholder="Sadece e-posta guncellemek istersen burayi doldur"
              class="modern-input"
              :disabled="patchStudentForm.id === null"
            />
            <div class="edit-actions">
              <Button
                label="PATCH Uygula"
                icon="pi pi-file-edit"
                @click="applyPatchUpdate"
                class="save-btn"
              />
              <Button
                label="Temizle"
                icon="pi pi-times"
                text
                @click="clearPatch"
                :disabled="patchStudentForm.id === null"
              />
            </div>
          </div>
          <p class="edit-hint">
            PATCH icin yine tablodan kalem ikonuyla ogrenci sec. Secili ID: {{ patchStudentForm.id ?? '-' }}
          </p>
          <p v-if="patchError" class="form-error">{{ patchError }}</p>
        </template>
      </Card>

      <Card class="table-card reveal-up delay-3">
        <template #title>
          <div class="card-title-row">
            <span>Ogrenci Listesi</span>
            <small>GET /students</small>
          </div>
        </template>
        <template #content>
          <DataTable
            :value="students"
            :loading="loading"
            stripedRows
            paginator
            :rows="7"
            responsiveLayout="scroll"
            class="student-table"
          >
            <Column field="id" header="ID" sortable></Column>
            <Column field="name" header="Ad Soyad" sortable></Column>
            <Column field="email" header="E-posta" sortable></Column>
            <Column header="Islemler" style="width: 8.5rem">
              <template #body="slotProps">
                <div class="row-actions">
                  <Button
                    icon="pi pi-pencil"
                    severity="secondary"
                    text
                    rounded
                    @click="startEdit(slotProps.data)"
                  />
                  <Button
                    icon="pi pi-trash"
                    severity="danger"
                    text
                    rounded
                    @click="removeStudent(slotProps.data.id)"
                  />
                </div>
              </template>
            </Column>
          </DataTable>
        </template>
      </Card>
    </div>
  </section>
</template>

<style scoped>
:global(body) {
  margin: 0;
}

.student-page {
  --bg-main: #f5f7fb;
  --ink-primary: #1e2433;
  --ink-secondary: #5a6479;
  --accent: #0a7f66;
  --accent-soft: #e4f5f1;
  --border: #dde3ef;
  --surface: rgba(255, 255, 255, 0.88);
  min-height: 100vh;
  background:
    radial-gradient(circle at 12% 12%, #dff5ed 0%, rgba(223, 245, 237, 0) 28%),
    radial-gradient(circle at 88% 0%, #dcecff 0%, rgba(220, 236, 255, 0) 34%),
    var(--bg-main);
  padding: 2.25rem 1rem;
  position: relative;
  overflow: hidden;
}

.background-orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(4px);
  pointer-events: none;
  opacity: 0.7;
}

.orb-left {
  width: 220px;
  height: 220px;
  left: -70px;
  top: 28%;
  background: linear-gradient(160deg, #c3f0e3, #d3e9ff);
}

.orb-right {
  width: 280px;
  height: 280px;
  right: -90px;
  bottom: -40px;
  background: linear-gradient(160deg, #d7ecff, #d8f6ea);
}

.content-shell {
  width: min(100%, 1540px);
  margin: 0 auto;
  display: grid;
  gap: 1.1rem;
  position: relative;
  z-index: 1;
}

.hero-panel {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 22px;
  padding: 1.4rem 1.2rem;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  box-shadow: 0 16px 40px rgba(31, 53, 86, 0.08);
  backdrop-filter: blur(10px);
}

.hero-label {
  margin: 0;
  color: var(--accent);
  letter-spacing: 0.12em;
  text-transform: uppercase;
  font-size: 0.72rem;
  font-weight: 700;
}

.hero-panel h1 {
  margin: 0.3rem 0 0.35rem;
  color: var(--ink-primary);
  font-size: clamp(1.4rem, 3vw, 2rem);
  line-height: 1.2;
}

.hero-subtitle {
  margin: 0;
  max-width: 650px;
  color: var(--ink-secondary);
  line-height: 1.5;
}

.refresh-btn {
  border-radius: 12px;
  background: var(--ink-primary);
  border-color: var(--ink-primary);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.9rem;
}

.stat-card {
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 1rem 1.1rem;
  background: rgba(255, 255, 255, 0.84);
  box-shadow: 0 10px 24px rgba(31, 53, 86, 0.05);
}

.stat-title {
  display: block;
  color: var(--ink-secondary);
  font-size: 0.85rem;
}

.stat-value {
  display: block;
  margin-top: 0.25rem;
  color: var(--ink-primary);
  font-size: 1.7rem;
  line-height: 1;
}

.form-card,
.table-card {
  border-radius: 22px;
  border: 1px solid var(--border);
  box-shadow: 0 14px 34px rgba(31, 53, 86, 0.07);
}

.card-title-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 1rem;
}

.card-title-row small {
  color: var(--ink-secondary);
  font-weight: 600;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr auto;
  gap: 0.75rem;
}

.edit-actions {
  display: flex;
  gap: 0.4rem;
  align-items: center;
}

.edit-hint {
  margin: 0.7rem 0 0;
  color: var(--ink-secondary);
  font-size: 0.86rem;
}

.form-error {
  margin: 0.55rem 0 0;
  color: #c0344a;
  font-size: 0.86rem;
  font-weight: 600;
}

.modern-input {
  width: 100%;
}

.save-btn {
  white-space: nowrap;
  border-radius: 12px;
  background: var(--accent);
  border-color: var(--accent);
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.student-table :deep(.p-datatable-header) {
  background: transparent;
  border: 0;
}

.student-table :deep(.p-datatable-thead > tr > th) {
  background: #eef3fb;
  color: var(--ink-primary);
  border-color: #d7dfec;
  font-weight: 700;
}

.student-table :deep(.p-datatable-tbody > tr > td) {
  border-color: #e4eaf5;
}

.student-table :deep(.p-paginator) {
  border: 0;
  background: transparent;
  padding-bottom: 0;
}

.reveal-up {
  animation: revealUp 0.55s ease both;
}

.delay-1 {
  animation-delay: 0.08s;
}

.delay-2 {
  animation-delay: 0.16s;
}

.delay-3 {
  animation-delay: 0.24s;
}

@keyframes revealUp {
  from {
    opacity: 0;
    transform: translateY(14px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 900px) {
  .hero-panel {
    flex-direction: column;
    align-items: stretch;
  }

  .hero-actions {
    width: 100%;
  }

  .refresh-btn {
    width: 100%;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .edit-actions {
    width: 100%;
  }

  .save-btn {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 620px) {
  .student-page {
    padding: 1rem 0.75rem 1.6rem;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>