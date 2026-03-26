import axios from 'axios'

// Sunumda "Versiyonlama" (v1) [cite: 56, 57]
const API_URL = 'http://localhost:8080/api/v1/students'

export const getAllStudents = () => axios.get(API_URL)
export const createStudent = (data) => axios.post(API_URL, data)
export const updateStudent = (id, data) => axios.put(`${API_URL}/${id}`, data)
export const deleteStudent = (id) => axios.delete(`${API_URL}/${id}`)