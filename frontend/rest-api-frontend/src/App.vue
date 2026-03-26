<template>
  <div class="min-h-screen bg-gray-50">
    <nav class="bg-blue-600 p-4 text-white shadow-md mb-4">
      <h1 class="text-2xl font-bold text-center">API ve REST Mimari Yapısı Sunum Demosu</h1>
    </nav>
    <main class="container mx-auto">
      <Student />
    </main>
  </div>
</template>

<script setup>
import Student from './views/Student.vue'
</script>